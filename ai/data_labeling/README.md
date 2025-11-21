# 标注工具链 (Data Labeling Tools)

## 📋 简介

提供 CVAT 标注工具的配置和转换脚本，用于标注眼部健康数据。

## 🛠️ 工具

- CVAT (Computer Vision Annotation Tool)
- 标注转换脚本（Python）

## 📁 项目结构

```
data_labeling/
├── cvat_labels.json           # CVAT 标签配置
├── cvat_annotation_guide.md   # 标注指南（中文）
├── convert_cvat_to_training.py  # 转换脚本
└── README.md                   # 本文档
```

## 🚀 快速开始

### 1. 安装 CVAT

参考官方文档: https://docs.cvat.ai/

使用 Docker Compose:

```bash
git clone https://github.com/opencv/cvat
cd cvat
docker-compose up -d
```

### 2. 创建项目

1. 登录 CVAT (默认: http://localhost:8080)
2. 创建新项目
3. 导入 `cvat_labels.json` 作为标签配置

### 3. 导入数据

1. 在项目中创建任务
2. 上传图片（建议批量上传）
3. 开始标注

### 4. 导出标注

1. 完成标注后，导出标注数据
2. 选择格式: COCO 或 Pascal VOC

### 5. 转换格式

使用转换脚本将标注转换为训练格式:

```bash
# COCO 格式
python convert_cvat_to_training.py \
  --format coco \
  --input annotations.json \
  --images ./images \
  --output ./training_data

# Pascal VOC 格式
python convert_cvat_to_training.py \
  --format voc \
  --input ./annotations \
  --images ./images \
  --output ./training_data
```

## 📝 标签说明

参考 [cvat_annotation_guide.md](cvat_annotation_guide.md) 了解详细的标注规则。

### 标签列表

1. **landmarks** (关键点)
   - 类型: Points
   - 用途: 标注眼部关键特征点

2. **dark_circle** (黑眼圈)
   - 类型: Polygon
   - 属性: severity (mild/moderate/severe)

3. **eye_bag** (眼袋)
   - 类型: Polygon
   - 属性: severity (mild/moderate/severe)

4. **conjunctiva_red** (结膜红血丝)
   - 类型: Polygon
   - 属性: severity (mild/moderate/severe)

## 🔄 转换脚本说明

### 功能

- 将 CVAT 导出的标注转换为训练格式
- 生成多通道掩膜（每个类别一个通道）
- 创建 `labels.csv` 标注索引文件

### 输出格式

```
training_data/
├── images/          # 训练图片
│   ├── image1.jpg
│   └── image2.jpg
├── masks/           # 分割掩膜（多通道 PNG）
│   ├── image1.png
│   └── image2.png
└── labels.csv       # 标注索引
```

### labels.csv 格式

```csv
image_path,mask_path,width,height,num_annotations
./images/image1.jpg,./masks/image1.png,800,600,3
./images/image2.jpg,./masks/image2.png,800,600,2
```

### 掩膜格式

- 多通道 PNG 图像
- 每个通道对应一个类别
- 通道 0: dark_circle
- 通道 1: eye_bag
- 通道 2: conjunctiva_red

## 📊 标注质量要求

- **精度**: 关键点误差 < 2 像素，区域边界误差 < 3 像素
- **一致性**: 不同标注员之间一致性 > 85%
- **完整性**: 所有可见特征必须标注

## ⚠️ 注意事项

1. 确保标注数据符合隐私法规
2. 标注结果仅用于研究，非医疗诊断
3. 定期进行标注质量审查
4. 定期备份标注数据

## 🔗 相关资源

- CVAT 官方文档: https://docs.cvat.ai/
- CVAT GitHub: https://github.com/opencv/cvat
- 标注指南: [cvat_annotation_guide.md](cvat_annotation_guide.md)


