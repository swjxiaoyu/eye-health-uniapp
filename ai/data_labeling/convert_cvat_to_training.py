"""
CVAT 标注转换脚本
将 CVAT 导出的标注转换为训练格式

支持格式:
- COCO JSON
- Pascal VOC XML

输出格式:
- images/: 训练图片
- masks/: 分割掩膜
- labels.csv: 标注信息
"""
import os
import json
import csv
import argparse
from pathlib import Path
from typing import Dict, List, Tuple
import cv2
import numpy as np
from PIL import Image, ImageDraw
import xml.etree.ElementTree as ET


def parse_coco_annotations(coco_file: str) -> Dict:
    """解析 COCO 格式的标注文件"""
    with open(coco_file, 'r', encoding='utf-8') as f:
        return json.load(f)


def parse_voc_annotations(voc_dir: str) -> List[Dict]:
    """解析 Pascal VOC 格式的标注文件"""
    annotations = []
    xml_files = list(Path(voc_dir).glob('*.xml'))
    
    for xml_file in xml_files:
        tree = ET.parse(xml_file)
        root = tree.getroot()
        
        filename = root.find('filename').text
        size = root.find('size')
        width = int(size.find('width').text)
        height = int(size.find('height').text)
        
        objects = []
        for obj in root.findall('object'):
            name = obj.find('name').text
            bbox = obj.find('bndbox')
            xmin = int(bbox.find('xmin').text)
            ymin = int(bbox.find('ymin').text)
            xmax = int(bbox.find('xmax').text)
            ymax = int(bbox.find('ymax').text)
            
            # 提取多边形（如果有 segmentation）
            polygon = None
            seg = obj.find('segmentation')
            if seg is not None:
                polygon = []
                for pt in seg.findall('pt'):
                    x = int(pt.find('x').text)
                    y = int(pt.find('y').text)
                    polygon.append([x, y])
            
            objects.append({
                'name': name,
                'bbox': [xmin, ymin, xmax, ymax],
                'polygon': polygon,
            })
        
        annotations.append({
            'filename': filename,
            'width': width,
            'height': height,
            'objects': objects,
        })
    
    return annotations


def create_mask_from_polygon(width: int, height: int, polygon: List[List[int]], label_id: int) -> np.ndarray:
    """从多边形创建掩膜"""
    mask = np.zeros((height, width), dtype=np.uint8)
    if polygon:
        polygon_points = np.array(polygon, dtype=np.int32)
        cv2.fillPoly(mask, [polygon_points], label_id)
    return mask


def create_multi_channel_mask(
    width: int,
    height: int,
    annotations: List[Dict],
    label_mapping: Dict[str, int]
) -> np.ndarray:
    """创建多通道掩膜（每个类别一个通道）"""
    num_channels = len(label_mapping)
    mask = np.zeros((height, width, num_channels), dtype=np.uint8)
    
    for ann in annotations:
        label_name = ann['name']
        if label_name not in label_mapping:
            continue
        
        channel_id = label_mapping[label_name]
        if ann.get('polygon'):
            polygon_points = np.array(ann['polygon'], dtype=np.int32)
            cv2.fillPoly(mask[:, :, channel_id], [polygon_points], 255)
    
    return mask


