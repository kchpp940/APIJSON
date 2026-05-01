#!/bin/bash

set -e

cd "$(dirname "$0")"/..

echo "========================================"
echo "  APIJSONORM 核心链路测试套件"
echo "========================================"
echo ""

JUNIT_JAR="${HOME}/.m2/repository/junit/junit/4.13.2/junit-4.13.2.jar"
HAMCREST_JAR="${HOME}/.m2/repository/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar"
MAIN_CLASSES="target/classes"
TEST_CLASSES="target/test-classes"

check_deps() {
    if [ ! -f "$JUNIT_JAR" ]; then
        echo "[错误] 找不到 JUnit jar: $JUNIT_JAR"
        echo "请确保 Maven 本地缓存已安装 junit:junit:4.13.2"
        exit 1
    fi
    if [ ! -f "$HAMCREST_JAR" ]; then
        echo "[错误] 找不到 Hamcrest jar: $HAMCREST_JAR"
        exit 1
    fi
    if [ ! -d "$MAIN_CLASSES" ]; then
        echo "[错误] 找不到主类编译目录: $MAIN_CLASSES"
        echo "请先编译主源码 (参考: javac -d target/classes ...)"
        exit 1
    fi
}

compile_tests() {
    echo ">>> 编译测试代码..."
    
    mkdir -p "$TEST_CLASSES"
    
    TEST_SOURCES=(
        "src/test/java/apijson/orm/test/fake/FakeVisitor.java"
        "src/test/java/apijson/orm/test/fake/FakeSQLConfig.java"
        "src/test/java/apijson/orm/test/fake/FakeSQLExecutor.java"
        "src/test/java/apijson/orm/test/fake/FakeVerifier.java"
        "src/test/java/apijson/orm/test/RequestMethodTest.java"
        "src/test/java/apijson/orm/test/PairTest.java"
        "src/test/java/apijson/orm/test/JSONResponseTest.java"
        "src/test/java/apijson/orm/test/JoinTest.java"
        "src/test/java/apijson/orm/test/PermissionOrderTest.java"
        "src/test/java/apijson/orm/test/CrossModuleIntegrationTest.java"
        "src/test/java/apijson/orm/test/AdvancedFeaturesTest.java"
        "src/test/java/apijson/orm/test/AllTests.java"
    )
    
    CP="$MAIN_CLASSES:$JUNIT_JAR"
    
    javac -d "$TEST_CLASSES" \
        -cp "$CP" \
        -encoding UTF-8 \
        -source 1.8 \
        -target 1.8 \
        "${TEST_SOURCES[@]}"
    
    echo "[OK] 测试代码编译成功"
    echo ""
}

run_tests() {
    echo ">>> 运行测试套件..."
    echo ""
    
    CP="$MAIN_CLASSES:$TEST_CLASSES:$JUNIT_JAR:$HAMCREST_JAR"
    
    java -cp "$CP" org.junit.runner.JUnitCore apijson.orm.test.AllTests
    
    echo ""
}

main() {
    check_deps
    compile_tests
    run_tests
    
    echo "========================================"
    echo "  测试完成"
    echo "========================================"
}

main "$@"
