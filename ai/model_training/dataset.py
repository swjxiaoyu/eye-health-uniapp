"""
数据集类
"""
import os
import cv2
import numpy as np
import torch
from torch.utils.data import Dataset, DataLoader
from torchvision import transforms
from PIL import Image
import pandas as pd


class EyeHealthDataset(Dataset):
    """眼健康数据集"""
    
    def __init__(self, csv_file, root_dir, transform=None, augment=False):
        """
        Args:
            csv_file: labels.csv 文件路径
            root_dir: 数据根目录
            transform: 图像变换
            augment: 是否数据增强
        """
        self.labels_df = pd.read_csv(csv_file)
        self.root_dir = root_dir
        self.transform = transform
        self.augment = augment
    
    def __len__(self):
        return len(self.labels_df)
    
    def __getitem__(self, idx):
        if torch.is_tensor(idx):
            idx = idx.tolist()
        
        # 读取图片
        img_path = os.path.join(self.root_dir, self.labels_df.iloc[idx]['image_path'])
        image = cv2.imread(img_path)
        image = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)
        image = Image.fromarray(image)
        
        # 读取掩膜
        mask_path = os.path.join(self.root_dir, self.labels_df.iloc[idx]['mask_path'])
        mask = cv2.imread(mask_path, cv2.IMREAD_UNCHANGED)
        
        # 如果是多通道掩膜，转换为 [C, H, W]
        if len(mask.shape) == 3:
            mask = mask.transpose(2, 0, 1)  # [H, W, C] -> [C, H, W]
            mask = mask / 255.0  # 归一化
        else:
            # 单通道掩膜，转换为多通道
            mask = np.expand_dims(mask, axis=0)
            mask = mask / 255.0
        
        # 数据增强（如果启用）
        if self.augment:
            # 随机水平翻转
            if np.random.rand() > 0.5:
                image = image.transpose(Image.FLIP_LEFT_RIGHT)
                mask = np.flip(mask, axis=2)
            
            # 随机旋转（小角度）
            if np.random.rand() > 0.5:
                angle = np.random.uniform(-10, 10)
                image = image.rotate(angle)
                # 掩膜也需要旋转（简化处理）
        
        # 转换为 Tensor
        if self.transform:
            image = self.transform(image)
        else:
            image = transforms.ToTensor()(image)
        
        mask = torch.from_numpy(mask).float()
        
        return image, mask


def get_dataloaders(csv_file, root_dir, batch_size=8, train_ratio=0.7, val_ratio=0.15):
    """获取数据加载器"""
    # 读取数据索引
    df = pd.read_csv(csv_file)
    n_total = len(df)
    
    # 划分数据集
    n_train = int(n_total * train_ratio)
    n_val = int(n_total * val_ratio)
    
    train_df = df.iloc[:n_train].copy()
    val_df = df.iloc[n_train:n_train + n_val].copy()
    test_df = df.iloc[n_train + n_val:].copy()
    
    # 保存划分后的 CSV
    train_csv = csv_file.replace('.csv', '_train.csv')
    val_csv = csv_file.replace('.csv', '_val.csv')
    test_csv = csv_file.replace('.csv', '_test.csv')
    
    train_df.to_csv(train_csv, index=False)
    val_df.to_csv(val_csv, index=False)
    test_df.to_csv(test_csv, index=False)
    
    # 数据变换
    train_transform = transforms.Compose([
        transforms.Resize((256, 256)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225]),
    ])
    
    val_transform = transforms.Compose([
        transforms.Resize((256, 256)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225]),
    ])
    
    # 创建数据集
    train_dataset = EyeHealthDataset(train_csv, root_dir, transform=train_transform, augment=True)
    val_dataset = EyeHealthDataset(val_csv, root_dir, transform=val_transform, augment=False)
    test_dataset = EyeHealthDataset(test_csv, root_dir, transform=val_transform, augment=False)
    
    # 创建数据加载器
    train_loader = DataLoader(train_dataset, batch_size=batch_size, shuffle=True, num_workers=2)
    val_loader = DataLoader(val_dataset, batch_size=batch_size, shuffle=False, num_workers=2)
    test_loader = DataLoader(test_dataset, batch_size=batch_size, shuffle=False, num_workers=2)
    
    return train_loader, val_loader, test_loader


