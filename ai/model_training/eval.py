"""
模型评估脚本
计算测试集上的指标
"""
import argparse
import torch
from tqdm import tqdm
from unet_model import get_model
from dataset import EyeHealthDataset
from torch.utils.data import DataLoader
from torchvision import transforms
from train import calculate_iou, dice_loss
import numpy as np


def evaluate(model, test_loader, device):
    """评估模型"""
    model.eval()
    total_iou = 0.0
    total_dice = 0.0
    
    class_ious = {0: [], 1: [], 2: []}
    class_names = {0: 'dark_circle', 1: 'eye_bag', 2: 'conjunctiva_red'}
    
    with torch.no_grad():
        for images, masks in tqdm(test_loader, desc='Evaluating'):
            images = images.to(device)
            masks = masks.to(device)
            
            outputs = model(images)
            pred = torch.sigmoid(outputs)
            pred = (pred > 0.5).float()
            
            # 计算整体 IoU
            iou = calculate_iou(pred, masks)
            total_iou += iou
            
            # 计算 Dice
            dice = 1 - dice_loss(outputs, masks).item()
            total_dice += dice
            
            # 计算每个类别的 IoU
            for c in range(3):
                pred_c = pred[:, c, :, :]
                target_c = masks[:, c, :, :]
                
                intersection = (pred_c * target_c).sum()
                union = pred_c.sum() + target_c.sum() - intersection
                
                if union > 0:
                    class_iou = (intersection / union).item()
                    class_ious[c].append(class_iou)
    
    avg_iou = total_iou / len(test_loader)
    avg_dice = total_dice / len(test_loader)
    
    print(f'\n=== Evaluation Results ===')
    print(f'Mean IoU: {avg_iou:.4f}')
    print(f'Mean Dice: {avg_dice:.4f}')
    print(f'\nPer-class IoU:')
    for c, name in class_names.items():
        if class_ious[c]:
            avg_class_iou = np.mean(class_ious[c])
            print(f'  {name}: {avg_class_iou:.4f}')
    
    return {
        'mean_iou': avg_iou,
        'mean_dice': avg_dice,
        'class_ious': {name: np.mean(class_ious[c]) if class_ious[c] else 0.0 
                      for c, name in class_names.items()}
    }


def main():
    parser = argparse.ArgumentParser(description='Evaluate model')
    parser.add_argument('--model_path', type=str, required=True, help='Model checkpoint path')
    parser.add_argument('--csv_file', type=str, required=True, help='Test CSV file')
    parser.add_argument('--data_dir', type=str, required=True, help='Data directory')
    parser.add_argument('--batch_size', type=int, default=8, help='Batch size')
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
    
    # 数据加载器
    transform = transforms.Compose([
        transforms.Resize((256, 256)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225]),
    ])
    
    test_dataset = EyeHealthDataset(args.csv_file, args.data_dir, transform=transform, augment=False)
    test_loader = DataLoader(test_dataset, batch_size=args.batch_size, shuffle=False, num_workers=2)
    
    print(f'Test samples: {len(test_dataset)}')
    
    # 评估
    results = evaluate(model, test_loader, device)
    
    print('\nEvaluation completed!')


if __name__ == '__main__':
    main()


