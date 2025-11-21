"""
模型推理脚本
生成与 AI 服务一致的 JSON 输出格式
"""
import os
import argparse
import json
import base64
import cv2
import numpy as np
import torch
from torchvision import transforms
from PIL import Image
from io import BytesIO
from unet_model import get_model


def image_to_base64(image: np.ndarray) -> str:
    """将图像转换为 base64"""
    _, buffer = cv2.imencode('.png', image)
    img_bytes = buffer.tobytes()
    return f"data:image/png;base64,{base64.b64encode(img_bytes).decode('utf-8')}"


def predict_image(model, image_path, device, image_size=(256, 256)):
    """预测单张图片"""
    # 读取图片
    image = cv2.imread(image_path)
    original_image = image.copy()
    image = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)
    
    # 预处理
    transform = transforms.Compose([
        transforms.Resize(image_size),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225]),
    ])
    
    pil_image = Image.fromarray(image)
    input_tensor = transform(pil_image).unsqueeze(0).to(device)
    
    # 推理
    model.eval()
    with torch.no_grad():
        output = model(input_tensor)
        output = torch.sigmoid(output)
        output = (output > 0.5).float()
    
    # 后处理
    mask = output[0].cpu().numpy().transpose(1, 2, 0)  # [C, H, W] -> [H, W, C]
    
    # 调整到原始尺寸
    h, w = original_image.shape[:2]
    mask_resized = cv2.resize(mask, (w, h), interpolation=cv2.INTER_NEAREST)
    
    # 提取各通道掩膜
    dark_circle_mask = (mask_resized[:, :, 0] * 255).astype(np.uint8)
    eye_bag_mask = (mask_resized[:, :, 1] * 255).astype(np.uint8)
    conjunctiva_mask = (mask_resized[:, :, 2] * 255).astype(np.uint8)
    
    # 转换为 base64
    masks = {
        "dark_circle": image_to_base64(dark_circle_mask),
        "eye_bag": image_to_base64(eye_bag_mask),
        "conjunctiva": image_to_base64(conjunctiva_mask),
    }
    
    # 计算指标（简化）
    metrics = {
        "dark_circle_score": float(np.mean(dark_circle_mask) / 255.0),
        "eye_bag_score": float(np.mean(eye_bag_mask) / 255.0),
        "conjunctiva_red_ratio": float(np.mean(conjunctiva_mask) / 255.0),
    }
    
    # 生成建议
    recommendations = []
    if metrics["dark_circle_score"] > 0.7:
        recommendations.append({
            "code": "rest_sleep",
            "score": metrics["dark_circle_score"],
            "text": "建议保证充足睡眠（7-9小时），减少熬夜。",
        })
    
    if metrics["conjunctiva_red_ratio"] > 0.2:
        recommendations.append({
            "code": "eye_care",
            "score": metrics["conjunctiva_red_ratio"],
            "text": "建议适当休息眼睛，使用人工泪液。",
        })
    
    # 关键点（简化：使用固定位置，实际应该从 MediaPipe 获取）
    h, w = original_image.shape[:2]
    keypoints = {
        "left_eye": [[w*0.3, h*0.4], [w*0.35, h*0.4], [w*0.4, h*0.4]],
        "right_eye": [[w*0.6, h*0.4], [w*0.65, h*0.4], [w*0.7, h*0.4]],
    }
    
    return {
        "image_id": os.path.basename(image_path),
        "keypoints": keypoints,
        "masks": masks,
        "metrics": metrics,
        "recommendations": recommendations,
        "warnings": ["This is NOT a medical diagnosis."],
    }


def main():
    parser = argparse.ArgumentParser(description='Predict with trained model')
    parser.add_argument('--model_path', type=str, required=True, help='Model checkpoint path')
    parser.add_argument('--image_path', type=str, required=True, help='Input image path')
    parser.add_argument('--output', type=str, default='output.json', help='Output JSON file')
    parser.add_argument('--device', type=str, default='cuda', help='Device (cuda/cpu)')
    
    args = parser.parse_args()
    
    # 设备
    device = torch.device(args.device if torch.cuda.is_available() else 'cpu')
    print(f'Using device: {device}')
    
    # 加载模型
    model = get_model(n_channels=3, n_classes=3, device=device)
    checkpoint = torch.load(args.model_path, map_location=device)
    model.load_state_dict(checkpoint['model_state_dict'])
    print(f'Model loaded from {args.model_path}')
    
    # 预测
    result = predict_image(model, args.image_path, device)
    
    # 保存结果
    with open(args.output, 'w', encoding='utf-8') as f:
        json.dump(result, f, indent=2, ensure_ascii=False)
    
    print(f'Prediction saved to {args.output}')
    print(f'Metrics: {result["metrics"]}')


if __name__ == '__main__':
    main()


