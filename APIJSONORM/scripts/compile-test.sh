#!/bin/bash

set -e

cd "$(dirname "$0")"/..

echo "=== 编译测试 ==="

# 创建输出目录
mkdir -p build/classes/main
mkdir -p build/classes/test

# 编译主源码
echo "编译主源码..."
find src/main/java -name "*.java" > /tmp/main_sources.txt
javac -d build/classes/main \
    -sourcepath src/main/java \
    -encoding UTF-8 \
    -source 1.8 \
    -target 1.8 \
    @/tmp/main_sources.txt 2>&1

echo "主源码编译成功"

# 编译测试源码
echo "编译测试源码..."
find src/test/java -name "*.java" > /tmp/test_sources.txt
javac -d build/classes/test \
    -sourcepath src/test/java \
    -classpath build/classes/main \
    -encoding UTF-8 \
    -source 1.8 \
    -target 1.8 \
    @/tmp/test_sources.txt 2>&1

echo "测试源码编译成功"

# 运行契约验证
echo ""
echo "=== 运行契约验证 ==="
java -cp "build/classes/test:build/classes/main" apijson.orm.contract.ContractVerificationSuite
