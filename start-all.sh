#!/bin/bash

# 陪玩平台快速启动脚本

echo "================================"
echo "陪玩平台 - friend-accompany"
echo "快速启动脚本"
echo "================================"

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查Java是否已安装
if ! command -v java &> /dev/null
then
    echo -e "${RED}❌ Java未安装，请先安装Java 17+${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Java版本检查通过${NC}"
java -version

# 检查Maven是否已安装
if ! command -v mvn &> /dev/null
then
    echo -e "${RED}❌ Maven未安装，请先安装Maven${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Maven版本检查通过${NC}"
mvn -v

# 询问是否编译
read -p "是否需要编译项目? (y/n) " compile_choice
if [[ "$compile_choice" == "y" || "$compile_choice" == "Y" ]]; then
    echo -e "${YELLOW}⚙️  正在编译项目...${NC}"
    mvn clean package
    if [ $? -ne 0 ]; then
        echo -e "${RED}❌ 编译失败${NC}"
        exit 1
    fi
    echo -e "${GREEN}✓ 编译成功${NC}"
fi

# 检查JAR文件是否存在
if [ ! -f "companion-user/target/companion-user-1.0.0.jar" ]; then
    echo -e "${RED}❌ 找不到companion-user-1.0.0.jar，请先编译${NC}"
    exit 1
fi

# 启动各个微服务
echo -e "${YELLOW}🚀 正在启动微服务...${NC}"

# 启动用户服务
echo -e "${YELLOW}启动用户服务 (端口 8081)...${NC}"
java -jar companion-user/target/companion-user-1.0.0.jar &
USER_PID=$!
echo -e "${GREEN}✓ 用户服务已启动 (PID: $USER_PID)${NC}"

# 启动订单服务
echo -e "${YELLOW}启动订单服务 (端口 8082)...${NC}"
java -jar companion-order/target/companion-order-1.0.0.jar &
ORDER_PID=$!
echo -e "${GREEN}✓ 订单服务已启动 (PID: $ORDER_PID)${NC}"

# 启动支付服务
echo -e "${YELLOW}启动支付服务 (端口 8083)...${NC}"
java -jar companion-payment/target/companion-payment-1.0.0.jar &
PAYMENT_PID=$!
echo -e "${GREEN}✓ 支付服务已启动 (PID: $PAYMENT_PID)${NC}"

# 启动网关
echo -e "${YELLOW}启动API网关 (端口 8080)...${NC}"
java -jar companion-gateway/target/companion-gateway-1.0.0.jar &
GATEWAY_PID=$!
echo -e "${GREEN}✓ API网关已启动 (PID: $GATEWAY_PID)${NC}"

echo ""
echo "================================"
echo "✓ 所有服务启动成功！"
echo "================================"
echo ""
echo "服务地址:"
echo -e "  ${GREEN}API网关:     http://localhost:8080${NC}"
echo -e "  ${GREEN}用户服务:    http://localhost:8081${NC}"
echo -e "  ${GREEN}订单服务:    http://localhost:8082${NC}"
echo -e "  ${GREEN}支付服务:    http://localhost:8083${NC}"
echo ""
echo "快速测试:"
echo "  curl -X POST http://localhost:8080/api/v1/users/register \\"
echo "    -H 'Content-Type: application/json' \\"
echo "    -d '{\"username\": \"test\", \"password\": \"123456\", \"nickname\": \"测试\", \"gender\": 2, \"role\": 0}'"
echo ""
echo "按 Ctrl+C 停止所有服务"
echo ""

# 等待所有进程
wait $USER_PID $ORDER_PID $PAYMENT_PID $GATEWAY_PID

echo -e "${YELLOW}所有服务已停止${NC}"
