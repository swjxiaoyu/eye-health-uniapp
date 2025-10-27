#!/bin/bash

# CORS配置测试脚本

echo "🚀 开始测试CORS配置..."

# 测试后端服务是否运行
echo "1. 检查后端服务状态..."
if curl -s http://localhost:8080/api/user/login > /dev/null 2>&1; then
    echo "✅ 后端服务正在运行"
else
    echo "❌ 后端服务未运行，请先启动后端服务"
    echo "   启动命令: cd eye-health-platform && mvn spring-boot:run"
    exit 1
fi

# 测试OPTIONS预检请求
echo "2. 测试OPTIONS预检请求..."
OPTIONS_RESPONSE=$(curl -s -X OPTIONS \
  -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type, Authorization" \
  -w "%{http_code}" \
  http://localhost:8080/api/user/login)

if [[ "$OPTIONS_RESPONSE" == "200" ]]; then
    echo "✅ OPTIONS预检请求成功"
else
    echo "❌ OPTIONS预检请求失败，状态码: $OPTIONS_RESPONSE"
fi

# 测试CORS响应头
echo "3. 检查CORS响应头..."
CORS_HEADERS=$(curl -s -I -X OPTIONS \
  -H "Origin: http://localhost:5173" \
  http://localhost:8080/api/user/login)

echo "CORS响应头:"
echo "$CORS_HEADERS" | grep -i "access-control"

# 测试实际POST请求
echo "4. 测试POST请求..."
POST_RESPONSE=$(curl -s -X POST \
  -H "Origin: http://localhost:5173" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}' \
  -w "%{http_code}" \
  http://localhost:8080/api/user/login)

if [[ "$POST_RESPONSE" == *"200" ]]; then
    echo "✅ POST请求成功"
else
    echo "❌ POST请求失败，状态码: ${POST_RESPONSE: -3}"
fi

echo "🎉 CORS配置测试完成！"
echo ""
echo "如果测试失败，请检查："
echo "1. 后端服务是否正常运行"
echo "2. CORS配置是否正确"
echo "3. 防火墙是否阻止了请求"
