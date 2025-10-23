# API接口文档

## 接口概述
- **基础URL**: `https://api.eyehealth.com/v1`
- **认证方式**: JWT Token
- **数据格式**: JSON
- **字符编码**: UTF-8

## 通用响应格式

### 成功响应
```json
{
    "code": 200,
    "message": "success",
    "data": {},
    "timestamp": 1640995200000
}
```

### 错误响应
```json
{
    "code": 400,
    "message": "参数错误",
    "data": null,
    "timestamp": 1640995200000
}
```

## 用户管理模块

### 1. 用户注册
- **接口地址**: `POST /auth/register`
- **请求参数**:
```json
{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "phone": "13800138000"
}
```
- **响应数据**:
```json
{
    "code": 200,
    "message": "注册成功",
    "data": {
        "userId": 1,
        "username": "testuser",
        "email": "test@example.com",
        "blockchainAddress": "0x1234...",
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    }
}
```

### 2. 用户登录
- **接口地址**: `POST /auth/login`
- **请求参数**:
```json
{
    "username": "testuser",
    "password": "123456"
}
```
- **响应数据**:
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "userId": 1,
        "username": "testuser",
        "email": "test@example.com",
        "avatar": "https://example.com/avatar.jpg",
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    }
}
```

### 3. 获取用户信息
- **接口地址**: `GET /user/profile`
- **请求头**: `Authorization: Bearer {token}`
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "userId": 1,
        "username": "testuser",
        "email": "test@example.com",
        "phone": "13800138000",
        "avatar": "https://example.com/avatar.jpg",
        "gender": 1,
        "birthday": "1990-01-01",
        "blockchainAddress": "0x1234...",
        "createdAt": "2023-01-01T00:00:00Z"
    }
}
```

### 4. 更新用户信息
- **接口地址**: `PUT /user/profile`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "phone": "13800138001",
    "avatar": "https://example.com/new-avatar.jpg",
    "gender": 1,
    "birthday": "1990-01-01"
}
```

## 眼健康档案模块

### 1. 获取健康档案列表
- **接口地址**: `GET /health/records`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```
page=1&size=10&type=1
```
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "records": [
            {
                "id": 1,
                "recordType": 1,
                "title": "2023年验光单",
                "content": "左眼-2.00D，右眼-1.75D",
                "fileUrl": "https://example.com/prescription.pdf",
                "blockchainHash": "0xabcd...",
                "hospitalName": "北京同仁医院",
                "doctorName": "张医生",
                "recordDate": "2023-01-15",
                "createdAt": "2023-01-15T10:00:00Z"
            }
        ],
        "total": 1,
        "page": 1,
        "size": 10
    }
}
```

### 2. 添加健康档案
- **接口地址**: `POST /health/records`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "recordType": 1,
    "title": "2023年验光单",
    "content": "左眼-2.00D，右眼-1.75D",
    "fileUrl": "https://example.com/prescription.pdf",
    "hospitalName": "北京同仁医院",
    "doctorName": "张医生",
    "recordDate": "2023-01-15"
}
```

### 3. 上传健康档案文件
- **接口地址**: `POST /health/upload`
- **请求头**: `Authorization: Bearer {token}`
- **请求类型**: `multipart/form-data`
- **请求参数**:
```
file: [文件]
type: 1 (1-验光单 2-检查报告 3-用药记录 4-用眼习惯)
```

## 产品管理模块

### 1. 获取产品列表
- **接口地址**: `GET /products`
- **请求参数**:
```
page=1&size=20&categoryId=1&keyword=叶黄素&sortBy=price&sortOrder=asc
```
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "products": [
            {
                "id": 1,
                "name": "蓝莓叶黄素软胶囊",
                "description": "富含叶黄素和蓝莓提取物",
                "categoryId": 1,
                "brand": "护眼专家",
                "price": 89.00,
                "originalPrice": 120.00,
                "stock": 100,
                "sales": 500,
                "rating": 4.8,
                "reviewCount": 128,
                "mainImage": "https://example.com/product1.jpg",
                "images": ["https://example.com/product1-1.jpg", "https://example.com/product1-2.jpg"],
                "specifications": {
                    "weight": "60粒/瓶",
                    "ingredients": "叶黄素、蓝莓提取物",
                    "suitable": "成人"
                },
                "blockchainHash": "0xefgh...",
                "qrCode": "https://example.com/qr1.png"
            }
        ],
        "total": 1,
        "page": 1,
        "size": 20
    }
}
```

