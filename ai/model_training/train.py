"""
模型训练脚本
"""
import os
import argparse
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.tensorboard import SummaryWriter
from tqdm import tqdm
import numpy as np
from unet_model import get_model
from dataset import get_dataloaders


def dice_loss(pred, target, smooth=1.0):
    """Dice Loss"""
    pred = torch.sigmoid(pred)
    pred = pred.contiguous().view(-1)
    target = target.contiguous().view(-1)
    
    intersection = (pred * target).sum()
    dice = (2. * intersection + smooth) / (pred.sum() + target.sum() + smooth)
    return 1 - dice


def calculate_iou(pred, target, num_classes=3):
    """计算 IoU (Intersection over Union)"""
    pred = torch.sigmoid(pred)
    pred = (pred > 0.5).float()
    
    ious = []
    for c in range(num_classes):
        pred_c = pred[:, c, :, :]
        target_c = target[:, c, :, :]
        
        intersection = (pred_c * target_c).sum()
        union = pred_c.sum() + target_c.sum() - intersection
        
        if union > 0:
            iou = intersection / union
            ious.append(iou.item())
        else:
            ious.append(0.0)
    
    return np.mean(ious)


def train_epoch(model, train_loader, criterion, optimizer, device, epoch):
    """训练一个 epoch"""
    model.train()
    running_loss = 0.0
    running_iou = 0.0
    
    pbar = tqdm(train_loader, desc=f'Epoch {epoch} [Train]')
    for images, masks in pbar:
        images = images.to(device)
        masks = masks.to(device)
        
        # 前向传播
        optimizer.zero_grad()
        outputs = model(images)
        
        # 计算损失
        loss = criterion(outputs, masks)
        loss += dice_loss(outputs, masks)
        
        # 反向传播
        loss.backward()
        optimizer.step()
        
        # 计算指标
        iou = calculate_iou(outputs, masks)
        
        running_loss += loss.item()
        running_iou += iou
        
        pbar.set_postfix({'loss': loss.item(), 'iou': iou})
    
    epoch_loss = running_loss / len(train_loader)
    epoch_iou = running_iou / len(train_loader)
    
    return epoch_loss, epoch_iou


def validate(model, val_loader, criterion, device, epoch):
    """验证"""
    model.eval()
    running_loss = 0.0
    running_iou = 0.0
    
    with torch.no_grad():
        pbar = tqdm(val_loader, desc=f'Epoch {epoch} [Val]')
        for images, masks in pbar:
            images = images.to(device)
            masks = masks.to(device)
            
            outputs = model(images)
            
            loss = criterion(outputs, masks)
            loss += dice_loss(outputs, masks)
            
            iou = calculate_iou(outputs, masks)
            
            running_loss += loss.item()
            running_iou += iou
            
            pbar.set_postfix({'loss': loss.item(), 'iou': iou})
    
    epoch_loss = running_loss / len(val_loader)
    epoch_iou = running_iou / len(val_loader)
    
    return epoch_loss, epoch_iou


def main():
    parser = argparse.ArgumentParser(description='Train UNet model')
    parser.add_argument('--data_dir', type=str, required=True, help='Data directory')
    parser.add_argument('--csv_file', type=str, required=True, help='Labels CSV file')
    parser.add_argument('--batch_size', type=int, default=8, help='Batch size')
    parser.add_argument('--epochs', type=int, default=50, help='Number of epochs')
    parser.add_argument('--lr', type=float, default=0.001, help='Learning rate')
    parser.add_argument('--save_dir', type=str, default='./checkpoints', help='Save directory')
    parser.add_argument('--device', type=str, default='cuda', help='Device (cuda/cpu)')
    
    args = parser.parse_args()
    
    # 设备
    device = torch.device(args.device if torch.cuda.is_available() else 'cpu')
    print(f'Using device: {device}')
    
    # 创建保存目录
    os.makedirs(args.save_dir, exist_ok=True)
    
    # 数据加载器
    train_loader, val_loader, test_loader = get_dataloaders(
        args.csv_file,
        args.data_dir,
        batch_size=args.batch_size
    )
    
    print(f'Train samples: {len(train_loader.dataset)}')
    print(f'Val samples: {len(val_loader.dataset)}')
    print(f'Test samples: {len(test_loader.dataset)}')
    
    # 模型
    model = get_model(n_channels=3, n_classes=3, device=device)
    print(f'Model parameters: {sum(p.numel() for p in model.parameters()):,}')
    
    # 损失函数和优化器
    criterion = nn.BCEWithLogitsLoss()
    optimizer = optim.Adam(model.parameters(), lr=args.lr)
    scheduler = optim.lr_scheduler.ReduceLROnPlateau(optimizer, mode='min', factor=0.5, patience=5)
    
    # TensorBoard
    writer = SummaryWriter(log_dir=os.path.join(args.save_dir, 'logs'))
    
    # 训练循环
    best_iou = 0.0
    for epoch in range(1, args.epochs + 1):
        # 训练
        train_loss, train_iou = train_epoch(model, train_loader, criterion, optimizer, device, epoch)
        
        # 验证
        val_loss, val_iou = validate(model, val_loader, criterion, device, epoch)
        
        # 学习率调度
        scheduler.step(val_loss)
        
        # 记录指标
        writer.add_scalar('Loss/Train', train_loss, epoch)
        writer.add_scalar('Loss/Val', val_loss, epoch)
        writer.add_scalar('IoU/Train', train_iou, epoch)
        writer.add_scalar('IoU/Val', val_iou, epoch)
        
        print(f'Epoch {epoch}: Train Loss={train_loss:.4f}, Train IoU={train_iou:.4f}, '
              f'Val Loss={val_loss:.4f}, Val IoU={val_iou:.4f}')
        
        # 保存最佳模型
        if val_iou > best_iou:
            best_iou = val_iou
            torch.save({
                'epoch': epoch,
                'model_state_dict': model.state_dict(),
                'optimizer_state_dict': optimizer.state_dict(),
                'val_iou': val_iou,
            }, os.path.join(args.save_dir, 'best_model.pth'))
            print(f'Saved best model with IoU: {best_iou:.4f}')
        
        # 定期保存检查点
        if epoch % 10 == 0:
            torch.save({
                'epoch': epoch,
                'model_state_dict': model.state_dict(),
                'optimizer_state_dict': optimizer.state_dict(),
            }, os.path.join(args.save_dir, f'checkpoint_epoch_{epoch}.pth'))
    
    writer.close()
    print('Training completed!')


if __name__ == '__main__':
    main()


