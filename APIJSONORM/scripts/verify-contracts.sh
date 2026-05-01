#!/bin/bash

# APIJSON 核心链路契约验证脚本
# 当 Maven 不可用时，使用此脚本进行手动编译和验证
# 
# 使用方法:
#   ./verify-contracts.sh
#
# 要求:
#   - JDK 8+
#   - javac 编译器

set -e

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║           APIJSON 核心链路契约验证脚本                           ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# 检查 JDK
if ! command -v javac &> /dev/null; then
    echo "错误: 未找到 javac 编译器，请安装 JDK 8 或更高版本"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
echo "检测到 Java 版本: $JAVA_VERSION"
echo ""

# 项目目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APIJSONORM_DIR="$(dirname "$SCRIPT_DIR")"

cd "$APIJSONORM_DIR"

# 编译输出目录
BUILD_DIR="build"
MAIN_CLASSES_DIR="$BUILD_DIR/classes/main"
TEST_CLASSES_DIR="$BUILD_DIR/classes/test"

# 创建目录
mkdir -p "$MAIN_CLASSES_DIR"
mkdir -p "$TEST_CLASSES_DIR"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "【步骤 1/4】编译主源码"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# 查找所有 Java 源文件
MAIN_SOURCES=$(find src/main/java -name "*.java" | sort)
MAIN_SOURCE_COUNT=$(echo "$MAIN_SOURCES" | wc -l)

echo "找到 $MAIN_SOURCE_COUNT 个主源码文件"

# 编译
javac -d "$MAIN_CLASSES_DIR" \
    -sourcepath src/main/java \
    -encoding UTF-8 \
    -source 1.8 \
    -target 1.8 \
    $MAIN_SOURCES 2>&1 || {
    echo "错误: 主源码编译失败"
    exit 1
}

echo "主源码编译成功"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "【步骤 2/4】编译测试源码"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# 查找测试源文件
TEST_SOURCES=$(find src/test/java -name "*.java" | sort)
TEST_SOURCE_COUNT=$(echo "$TEST_SOURCES" | wc -l)

echo "找到 $TEST_SOURCE_COUNT 个测试源码文件"

# 编译测试代码
javac -d "$TEST_CLASSES_DIR" \
    -sourcepath src/test/java \
    -classpath "$MAIN_CLASSES_DIR" \
    -encoding UTF-8 \
    -source 1.8 \
    -target 1.8 \
    $TEST_SOURCES 2>&1 || {
    echo "错误: 测试源码编译失败"
    exit 1
}

echo "测试源码编译成功"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "【步骤 3/4】运行契约验证"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# 运行契约验证套件
java -cp "$TEST_CLASSES_DIR:$MAIN_CLASSES_DIR" \
    apijson.orm.contract.ContractVerificationSuite 2>&1

EXIT_CODE=$?

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "【步骤 4/4】清理临时文件"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# 可选: 保留编译结果以便调试
# rm -rf "$BUILD_DIR"

echo ""
if [ $EXIT_CODE -eq 0 ]; then
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║                         ✓ 验证成功 ✓                            ║"
    echo "║                                                                 ║"
    echo "║  所有核心链路契约验证通过，关键行为未发生漂移。                    ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
else
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║                         ✗ 验证失败 ✗                            ║"
    echo "║                                                                 ║"
    echo "║  核心链路契约被破坏！这表明关键行为发生了漂移。                    ║"
    echo "║  请检查上述失败的测试项，并修复导致契约冲突的代码变更。            ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
fi

exit $EXIT_CODE
