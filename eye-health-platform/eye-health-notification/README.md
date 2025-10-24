# Eye Health Platform - 通知模块

## 模块说明
通知模块负责消息通知相关的所有功能，包括：
- 消息推送
- 邮件通知
- 短信通知
- 站内消息

## 功能特性
- 实时消息推送
- 邮件通知
- 短信通知
- 站内消息
- 消息模板管理
- 通知设置

## 目录结构
```
src/main/java/com/eyehealth/notification/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 通知实体
├── dto/             # 通知DTO
├── vo/              # 通知VO
├── websocket/       # WebSocket
├── email/           # 邮件功能
└── sms/             # 短信功能
```

## API接口
- POST /api/notification/send - 发送通知
- GET /api/notification/list - 通知列表
- PUT /api/notification/read - 标记已读
- GET /api/notification/settings - 通知设置
- PUT /api/notification/settings - 更新通知设置
