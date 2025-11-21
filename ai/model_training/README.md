# 模型训练 (Model Training)

## 📋 简介

PyTorch UNet 多通道分割模型训练脚本，用于训练眼部异常特征分割模型。

## 🛠️ 技术栈

- PyTorch 2.1+
- Torchvision
- OpenCV
- PIL/Pillow
- TensorBoard

## 📁 项目结构

```
model_training/
├── unet_model.py       # UNet 模型定义
├── dataset.py          # 数据集类
├── train.py            # 训练脚本
├── eval.py             # 评估脚本
├── predict.py          # 推理脚本
├── requirements.txt    # Python 依赖
└── README.md           # 本文档
```

## 🚀 快速开始

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

### 2. 准备数据

确保数据格式如下：

```
training_data/
├── images/
│   ├── image1.jpg
│   └── image2.jpg
├── masks/
│   ├── image1.png  # 多通道掩膜
│   └── image2.png
└── labels.csv      # 标注索引
```

### 3. 训练模型

```bash
python train.py \
  --data_dir ./training_data \
  --csv_file ./training_data/labels.csv \
  --batch_size 8 \
  --epochs 50 \
  --lr 0.001 \
  --save_dir ./checkpoints \
  --device cuda
```

### 4. 评估模型

```bash
python eval.py \
  --model_path ./checkpoints/best_model.pth \
  --csv_file ./training_data/labels_test.csv \
  --data_dir ./training_data \
  --batch_size 8 \
  --device cuda
```

### 5. 推理

```bash
python predict.py \
  --model_path ./checkpoints/best_model.pth \
  --image_path ./test_image.jpg \
  --output ./output.json \
  --device cuda
```

## 📝 脚本说明

### train.py

训练 UNet 模型

**参数:**
- `--data_dir`: 数据目录
- `--csv_file`: 标注 CSV 文件
- `--batch_size`: 批次大小（默认: 8）
- `--epochs`: 训练轮数（默认: 50）
- `--lr`: 学习率（默认: 0.001）
- `--save_dir`: 模型保存目录（默认: ./checkpoints）
- `--device`: 设备（cuda/cpu，默认: cuda）

**输出:**
- `best_model.pth`: 最佳模型（基于验证集 IoU）
- `checkpoint_epoch_N.pth`: 定期检查点
- TensorBoard 日志

### eval.py

评估模型性能

**参数:**
- `--model_path`: 模型检查点路径
- `--csv_file`: 测试集 CSV 文件
- `--data_dir`: 数据目录
- `--batch_size`: 批次大小
- `--device`: 设备

**输出指标:**
- Mean IoU (Intersection over Union)
- Mean Dice
- Per-class IoU

### predict.py

使用训练好的模型进行推理，生成与 AI 服务一致的 JSON 输出格式

**参数:**
- `--model_path`: 模型检查点路径
- `--image_path`: 输入图片路径
- `--output`: 输出 JSON 文件（默认: output.json）
- `--device`: 设备

**输出格式:**
```json
{
  "image_id": "...",
  "keypoints": {...},
  "masks": {...},
  "metrics": {...},
  "recommendations": [...],
  "warnings": [...]
}
```

## 🏗️ 模型架构

### UNet

- **编码器**: 4 个下采样层（MaxPool + DoubleConv）
- **解码器**: 4 个上采样层（ConvTranspose + DoubleConv + Skip Connection）
- **输入**: RGB 图像 (3 通道)
- **输出**: 多通道掩膜 (3 通道: dark_circle, eye_bag, conjunctiva_red)

### 损失函数

- BCE Loss (Binary Cross Entropy)
- Dice Loss

### 优化器

- Adam
- 学习率调度: ReduceLROnPlateau

## 📊 训练指标

- **Loss**: BCE + Dice Loss
- **IoU**: Intersection over Union（整体和每个类别）
- **Dice**: Dice Coefficient

使用 TensorBoard 查看训练曲线：

```bash
tensorboard --logdir ./checkpoints/logs
```

## 🔧 开发说明

### 数据增强

在 `dataset.py` 中实现：
- 随机水平翻转
- 随机旋转（小角度）

### 自定义模型

可以修改 `unet_model.py` 中的 UNet 架构：
- 调整通道数
- 添加更多层
- 使用预训练编码器（ResNet, EfficientNet 等）

### 集成到 AI 服务

将训练好的模型集成到 `ai_service/main.py`：
1. 加载模型权重
2. 替换启发式算法
3. 使用模型进行推理

## 🐛 故障排除

- **内存不足**: 减小 batch_size 或图像尺寸
- **训练不稳定**: 降低学习率
- **过拟合**: 增加数据增强或使用 Dropout

## 🔄 后续优化

- [ ] 支持预训练编码器（ResNet, EfficientNet）
- [ ] 添加更多数据增强策略
- [ ] 实现 Focal Loss
- [ ] 添加模型集成
- [ ] 支持分布式训练


