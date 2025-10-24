# Eye Health Platform - 健康档案模块

## 模块说明
健康档案模块负责用户健康相关的所有功能，包括：
- 健康档案管理
- 视力检测记录
- 健康数据分析
- 健康建议

## 功能特性
- 健康档案创建和维护
- 视力检测记录
- 健康数据统计
- 健康趋势分析
- 个性化健康建议
- 健康报告生成

## 目录结构
```
src/main/java/com/eyehealth/health/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 健康实体
├── dto/             # 健康DTO
├── vo/              # 健康VO
└── analysis/        # 数据分析
```

## API接口
- GET /api/health/profile - 健康档案
- POST /api/health/profile - 创建健康档案
- PUT /api/health/profile - 更新健康档案
- POST /api/health/vision-test - 视力检测记录
- GET /api/health/records - 健康记录
- GET /api/health/analysis - 健康分析
- GET /api/health/suggestions - 健康建议
