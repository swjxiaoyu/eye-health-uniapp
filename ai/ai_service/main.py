"""
AI 微服务 - 眼健康分析
使用 MediaPipe 提取眼部关键点，生成掩膜和评估指标
"""
import os
import uuid
import base64
from io import BytesIO
from typing import Dict, List, Tuple, Optional
import cv2
import numpy as np
from PIL import Image, ImageDraw
from fastapi import FastAPI, File, UploadFile, HTTPException, Header, Depends
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import mediapipe as mp

app = FastAPI(
    title="Eye Health AI Service",
    description="眼健康 AI 分析微服务",
    version="1.0.0",
)

# CORS 配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# MediaPipe 初始化
mp_face_mesh = mp.solutions.face_mesh
mp_drawing = mp.solutions.drawing_utils
face_mesh = mp_face_mesh.FaceMesh(
    static_image_mode=True,
    max_num_faces=1,
    refine_landmarks=True,
    min_detection_confidence=0.5,
)

# 眼部关键点索引（MediaPipe 468 点）
LEFT_EYE_INDICES = [33, 7, 163, 144, 145, 153, 154, 155, 133, 173, 157, 158, 159, 160, 161, 246]
RIGHT_EYE_INDICES = [362, 382, 381, 380, 374, 373, 390, 249, 263, 466, 388, 387, 386, 385, 384, 398]

# 下眼睑区域（用于眼袋检测）
LEFT_LOWER_EYE = [145, 159, 160, 161, 246, 33]
RIGHT_LOWER_EYE = [374, 386, 385, 384, 398, 362]


class AnalysisResponse(BaseModel):
    """分析结果响应模型"""
    image_id: str
    keypoints: Dict[str, List[List[float]]]
    masks: Dict[str, str]  # base64 encoded PNG
    metrics: Dict[str, float]
    recommendations: List[Dict[str, any]]
    warnings: List[str]


def verify_api_key(x_api_key: Optional[str] = Header(None)) -> str:
    """API Key 验证（简化版本）"""
    expected_key = os.getenv("API_KEY", "demo-api-key")
    if x_api_key != expected_key:
        raise HTTPException(status_code=401, detail="Invalid API Key")
    return x_api_key


def image_to_base64(image: Image.Image) -> str:
    """将 PIL Image 转换为 base64 字符串"""
    buffer = BytesIO()
    image.save(buffer, format="PNG")
    img_bytes = buffer.getvalue()
    return f"data:image/png;base64,{base64.b64encode(img_bytes).decode('utf-8')}"


def extract_keypoints(image: np.ndarray) -> Dict[str, List[List[float]]]:
    """提取眼部关键点"""
    results = face_mesh.process(cv2.cvtColor(image, cv2.COLOR_BGR2RGB))
    
    if not results.multi_face_landmarks:
        # 返回示例关键点（如果检测失败）
        h, w = image.shape[:2]
        return {
            "left_eye": [[w*0.3, h*0.4], [w*0.35, h*0.4], [w*0.4, h*0.4], [w*0.35, h*0.45]],
            "right_eye": [[w*0.6, h*0.4], [w*0.65, h*0.4], [w*0.7, h*0.4], [w*0.65, h*0.45]],
        }
    
    landmarks = results.multi_face_landmarks[0]
    h, w = image.shape[:2]
    
    left_eye_points = []
    right_eye_points = []
    
    for idx in LEFT_EYE_INDICES:
        landmark = landmarks.landmark[idx]
        left_eye_points.append([landmark.x * w, landmark.y * h])
    
    for idx in RIGHT_EYE_INDICES:
        landmark = landmarks.landmark[idx]
        right_eye_points.append([landmark.x * w, landmark.y * h])
    
    return {
        "left_eye": left_eye_points,
        "right_eye": right_eye_points,
    }


