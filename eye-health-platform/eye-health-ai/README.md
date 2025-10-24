# Eye Health Platform - AI模块

## 模块说明
AI模块负责人工智能相关的所有功能，包括：
- AI智能对话
- 个性化推荐
- 健康分析
- 智能客服

## 功能特性
- 多模态AI对话
- 个性化商品推荐
- 健康数据分析
- 智能客服问答
- 语音识别
- 图像识别

## 目录结构
```
src/main/java/com/eyehealth/ai/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # AI实体
├── dto/             # AI DTO
├── vo/              # AI VO
├── chat/            # 对话功能
├── recommend/       # 推荐功能
└── analysis/        # 分析功能
```

## API接口
- POST /api/ai/chat - AI对话
- GET /api/ai/recommend - 个性化推荐
- POST /api/ai/health-analysis - 健康分析
- POST /api/ai/voice-recognize - 语音识别
- POST /api/ai/image-recognize - 图像识别
- GET /api/ai/suggestions - 智能建议
