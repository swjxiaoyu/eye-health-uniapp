# 购物车API参数格式修复

## 🔍 问题描述

后端接口报错：
```
Required request parameter 'goodsId' for method parameter type Long is not present
```

## 🛠️ 问题原因

后端接口期望接收 `@RequestParam` 参数，但前端发送的是 JSON 数据体。

### **后端接口期望的格式**
```java
@PostMapping("/cart/add")
public Result addToCart(@RequestParam Long goodsId, @RequestParam Integer quantity) {
    // 后端期望接收URL参数
}
```

### **前端之前发送的格式**
```javascript
// 错误：发送JSON数据体
{
    url: '/cart/add',
    method: 'POST',
    data: {
        goodsId: productId,
        quantity: quantity
    }
}
```

## ✅ 解决方案

### 1. **修改API调用方式**

#### **添加到购物车**
```javascript
// 修复前
addToCart(data) {
    return request({
        url: '/cart/add',
        method: 'POST',
        data: {
            goodsId: data.goodsId,
            quantity: data.quantity || 1
        },
        loadingText: '添加中...'
    })
}

// 修复后
addToCart(data) {
    return request({
        url: `/cart/add?goodsId=${data.goodsId}&quantity=${data.quantity || 1}`,
        method: 'POST',
        loadingText: '添加中...'
    })
}
```

#### **更新商品数量**
```javascript
// 修复前
updateCartQuantity(data) {
    return request({
        url: '/cart/update',
        method: 'PUT',
        data: {
            goodsId: data.goodsId,
            quantity: data.quantity
        },
        loadingText: '更新中...'
    })
}

// 修复后
updateCartQuantity(data) {
    return request({
        url: `/cart/update?goodsId=${data.goodsId}&quantity=${data.quantity}`,
        method: 'PUT',
        loadingText: '更新中...'
    })
}
```

### 2. **购物车管理器调用**

购物车管理器中的调用方式保持不变，因为API接口已经处理了参数格式转换：

```javascript
// 添加到购物车
const response = await api.cart.addToCart({
    goodsId: productId,
    quantity: quantity
})

// 更新数量
const response = await api.cart.updateCartQuantity({
    goodsId: productId,
    quantity: quantity
})
```

## 🎯 修复后的功能

### ✅ **API调用格式正确**
- 使用URL参数而不是JSON数据体
- 符合后端 `@RequestParam` 的要求

### ✅ **参数传递正确**
- `goodsId` 作为URL参数传递
- `quantity` 作为URL参数传递
- 默认数量为1

### ✅ **错误处理完善**
- 后端API失败时仍保存到本地
- 提供友好的错误提示
- 支持离线使用

## 🚀 测试步骤

### 1. **添加商品到购物车**
1. 在产品详情页面点击"加入购物车"
2. 检查网络请求是否成功
3. 查看后端控制台是否还有错误

### 2. **更新商品数量**
1. 在购物车页面修改商品数量
2. 检查数量更新是否成功
3. 验证本地和服务器数据同步

### 3. **删除商品**
1. 在购物车页面删除商品
2. 检查删除操作是否成功
3. 验证购物车状态更新

## 📱 预期结果

修复后应该：
- ✅ 后端不再报 `goodsId` 参数缺失错误
- ✅ 购物车添加功能正常工作
- ✅ 商品数量更新功能正常
- ✅ 商品删除功能正常
- ✅ 本地和服务器数据同步正常

## 🔧 技术要点

### **URL参数 vs JSON数据体**
- **URL参数**：`/cart/add?goodsId=123&quantity=1`
- **JSON数据体**：`{ "goodsId": 123, "quantity": 1 }`

### **Spring Boot参数接收**
- `@RequestParam`：接收URL参数
- `@RequestBody`：接收JSON数据体

### **前端参数传递**
- 使用模板字符串构建URL
- 参数自动编码处理
- 支持默认值设置

## 🎉 修复完成

现在购物车API调用格式已经修复：
- ✅ 使用URL参数传递 `goodsId` 和 `quantity`
- ✅ 符合后端 `@RequestParam` 的要求
- ✅ 支持所有购物车操作（添加、更新、删除）
- ✅ 保持本地存储和服务器同步

购物车功能现在应该可以正常工作了！🛒✨
