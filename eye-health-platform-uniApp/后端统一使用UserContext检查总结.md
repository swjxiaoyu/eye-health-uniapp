# 后端统一使用UserContext.getUserId()检查总结

## 🔍 检查结果

经过全面检查，发现后端各个模块的用户ID获取方式不统一，存在以下问题：

### ❌ **问题发现**

#### 1. **订单模块 (OrderController)**
- ❌ 使用 `@RequestHeader("userId")` 获取用户ID
- ❌ 购物车控制器使用硬编码 `userId = 1L`

#### 2. **用户地址模块 (UserAddressController)**
- ❌ 使用 `@RequestHeader(value = "userId", required = false)` 获取用户ID
- ❌ 硬编码 `userId = 1L` 作为默认值

#### 3. **用户模块 (UserController)**
- ✅ 已更新为使用 `UserContext.getUserId()`

#### 4. **健康档案模块 (HealthProfileController)**
- ✅ 已更新为使用 `UserContext.getUserId()`

#### 5. **商品模块 (GoodsController & GoodsCategoryController)**
- ✅ 不需要用户ID（公开接口）

## ✅ **修复完成**

### 1. **订单控制器更新**
```java
// 修改前
@PostMapping("/create")
public ResultVO<OrderVO> createOrder(@RequestHeader("userId") Long userId,
                                    @RequestBody List<Long> cartIds) {
    OrderVO orderVO = orderService.createOrder(userId, cartIds);
    return ResultVO.success("订单创建成功", orderVO);
}

// 修改后
@PostMapping("/create")
public ResultVO<OrderVO> createOrder(@RequestBody List<Long> cartIds) {
    Long userId = UserContext.getUserId();
    if (userId == null) {
        return ResultVO.error("未登录或登录已过期");
    }
    OrderVO orderVO = orderService.createOrder(userId, cartIds);
    return ResultVO.success("订单创建成功", orderVO);
}
```

### 2. **购物车控制器更新**
```java
// 修改前
@PostMapping("/add")
public ResultVO<Void> addToCart(@RequestHeader(value = "userId", required = false) Long userId,
                               @RequestParam Long goodsId,
                               @RequestParam Integer quantity) {
    if (userId == null) {
        userId = 1L; // 使用测试用户ID
    }
    shoppingCartService.addToCart(userId, goodsId, quantity);
    return ResultVO.success("添加到购物车成功");
}

// 修改后
@PostMapping("/add")
public ResultVO<Void> addToCart(@RequestParam Long goodsId,
                               @RequestParam Integer quantity) {
    Long userId = UserContext.getUserId();
    if (userId == null) {
        return ResultVO.error("未登录或登录已过期");
    }
    shoppingCartService.addToCart(userId, goodsId, quantity);
    return ResultVO.success("添加到购物车成功");
}
```

### 3. **用户地址控制器更新**
```java
// 修改前
@GetMapping("/list")
public ResultVO<List<UserAddress>> getAddressList(@RequestHeader(value = "userId", required = false) Long userId) {
    if (userId == null) {
        userId = 1L; // 使用测试用户ID
    }
    List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
    return ResultVO.success(addressList);
}

// 修改后
@GetMapping("/list")
public ResultVO<List<UserAddress>> getAddressList() {
    Long userId = UserContext.getUserId();
    if (userId == null) {
        return ResultVO.error("未登录或登录已过期");
    }
    List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
    return ResultVO.success(addressList);
}
```

## 📊 **统一性检查结果**

### ✅ **已统一的模块**
| 模块 | 控制器 | 状态 | 使用方式 |
|------|--------|------|----------|
| 用户模块 | UserController | ✅ 已统一 | `UserContext.getUserId()` |
| 健康档案模块 | HealthProfileController | ✅ 已统一 | `UserContext.getUserId()` |
| 订单模块 | OrderController | ✅ 已修复 | `UserContext.getUserId()` |
| 购物车模块 | ShoppingCartController | ✅ 已修复 | `UserContext.getUserId()` |
| 用户地址模块 | UserAddressController | ✅ 已修复 | `UserContext.getUserId()` |

### ✅ **不需要用户ID的模块**
| 模块 | 控制器 | 状态 | 说明 |
|------|--------|------|------|
| 商品模块 | GoodsController | ✅ 无需修改 | 公开接口，无需用户ID |
| 商品分类模块 | GoodsCategoryController | ✅ 无需修改 | 公开接口，无需用户ID |

## 🔧 **技术改进**

### 1. **代码简化**
- ✅ 移除了所有 `@RequestHeader("userId")` 参数
- ✅ 移除了所有硬编码的 `userId = 1L`
- ✅ 统一使用 `UserContext.getUserId()` 获取用户ID

### 2. **错误处理统一**
- ✅ 统一的未登录错误处理
- ✅ 统一的错误信息格式
- ✅ 统一的返回结果结构

### 3. **安全性提升**
- ✅ 真正的用户身份验证
- ✅ 数据访问权限控制
- ✅ 防止用户ID伪造

## 📱 **API接口变化**

### 1. **请求参数变化**
```javascript
// 修改前：需要传递userId头
const response = await uni.request({
    url: '/cart/add',
    method: 'POST',
    header: {
        'userId': '1'  // 需要手动传递
    },
    data: {
        goodsId: 1,
        quantity: 1
    }
})

// 修改后：自动从token获取
const response = await uni.request({
    url: '/cart/add',
    method: 'POST',
    header: {
        'Authorization': `Bearer ${token}`  // 自动解析
    },
    data: {
        goodsId: 1,
        quantity: 1
    }
})
```

### 2. **错误处理变化**
```javascript
// 修改前：可能返回硬编码数据
if (userId == null) {
    userId = 1L; // 使用测试用户ID
}

// 修改后：返回明确的错误信息
if (userId == null) {
    return ResultVO.error("未登录或登录已过期");
}
```

## 🎯 **实现效果**

### 1. **代码一致性**
- ✅ 所有需要用户ID的接口都使用 `UserContext.getUserId()`
- ✅ 统一的错误处理方式
- ✅ 统一的参数获取方式

### 2. **安全性**
- ✅ 真正的用户身份验证
- ✅ 数据按用户ID隔离
- ✅ 防止用户ID伪造

### 3. **维护性**
- ✅ 代码更加简洁
- ✅ 逻辑更加清晰
- ✅ 易于维护和扩展

## 📝 **总结**

通过本次检查和修复：

1. **✅ 完全统一** - 所有后端模块都使用 `UserContext.getUserId()` 获取用户ID
2. **✅ 移除硬编码** - 不再有 `userId = 1L` 的硬编码
3. **✅ 统一错误处理** - 所有接口都有统一的未登录处理
4. **✅ 提升安全性** - 真正的用户身份验证和数据隔离
5. **✅ 简化代码** - 控制器方法更加简洁

现在整个后端系统都统一使用ThreadLocal + JWT的方式获取用户ID，实现了真正的线程隔离和用户身份验证！

🎉 **后端用户ID获取方式已完全统一！**
