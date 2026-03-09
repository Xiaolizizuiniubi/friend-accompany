@echo off
REM 陪玩平台快速启动脚本

setlocal enabledelayedexpansion

echo ================================
echo 陪玩平台 - friend-accompany
echo 快速启动脚本
echo ================================
echo.

REM 检查Java是否已安装
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java未安装，请先安装Java 17+
    pause
    exit /b 1
)

echo [INFO] Java版本检查通过
java -version
echo.

REM 检查Maven是否已安装
mvn -v >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven未安装，请先安装Maven
    pause
    exit /b 1
)

echo [INFO] Maven版本检查通过
echo.

REM 询问是否编译
set /p compile_choice="是否需要编译项目? (y/n) "
if /i "!compile_choice!"=="y" (
    echo [INFO] 正在编译项目...
    call mvn clean package
    if errorlevel 1 (
        echo [ERROR] 编译失败
        pause
        exit /b 1
    )
    echo [INFO] 编译成功
    echo.
)

REM 检查JAR文件是否存在
if not exist "companion-user\target\companion-user-1.0.0.jar" (
    echo [ERROR] 找不到companion-user-1.0.0.jar，请先编译
    pause
    exit /b 1
)

REM 启动各个微服务
echo [INFO] 正在启动微服务...
echo.

REM 启动用户服务
echo [INFO] 启动用户服务 (端口 8081)...
start "companion-user" java -jar companion-user\target\companion-user-1.0.0.jar
timeout /t 3 /nobreak
echo [INFO] 用户服务已启动

REM 启动订单服务
echo [INFO] 启动订单服务 (端口 8082)...
start "companion-order" java -jar companion-order\target\companion-order-1.0.0.jar
timeout /t 3 /nobreak
echo [INFO] 订单服务已启动

REM 启动支付服务
echo [INFO] 启动支付服务 (端口 8083)...
start "companion-payment" java -jar companion-payment\target\companion-payment-1.0.0.jar
timeout /t 3 /nobreak
echo [INFO] 支付服务已启动

REM 启动网关
echo [INFO] 启动API网关 (端口 8080)...
start "companion-gateway" java -jar companion-gateway\target\companion-gateway-1.0.0.jar
timeout /t 3 /nobreak
echo [INFO] API网关已启动

echo.
echo ================================
echo [OK] 所有服务启动成功！
echo ================================
echo.
echo 服务地址:
echo   API网关:     http://localhost:8080
echo   用户服务:    http://localhost:8081
echo   订单服务:    http://localhost:8082
echo   支付服务:    http://localhost:8083
echo.
echo 快速测试:
echo   curl -X POST http://localhost:8080/api/v1/users/register ^
echo     -H "Content-Type: application/json" ^
echo     -d "{\"username\": \"test\", \"password\": \"123456\", \"nickname\": \"测试\", \"gender\": 2, \"role\": 0}"
echo.
echo 所有服务窗口已打开，关闭相应窗口可停止服务
echo.
pause