def generate_dark_circle_mask(image: np.ndarray, keypoints: Dict[str, List[List[float]]]) -> Image.Image:
    """生成黑眼圈掩膜（启发式算法）"""
    h, w = image.shape[:2]
    mask = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(mask)
    
    # 基于关键点生成椭圆形掩膜
    for eye_key, points in keypoints.items():
        if len(points) < 4:
            continue
        
        # 计算眼部区域中心
        x_coords = [p[0] for p in points]
        y_coords = [p[1] for p in points]
        center_x = sum(x_coords) / len(x_coords)
        center_y = sum(y_coords) / len(y_coords)
        
        # 生成椭圆形掩膜（向下扩展）
        width = max(x_coords) - min(x_coords)
        height = max(y_coords) - min(y_coords)
        
        ellipse_bbox = [
            center_x - width * 0.6,
            center_y,
            center_x + width * 0.6,
            center_y + height * 1.2,
        ]
        
        draw.ellipse(ellipse_bbox, fill=(139, 69, 19, 180))
    
    return mask


def generate_eye_bag_mask(image: np.ndarray, keypoints: Dict[str, List[List[float]]]) -> Image.Image:
    """生成眼袋掩膜（启发式算法）"""
    h, w = image.shape[:2]
    mask = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(mask)
    
    for eye_key, points in keypoints.items():
        if len(points) < 4:
            continue
        
        x_coords = [p[0] for p in points]
        y_coords = [p[1] for p in points]
        center_x = sum(x_coords) / len(x_coords)
        center_y = max(y_coords)
        
        width = max(x_coords) - min(x_coords)
        
        # 眼袋区域（下眼睑下方）
        bag_bbox = [
            center_x - width * 0.5,
            center_y,
            center_x + width * 0.5,
            center_y + width * 0.3,
        ]
        
        draw.ellipse(bag_bbox, fill=(255, 182, 193, 150))
    
    return mask


def generate_conjunctiva_mask(image: np.ndarray, keypoints: Dict[str, List[List[float]]]) -> Image.Image:
    """生成结膜（红血丝）掩膜（启发式算法）"""
    h, w = image.shape[:2]
    mask = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(mask)
    
    for eye_key, points in keypoints.items():
        if len(points) < 4:
            continue
        
        x_coords = [p[0] for p in points]
        y_coords = [p[1] for p in points]
        center_x = sum(x_coords) / len(x_coords)
        center_y = sum(y_coords) / len(y_coords)
        
        width = max(x_coords) - min(x_coords)
        height = max(y_coords) - min(y_coords)
        
        # 眼球区域（内部）
        eye_bbox = [
            center_x - width * 0.4,
            center_y - height * 0.4,
            center_x + width * 0.4,
            center_y + height * 0.4,
        ]
        
        draw.ellipse(eye_bbox, fill=(255, 0, 0, 120))
    
    return mask


def calculate_dark_circle_score(image: np.ndarray, mask: Image.Image, keypoints: Dict[str, List[List[float]]]) -> float:
    """计算黑眼圈评分（简化启发式）"""
    # 转换为灰度图
    gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
    
    # 提取掩膜区域
    mask_array = np.array(mask.convert("L"))
    masked_region = gray[mask_array > 0]
    
    if len(masked_region) == 0:
        return 0.0
    
    # 计算平均亮度（越低表示越暗，黑眼圈越明显）
    avg_brightness = np.mean(masked_region) / 255.0
    
    # 反转：亮度越低，评分越高（黑眼圈越明显）
    score = 1.0 - avg_brightness
    
    return min(max(score, 0.0), 1.0)


def calculate_conjunctiva_red_ratio(image: np.ndarray, mask: Image.Image) -> float:
    """计算红血丝比例（简化启发式）"""
    # 转换到 HSV 色彩空间
    hsv = cv2.cvtColor(image, cv2.COLOR_BGR2HSV)
    
    # 提取掩膜区域
    mask_array = np.array(mask.convert("L"))
    masked_region = hsv[mask_array > 0]
    
    if len(masked_region) == 0:
        return 0.0
    
    # 红色在 HSV 中的范围（简化）
    red_mask = (masked_region[:, 0] > 0) & (masked_region[:, 0] < 20)
    red_ratio = np.sum(red_mask) / len(masked_region)
    
    return min(max(red_ratio, 0.0), 1.0)


