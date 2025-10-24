# 底部导航栏图标说明

由于uniApp需要PNG格式的图标文件，而当前没有对应的图标资源，建议采用以下解决方案：

## 方案1：使用emoji图标（推荐）
修改pages.json中的tabBar配置，移除iconPath和selectedIconPath，只使用文字：

```json
"tabBar": {
    "color": "#7A7E83",
    "selectedColor": "#27ae60",
    "borderStyle": "black",
    "backgroundColor": "#ffffff",
    "list": [
        {
            "pagePath": "pages/index/index",
            "text": "🏠 首页"
        },
        {
            "pagePath": "pages/mall/mall", 
            "text": "🛒 商城"
        },
        {
            "pagePath": "pages/health-record/health-record",
            "text": "📋 档案"
        },
        {
            "pagePath": "pages/profile/profile",
            "text": "👤 我的"
        }
    ]
}
```

## 方案2：创建简单的PNG图标
需要创建以下8个PNG文件：
- home.png (首页图标)
- home-active.png (首页选中图标)
- mall.png (商城图标)
- mall-active.png (商城选中图标)
- health.png (档案图标)
- health-active.png (档案选中图标)
- profile.png (我的图标)
- profile-active.png (我的选中图标)

## 方案3：使用在线图标生成器
可以使用在线工具生成简单的PNG图标，推荐尺寸：81px * 81px

## 当前状态
项目已配置了图标路径，但图标文件不存在，导致显示为空白。建议先使用方案1快速解决，后续再添加自定义图标。
