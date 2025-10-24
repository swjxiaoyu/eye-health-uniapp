# Eye Health Platform - 公共模块

## 模块说明
公共模块包含项目的基础设施代码，包括：
- 基础实体类和DTO
- 工具类
- 配置类
- 异常处理
- 常量定义
- 枚举类

## 目录结构
```
src/main/java/com/eyehealth/common/
├── config/          # 配置类
├── entity/          # 基础实体类
├── dto/             # 数据传输对象
├── vo/              # 视图对象
├── utils/           # 工具类
├── constant/        # 常量
├── exception/       # 异常类
└── enums/           # 枚举类
```

## 依赖说明
- Spring Boot Starter
- Spring Boot Web
- Spring Boot Validation
- Spring Boot Redis
- MyBatis Plus
- MySQL驱动
- Lombok
- Jackson
- Hutool工具类
- JWT