def convert_coco_to_training(
    coco_file: str,
    images_dir: str,
    output_dir: str,
    label_mapping: Dict[str, int]
):
    """将 COCO 格式转换为训练格式"""
    coco_data = parse_coco_annotations(coco_file)
    
    # 创建输出目录
    output_images_dir = Path(output_dir) / 'images'
    output_masks_dir = Path(output_dir) / 'masks'
    output_images_dir.mkdir(parents=True, exist_ok=True)
    output_masks_dir.mkdir(parents=True, exist_ok=True)
    
    # 构建图片 ID 到图片信息的映射
    images_map = {img['id']: img for img in coco_data['images']}
    
    # 构建类别 ID 到类别名称的映射
    categories_map = {cat['id']: cat['name'] for cat in coco_data['categories']}
    
    # 按图片分组标注
    annotations_by_image = {}
    for ann in coco_data['annotations']:
        image_id = ann['image_id']
        if image_id not in annotations_by_image:
            annotations_by_image[image_id] = []
        annotations_by_image[image_id].append(ann)
    
    # 处理每张图片
    labels_data = []
    for image_id, image_info in images_map.items():
        filename = image_info['file_name']
        image_path = Path(images_dir) / filename
        
        if not image_path.exists():
            print(f"Warning: Image not found: {image_path}")
            continue
        
        # 读取图片
        img = cv2.imread(str(image_path))
        if img is None:
            print(f"Warning: Cannot read image: {image_path}")
            continue
        
        height, width = img.shape[:2]
        
        # 创建多通道掩膜
        annotations = annotations_by_image.get(image_id, [])
        ann_objects = []
        for ann in annotations:
            category_name = categories_map[ann['category_id']]
            segmentation = ann.get('segmentation', [])
            
            if segmentation:
                # COCO segmentation 格式: [[x1, y1, x2, y2, ...]]
                polygon = []
                if isinstance(segmentation[0], list):
                    # 多边形格式
                    points = segmentation[0]
                    for i in range(0, len(points), 2):
                        if i + 1 < len(points):
                            polygon.append([int(points[i]), int(points[i + 1])])
                else:
                    # RLE 格式（需要解码）
                    print(f"Warning: RLE segmentation not supported yet")
                    continue
                
                ann_objects.append({
                    'name': category_name,
                    'polygon': polygon,
                })
        
        # 创建掩膜
        mask = create_multi_channel_mask(width, height, ann_objects, label_mapping)
        
        # 保存图片和掩膜
        output_image_path = output_images_dir / filename
        output_mask_path = output_masks_dir / (Path(filename).stem + '.png')
        
        cv2.imwrite(str(output_image_path), img)
        cv2.imwrite(str(output_mask_path), mask)
        
        # 记录标签信息
        labels_data.append({
            'image_path': str(output_image_path),
            'mask_path': str(output_mask_path),
            'width': width,
            'height': height,
            'num_annotations': len(annotations),
        })
    
    # 保存 labels.csv
    csv_path = Path(output_dir) / 'labels.csv'
    with open(csv_path, 'w', newline='', encoding='utf-8') as f:
        writer = csv.DictWriter(f, fieldnames=['image_path', 'mask_path', 'width', 'height', 'num_annotations'])
        writer.writeheader()
        writer.writerows(labels_data)
    
    print(f"Conversion completed. Output: {output_dir}")
    print(f"Images: {len(labels_data)}")
    print(f"CSV file: {csv_path}")


def convert_voc_to_training(
    voc_dir: str,
    images_dir: str,
    output_dir: str,
    label_mapping: Dict[str, int]
):
    """将 Pascal VOC 格式转换为训练格式"""
    annotations = parse_voc_annotations(voc_dir)
    
    # 创建输出目录
    output_images_dir = Path(output_dir) / 'images'
    output_masks_dir = Path(output_dir) / 'masks'
    output_images_dir.mkdir(parents=True, exist_ok=True)
    output_masks_dir.mkdir(parents=True, exist_ok=True)
    
    labels_data = []
    for ann in annotations:
        filename = ann['filename']
        image_path = Path(images_dir) / filename
        
        if not image_path.exists():
            print(f"Warning: Image not found: {image_path}")
            continue
        
        # 读取图片
        img = cv2.imread(str(image_path))
        if img is None:
            print(f"Warning: Cannot read image: {image_path}")
            continue
        
        width = ann['width']
        height = ann['height']
        
        # 创建多通道掩膜
        mask = create_multi_channel_mask(width, height, ann['objects'], label_mapping)
        
        # 保存图片和掩膜
        output_image_path = output_images_dir / filename
        output_mask_path = output_masks_dir / (Path(filename).stem + '.png')
        
        cv2.imwrite(str(output_image_path), img)
        cv2.imwrite(str(output_mask_path), mask)
        
        # 记录标签信息
        labels_data.append({
            'image_path': str(output_image_path),
            'mask_path': str(output_mask_path),
            'width': width,
            'height': height,
            'num_annotations': len(ann['objects']),
        })
    
    # 保存 labels.csv
    csv_path = Path(output_dir) / 'labels.csv'
    with open(csv_path, 'w', newline='', encoding='utf-8') as f:
        writer = csv.DictWriter(f, fieldnames=['image_path', 'mask_path', 'width', 'height', 'num_annotations'])
        writer.writeheader()
        writer.writerows(labels_data)
    
    print(f"Conversion completed. Output: {output_dir}")
    print(f"Images: {len(labels_data)}")
    print(f"CSV file: {csv_path}")


def main():
    parser = argparse.ArgumentParser(description='Convert CVAT annotations to training format')
    parser.add_argument('--format', choices=['coco', 'voc'], required=True, help='Input format')
    parser.add_argument('--input', required=True, help='Input annotation file or directory')
    parser.add_argument('--images', required=True, help='Images directory')
    parser.add_argument('--output', required=True, help='Output directory')
    
    args = parser.parse_args()
    
    # 标签映射（类别名称 -> 通道索引）
    label_mapping = {
        'dark_circle': 0,
        'eye_bag': 1,
        'conjunctiva_red': 2,
    }
    
    if args.format == 'coco':
        convert_coco_to_training(args.input, args.images, args.output, label_mapping)
    elif args.format == 'voc':
        convert_voc_to_training(args.input, args.images, args.output, label_mapping)


if __name__ == '__main__':
    main()