### 2. 获取产品详情
- **接口地址**: `GET /products/{id}`
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "id": 1,
        "name": "蓝莓叶黄素软胶囊",
        "description": "富含叶黄素和蓝莓提取物，有效保护眼睛健康",
        "categoryId": 1,
        "brand": "护眼专家",
        "price": 89.00,
        "originalPrice": 120.00,
        "stock": 100,
        "sales": 500,
        "rating": 4.8,
        "reviewCount": 128,
        "mainImage": "https://example.com/product1.jpg",
        "images": ["https://example.com/product1-1.jpg", "https://example.com/product1-2.jpg"],
        "specifications": {
            "weight": "60粒/瓶",
            "ingredients": "叶黄素、蓝莓提取物",
            "suitable": "成人",
            "dosage": "每日1-2粒"
        },
        "usageMethod": "饭后服用，每日1-2粒",
        "precautions": "孕妇及哺乳期妇女慎用",
        "blockchainHash": "0xefgh...",
        "qrCode": "https://example.com/qr1.png",
        "traceability": {
            "batchNumber": "LT202301001",
            "rawMaterialSource": "美国进口叶黄素",
            "productionDate": "2023-01-01",
            "expiryDate": "2025-01-01",
            "qualityCertificate": "https://example.com/cert1.pdf",
            "testReport": "https://example.com/test1.pdf"
        }
    }
}
```

### 3. 产品溯源查询
- **接口地址**: `GET /products/traceability/{verificationCode}`
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "productId": 1,
        "productName": "蓝莓叶黄素软胶囊",
        "batchNumber": "LT202301001",
        "rawMaterialSource": "美国进口叶黄素",
        "productionDate": "2023-01-01",
        "expiryDate": "2025-01-01",
        "qualityCertificate": "https://example.com/cert1.pdf",
        "testReport": "https://example.com/test1.pdf",
        "blockchainHash": "0xefgh...",
        "verificationStatus": "valid",
        "verificationTime": "2023-01-15T10:00:00Z"
    }
}
```

## 智能推荐模块

### 1. 获取个性化推荐
- **接口地址**: `GET /recommendations`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```
type=1&limit=10
```
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "recommendations": [
            {
                "productId": 1,
                "productName": "蓝莓叶黄素软胶囊",
                "recommendationType": 1,
                "confidenceScore": 0.95,
                "reason": "根据您的验光单显示有轻度近视，叶黄素有助于保护视网膜",
                "price": 89.00,
                "mainImage": "https://example.com/product1.jpg",
                "aiModelVersion": "v1.0"
            }
        ],
        "total": 1
    }
}
```

### 2. 基于症状推荐
- **接口地址**: `POST /recommendations/symptoms`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "symptoms": ["眼疲劳", "干眼症"],
    "ageGroup": "adult",
    "workType": "office"
}
```

## 订单管理模块

### 1. 创建订单
- **接口地址**: `POST /orders`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "items": [
        {
            "productId": 1,
            "quantity": 2
        }
    ],
    "shippingAddress": {
        "name": "张三",
        "phone": "13800138000",
        "province": "北京市",
        "city": "北京市",
        "district": "朝阳区",
        "address": "某某街道123号",
        "postalCode": "100000"
    },
    "remark": "请尽快发货"
}
```

### 2. 获取订单列表
- **接口地址**: `GET /orders`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```
page=1&size=10&status=2
```

### 3. 获取订单详情
- **接口地址**: `GET /orders/{orderId}`
- **请求头**: `Authorization: Bearer {token}`

### 4. 取消订单
- **接口地址**: `PUT /orders/{orderId}/cancel`
- **请求头**: `Authorization: Bearer {token}`

### 5. 确认收货
- **接口地址**: `PUT /orders/{orderId}/confirm`
- **请求头**: `Authorization: Bearer {token}`

## 支付模块

### 1. 创建支付订单
- **接口地址**: `POST /payments`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "orderId": 1,
    "paymentMethod": 1,
    "amount": 178.00
}
```

### 2. 支付回调
- **接口地址**: `POST /payments/callback`
- **请求参数**: 支付平台回调参数

## 评价模块

### 1. 添加评价
- **接口地址**: `POST /reviews`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "productId": 1,
    "orderId": 1,
    "rating": 5,
    "content": "效果很好，推荐购买",
    "images": ["https://example.com/review1.jpg"],
    "isAnonymous": 0
}
```

### 2. 获取产品评价
- **接口地址**: `GET /products/{productId}/reviews`
- **请求参数**:
```
page=1&size=10&rating=5
```

## 智能合约模块

### 1. 触发自动退款
- **接口地址**: `POST /contracts/refund`
- **请求头**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
    "orderId": 1,
    "reason": "产品与描述不符",
    "evidence": ["https://example.com/evidence1.jpg"]
}
```

### 2. 获取合约状态
- **接口地址**: `GET /contracts/{contractId}/status`
- **请求头**: `Authorization: Bearer {token}`

## 系统配置模块

### 1. 获取系统配置
- **接口地址**: `GET /configs`
- **响应数据**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "blockchainNetwork": "ethereum",
        "aiModelVersion": "v1.0",
        "refundDays": 90,
        "minOrderAmount": 50.00,
        "freeShippingAmount": 200.00
    }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 用户名已存在 |
| 1002 | 邮箱已存在 |
| 1003 | 手机号已存在 |
| 1004 | 用户名或密码错误 |
| 1005 | Token已过期 |
| 2001 | 产品库存不足 |
| 2002 | 订单状态错误 |
| 2003 | 支付失败 |
| 3001 | 区块链交易失败 |
| 3002 | 智能合约执行失败 |
| 4001 | AI推荐服务异常 |
| 4002 | 文件上传失败 |