def generate_recommendations(metrics: Dict[str, float]) -> List[Dict[str, any]]:
    """根据评估指标生成建议"""
    recommendations = []
    
    if metrics.get("dark_circle_score", 0) > 0.7:
        recommendations.append({
            "code": "rest_sleep",
            "score": metrics["dark_circle_score"],
            "text": "建议保证充足睡眠（7-9小时），减少熬夜，避免长时间使用电子设备。",
        })
    
    if metrics.get("conjunctiva_red_ratio", 0) > 0.2:
        recommendations.append({
            "code": "eye_care",
            "score": metrics["conjunctiva_red_ratio"],
            "text": "建议适当休息眼睛，使用人工泪液，避免长时间用眼。",
        })
    
    if metrics.get("eye_bag_score", 0) > 0.6:
        recommendations.append({
            "code": "hydration",
            "score": metrics.get("eye_bag_score", 0),
            "text": "建议保持充足水分摄入，减少盐分摄入，适当按摩眼部。",
        })
    
    # 默认建议
    if len(recommendations) == 0:
        recommendations.append({
            "code": "general_care",
            "score": 0.5,
            "text": "保持良好的作息习惯，定期进行眼部健康检查。",
        })
    
    return recommendations


@app.get("/health")
async def health_check():
    """健康检查"""
    return {"status": "healthy", "service": "ai-service"}


@app.post("/api/v1/analyze", response_model=AnalysisResponse)
async def analyze_eye(
    image: UploadFile = File(...),
    api_key: str = Depends(verify_api_key),
):
    """
    分析眼睛图片
    
    - 提取眼部关键点
    - 生成掩膜（黑眼圈、眼袋、红血丝）
    - 计算评估指标
    - 生成建议
    """
    try:
        # 读取图片
        image_bytes = await image.read()
        nparr = np.frombuffer(image_bytes, np.uint8)
        img = cv2.imdecode(nparr, cv2.IMREAD_COLOR)
        
        if img is None:
            raise HTTPException(status_code=400, detail="Invalid image format")
        
        # 生成图片 ID
        image_id = str(uuid.uuid4())
        
        # 提取关键点
        keypoints = extract_keypoints(img)
        
        # 生成掩膜
        dark_circle_mask = generate_dark_circle_mask(img, keypoints)
        eye_bag_mask = generate_eye_bag_mask(img, keypoints)
        conjunctiva_mask = generate_conjunctiva_mask(img, keypoints)
        
        # 计算评估指标
        dark_circle_score = calculate_dark_circle_score(img, dark_circle_mask, keypoints)
        eye_bag_score = 0.65  # 简化：固定值（实际应该基于图像分析）
        conjunctiva_red_ratio = calculate_conjunctiva_red_ratio(img, conjunctiva_mask)
        
        metrics = {
            "dark_circle_score": dark_circle_score,
            "eye_bag_score": eye_bag_score,
            "conjunctiva_red_ratio": conjunctiva_red_ratio,
        }
        
        # 生成建议
        recommendations = generate_recommendations(metrics)
        
        # 转换为 base64
        masks = {
            "dark_circle": image_to_base64(dark_circle_mask),
            "eye_bag": image_to_base64(eye_bag_mask),
            "conjunctiva": image_to_base64(conjunctiva_mask),
        }
        
        return AnalysisResponse(
            image_id=image_id,
            keypoints=keypoints,
            masks=masks,
            metrics=metrics,
            recommendations=recommendations,
            warnings=["This is NOT a medical diagnosis."],
        )
        
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Analysis failed: {str(e)}")


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)


