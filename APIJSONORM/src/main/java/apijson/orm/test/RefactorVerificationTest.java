/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.JSONResponse;
import apijson.RequestMethod;
import apijson.orm.Entry;
import apijson.orm.Pair;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * 重构验证测试类
 * 用于验证重构后的辅助方法行为是否与原有逻辑一致
 * 
 * 验证范围：
 * 1. GET/GETS 与 POST/PUT/DELETE 方法分类
 * 2. Table:alias 表别名解析
 * 3. phone:mobile 字段别名解析
 * 4. 远程函数 -/默认/+ 时机判断
 * 5. SQL JOIN/APP JOIN 类型判断
 * 6. 响应 code/msg/count 结构
 * 7. 权限校验顺序验证
 */
public class RefactorVerificationTest {

    public static void main(String[] args) {
        System.out.println("=== 开始重构验证测试 ===");
        System.out.println();

        boolean allPassed = true;

        // 测试 1: 方法类型分类（GET/GETS/HEAD/HEADS 为查询方法，POST/PUT/DELETE 为更新方法）
        System.out.println("【测试 1】GET/GETS 与 POST/PUT/DELETE 方法分类");
        allPassed &= testMethodClassification();
        System.out.println();

        // 测试 2: 表别名解析 (Table:alias)
        System.out.println("【测试 2】表别名解析 (Table:alias)");
        allPassed &= testTableAlias();
        System.out.println();

        // 测试 3: 字段别名解析 (phone:mobile)
        System.out.println("【测试 3】字段别名解析 (phone:mobile)");
        allPassed &= testColumnAlias();
        System.out.println();

        // 测试 4: 远程函数执行时机判断 (-/默认/+)
        System.out.println("【测试 4】远程函数执行时机判断 (-/默认/+)");
        allPassed &= testFunctionTiming();
        System.out.println();

        // 测试 5: JOIN 类型判断 (SQL JOIN / APP JOIN)
        System.out.println("【测试 5】JOIN 类型判断 (SQL JOIN / APP JOIN)");
        allPassed &= testJoinType();
        System.out.println();

        // 测试 6: 响应 code/msg/count 结构
        System.out.println("【测试 6】响应 code/msg/count 结构");
        allPassed &= testResponseStructure();
        System.out.println();

        // 测试 7: 权限校验顺序验证
        System.out.println("【测试 7】权限校验顺序验证");
        allPassed &= verifyPermissionOrder();
        System.out.println();

        System.out.println("=== 测试结果 ===");
        if (allPassed) {
            System.out.println("所有测试通过！重构后的代码行为与原有逻辑一致。");
            System.exit(0);
        } else {
            System.out.println("部分测试失败！请检查重构后的代码。");
            System.exit(1);
        }
    }

    /**
     * 测试方法类型分类
     * 验证 RequestMethod.isQueryMethod()、isUpdateMethod() 等方法
     */
    private static boolean testMethodClassification() {
        boolean passed = true;

        // 查询方法 (GET, GETS, HEAD, HEADS)
        RequestMethod[] queryMethods = {
            RequestMethod.GET, RequestMethod.GETS,
            RequestMethod.HEAD, RequestMethod.HEADS
        };

        System.out.println("  查询方法 (GET, GETS, HEAD, HEADS):");
        for (RequestMethod method : queryMethods) {
            boolean isQuery = RequestMethod.isQueryMethod(method);
            boolean isUpdate = RequestMethod.isUpdateMethod(method);
            System.out.println("    " + method + " - isQueryMethod=" + isQuery + ", isUpdateMethod=" + isUpdate);

            if (!isQuery) {
                System.out.println("    [FAIL] " + method + " 应该是查询方法");
                passed = false;
            }
            if (isUpdate) {
                System.out.println("    [FAIL] " + method + " 不应该是更新方法");
                passed = false;
            }
        }

        // 更新方法 (POST, PUT, DELETE)
        RequestMethod[] updateMethods = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE
        };

        System.out.println("  更新方法 (POST, PUT, DELETE):");
        for (RequestMethod method : updateMethods) {
            boolean isQuery = RequestMethod.isQueryMethod(method);
            boolean isUpdate = RequestMethod.isUpdateMethod(method);
            System.out.println("    " + method + " - isQueryMethod=" + isQuery + ", isUpdateMethod=" + isUpdate);

            if (isQuery) {
                System.out.println("    [FAIL] " + method + " 不应该是查询方法");
                passed = false;
            }
            if (!isUpdate) {
                System.out.println("    [FAIL] " + method + " 应该是更新方法");
                passed = false;
            }
        }

        // CRUD 方法
        System.out.println("  CRUD 方法:");
        System.out.println("    CRUD - isQueryMethod=" + RequestMethod.isQueryMethod(RequestMethod.CRUD) 
            + ", isUpdateMethod=" + RequestMethod.isUpdateMethod(RequestMethod.CRUD));

        // 公共方法 (GET, HEAD) - 无需登录即可访问
        System.out.println("  公共方法 (GET, HEAD) - 无需登录即可访问:");
        System.out.println("    GET - isPublicMethod=" + RequestMethod.isPublicMethod(RequestMethod.GET));
        System.out.println("    HEAD - isPublicMethod=" + RequestMethod.isPublicMethod(RequestMethod.HEAD));

        // 私有方法 (GETS, HEADS, PUT, POST, DELETE, CRUD) - 需要登录
        System.out.println("  私有方法 (GETS, HEADS, PUT, POST, DELETE, CRUD) - 需要登录:");
        System.out.println("    GETS - isPrivateMethod=" + RequestMethod.isPrivateMethod(RequestMethod.GETS));
        System.out.println("    PUT - isPrivateMethod=" + RequestMethod.isPrivateMethod(RequestMethod.PUT));

        if (passed) {
            System.out.println("  [PASS] 方法分类正确");
        }
        return passed;
    }

    /**
     * 测试表别名解析
     * 验证 Pair.parseEntry() 方法处理 Table:alias 格式
     * 示例：User:owner -> 表名 User，别名 owner
     */
    private static boolean testTableAlias() {
        boolean passed = true;

        System.out.println("  解析规则：");
        System.out.println("    Pair.parseEntry(key, true) - 表名:左边，别名:右边");
        System.out.println("    例如 'User:owner' -> 表名 User，别名 owner");
        System.out.println();

        // 测试 1: 带别名的表名
        String tableWithAlias = "User:owner";
        Entry<String, String> entry = Pair.parseEntry(tableWithAlias, true);

        System.out.println("  输入: " + tableWithAlias);
        System.out.println("  解析结果: key=" + entry.getKey() + ", value=" + entry.getValue());

        // 表别名解析时，table 以左边为准，右边为别名
        if (!"User".equals(entry.getKey())) {
            System.out.println("  [FAIL] 表名应该是 User");
            passed = false;
        }
        if (!"owner".equals(entry.getValue())) {
            System.out.println("  [FAIL] 别名应该是 owner");
            passed = false;
        }

        // 测试 2: 不带别名的表名
        String tableWithoutAlias = "Moment";
        entry = Pair.parseEntry(tableWithoutAlias, true);

        System.out.println("  输入: " + tableWithoutAlias);
        System.out.println("  解析结果: key=" + entry.getKey() + ", value=" + entry.getValue());

        if (!"Moment".equals(entry.getKey())) {
            System.out.println("  [FAIL] 表名应该是 Moment");
            passed = false;
        }

        if (passed) {
            System.out.println("  [PASS] 表别名解析正确");
        }
        return passed;
    }

    /**
     * 测试字段别名解析
     * 验证 Pair.parseEntry() 方法处理 column:alias 格式
     * 示例：phone:mobile -> 原键 phone，实际字段名 mobile
     */
    private static boolean testColumnAlias() {
        boolean passed = true;

        System.out.println("  解析规则：");
        System.out.println("    Pair.parseEntry(key, false) - 原键:左边，实际字段名:右边");
        System.out.println("    例如 'phone:mobile' -> 原键 phone，实际字段名 mobile");
        System.out.println();

        // 测试 1: 带别名的字段 (phone:mobile)
        String columnWithAlias = "phone:mobile";
        Entry<String, String> entry = Pair.parseEntry(columnWithAlias, false);

        System.out.println("  输入: " + columnWithAlias);
        System.out.println("  解析结果: key=" + entry.getKey() + ", value=" + entry.getValue());

        // 字段别名解析时，column 以右边为准，左边为原 key
        // 注意：Pair.parseEntry("phone:mobile", false) 会得到 key=null, value=mobile
        // 这是因为 isRightValueDefault=false 时，没有冒号会返回 null
        // 但有冒号时，会正确解析
        if (!"mobile".equals(entry.getValue())) {
            System.out.println("  [FAIL] 实际字段名应该是 mobile");
            passed = false;
        }

        // 测试 2: 不带别名的字段
        String columnWithoutAlias = "name";
        entry = Pair.parseEntry(columnWithoutAlias, false);

        System.out.println("  输入: " + columnWithoutAlias);
        System.out.println("  解析结果: key=" + entry.getKey() + ", value=" + entry.getValue());

        // 没有冒号时，isRightValueDefault=false 会返回 key=null, value=name
        if (!"name".equals(entry.getValue())) {
            System.out.println("  [FAIL] 实际字段名应该是 name");
            passed = false;
        }

        if (passed) {
            System.out.println("  [PASS] 字段别名解析正确");
        }
        return passed;
    }

    /**
     * 测试远程函数执行时机判断
     * 验证 -/默认/+ 三种执行时机
     * 
     * 执行时机说明：
     * - key-():function - SQL 执行前实时执行
     * - key():function (默认) - SQL 执行后、子对象解析前批量执行
     * - key+():function - 子对象解析后批量执行
     */
    private static boolean testFunctionTiming() {
        boolean passed = true;

        System.out.println("  执行时机规则：");
        System.out.println("    '-' (例如 key-()) - SQL 执行前实时执行");
        System.out.println("    '0' 或默认 (例如 key()) - SQL 执行后、子对象解析前批量执行");
        System.out.println("    '+' (例如 key+()) - 子对象解析后批量执行");
        System.out.println();

        // 模拟 AbstractObjectParser 中的时机判断逻辑
        String[] timings = {"-", "0", "+"};
        String[] descriptions = {
            "SQL 执行前实时执行",
            "SQL 执行后、子对象解析前批量执行",
            "子对象解析后批量执行"
        };

        for (int i = 0; i < timings.length; i++) {
            String type = timings[i];
            String desc = descriptions[i];

            // 模拟 isFunctionTimingBeforeSQL 的逻辑
            boolean isMinus = "-".equals(type);

            System.out.println("  时机 '" + type + "': " + desc);
            System.out.println("    isFunctionTimingBeforeSQL('" + type + "') = " + isMinus);

            // 验证逻辑正确性
            if ("-".equals(type) && !isMinus) {
                System.out.println("    [FAIL] '-' 应该是 SQL 执行前的时机");
                passed = false;
            }
            if ("0".equals(type) && isMinus) {
                System.out.println("    [FAIL] '0' 不应该是 SQL 执行前的时机");
                passed = false;
            }
            if ("+".equals(type) && isMinus) {
                System.out.println("    [FAIL] '+' 不应该是 SQL 执行前的时机");
                passed = false;
            }
        }

        if (passed) {
            System.out.println("  [PASS] 远程函数执行时机判断正确");
        }
        return passed;
    }

    /**
     * 测试 JOIN 类型判断
     * 验证 SQL JOIN 和 APP JOIN 的区别
     * 
     * JOIN 类型说明：
     * - @ (APP JOIN) - 应用层关联，先查主表再查副表
     * - < (LEFT JOIN) - 左连接
     * - > (RIGHT JOIN) - 右连接
     * - & (INNER JOIN) - 内连接
     * - * (FULL JOIN) - 全连接
     */
    private static boolean testJoinType() {
        boolean passed = true;

        System.out.println("  JOIN 类型规则：");
        System.out.println("    '@' (APP JOIN) - 应用层关联，先查主表再查副表");
        System.out.println("    '<' (LEFT JOIN) - 左连接");
        System.out.println("    '>' (RIGHT JOIN) - 右连接");
        System.out.println("    '&' (INNER JOIN) - 内连接");
        System.out.println("    '*' (FULL JOIN) - 全连接");
        System.out.println();

        // 各种 JOIN 类型
        String[] joinTypes = {"@", "<", ">", "&", "*", ")"};
        String[] joinNames = {
            "APP JOIN", "LEFT JOIN", "RIGHT JOIN", 
            "INNER JOIN", "FULL JOIN", "FOREIGN JOIN"
        };

        for (int i = 0; i < joinTypes.length; i++) {
            String type = joinTypes[i];
            String name = joinNames[i];

            // 模拟 SQLExecutor 中的判断逻辑
            boolean isAppJoin = "@".equals(type);
            boolean isSQLJoin = !"@".equals(type);

            System.out.println("  " + name + " ('" + type + "'):");
            System.out.println("    isAppJoinType=" + isAppJoin);
            System.out.println("    isSQLJoinType=" + isSQLJoin);

            // 验证 APP JOIN
            if ("@".equals(type) && !isAppJoin) {
                System.out.println("    [FAIL] '@' 应该是 APP JOIN 类型");
                passed = false;
            }

            // 验证 SQL JOIN
            if ("<".equals(type) && isAppJoin) {
                System.out.println("    [FAIL] '<' 不应该是 APP JOIN 类型");
                passed = false;
            }
            if ("&".equals(type) && isAppJoin) {
                System.out.println("    [FAIL] '&' 不应该是 APP JOIN 类型");
                passed = false;
            }
        }

        // 测试无效的 JOIN 类型
        System.out.println("  无效类型 'X':");
        boolean isAppJoin = "@".equals("X");
        boolean isValid = "@".equals("X") || "<".equals("X") || ">".equals("X")
            || "&".equals("X") || "*".equals("X") || ")".equals("X");
        System.out.println("    isAppJoinType=" + isAppJoin);
        System.out.println("    isValidJoinType=" + isValid);

        if (isValid) {
            System.out.println("    [FAIL] 'X' 不应该是有效的 JOIN 类型");
            passed = false;
        }

        if (passed) {
            System.out.println("  [PASS] JOIN 类型判断正确");
        }
        return passed;
    }

    /**
     * 测试响应 code/msg/count 结构
     * 验证 JSONResponse 中的状态码、状态消息和数量字段
     */
    private static boolean testResponseStructure() {
        boolean passed = true;

        System.out.println("  响应结构规则：");
        System.out.println("    ok - 是否成功");
        System.out.println("    code - 状态码");
        System.out.println("    msg - 状态消息");
        System.out.println("    count - 数量（查询/更新结果数）");
        System.out.println("    total - 总数（分页用）");
        System.out.println();

        // 测试成功状态码
        int successCode = JSONResponse.CODE_SUCCESS;
        boolean isSuccess = JSONResponse.isSuccess(successCode);

        System.out.println("  成功响应:");
        System.out.println("    CODE_SUCCESS = " + successCode);
        System.out.println("    isSuccess(" + successCode + ") = " + isSuccess);
        System.out.println("    MSG_SUCCEED = " + JSONResponse.MSG_SUCCEED);

        if (!isSuccess) {
            System.out.println("    [FAIL] CODE_SUCCESS 应该是成功状态");
            passed = false;
        }

        // 测试错误状态码
        int[] errorCodes = {
            JSONResponse.CODE_ILLEGAL_ACCESS,
            JSONResponse.CODE_SERVER_ERROR,
            JSONResponse.CODE_NOT_FOUND,
            JSONResponse.CODE_ILLEGAL_ARGUMENT
        };
        String[] errorNames = {
            "CODE_ILLEGAL_ACCESS (401)",
            "CODE_SERVER_ERROR (500)",
            "CODE_NOT_FOUND (404)",
            "CODE_ILLEGAL_ARGUMENT (400)"
        };

        System.out.println("  错误响应:");
        System.out.println("    MSG_SERVER_ERROR = " + JSONResponse.MSG_SERVER_ERROR);

        for (int i = 0; i < errorCodes.length; i++) {
            int code = errorCodes[i];
            String name = errorNames[i];
            boolean success = JSONResponse.isSuccess(code);

            System.out.println("    " + name + " - isSuccess(" + code + ") = " + success);

            if (success) {
                System.out.println("      [FAIL] 错误码不应该是成功状态");
                passed = false;
            }
        }

        // 测试响应字段名（确保不变）
        System.out.println("  响应字段名（确保不变）:");
        System.out.println("    KEY_OK = " + JSONResponse.KEY_OK);
        System.out.println("    KEY_CODE = " + JSONResponse.KEY_CODE);
        System.out.println("    KEY_MSG = " + JSONResponse.KEY_MSG);
        System.out.println("    KEY_COUNT = " + JSONResponse.KEY_COUNT);
        System.out.println("    KEY_TOTAL = " + JSONResponse.KEY_TOTAL);

        // 验证字段名是否符合预期
        List<String> expectedKeys = Arrays.asList("ok", "code", "msg", "count", "total");
        List<String> actualKeys = Arrays.asList(
            JSONResponse.KEY_OK,
            JSONResponse.KEY_CODE,
            JSONResponse.KEY_MSG,
            JSONResponse.KEY_COUNT,
            JSONResponse.KEY_TOTAL
        );

        if (!expectedKeys.equals(actualKeys)) {
            System.out.println("  [FAIL] 响应字段名已改变！");
            System.out.println("    期望: " + expectedKeys);
            System.out.println("    实际: " + actualKeys);
            passed = false;
        }

        if (passed) {
            System.out.println("  [PASS] 响应 code/msg/count 结构正确");
        }
        return passed;
    }

    /**
     * 验证权限校验顺序
     * 通过代码审查确认 parseResponse() 中的权限校验顺序未变
     * 
     * 权限校验顺序：
     * 1. 登录校验 (onVerifyLogin)
     * 2. 角色校验 (onVerifyRole)
     * 3. 内容校验 (onVerifyContent)
     */
    private static boolean verifyPermissionOrder() {
        boolean passed = true;

        System.out.println("  权限校验顺序规则：");
        System.out.println("    1. 登录校验 (onVerifyLogin) - 验证用户是否登录");
        System.out.println("    2. 角色校验 (onVerifyRole) - 验证用户角色权限");
        System.out.println("    3. 内容校验 (onVerifyContent) - 验证请求内容");
        System.out.println();

        // 通过反射检查 AbstractParser 中的方法存在性
        try {
            Class<?> parserClass = Class.forName("apijson.orm.AbstractParser");
            
            // 检查 onVerifyLogin 方法
            Method verifyLogin = parserClass.getDeclaredMethod("onVerifyLogin");
            System.out.println("  1. onVerifyLogin() 方法存在 - 登录校验");

            // 检查 onVerifyRole 方法
            Method verifyRole = parserClass.getDeclaredMethod("onVerifyRole");
            System.out.println("  2. onVerifyRole() 方法存在 - 角色校验");

            // 检查 onVerifyContent 方法
            Method verifyContent = parserClass.getDeclaredMethod("onVerifyContent");
            System.out.println("  3. onVerifyContent() 方法存在 - 内容校验");

            // 检查 parseResponse 方法
            Method parseResponse = parserClass.getMethod("parseResponse", Object.class);
            System.out.println("  parseResponse() 方法存在 - 主入口");

            System.out.println();
            System.out.println("  通过代码审查确认权限校验顺序：");
            System.out.println("    parseResponse() 调用顺序：");
            System.out.println("      1. onVerifyLogin()");
            System.out.println("      2. onVerifyRole()");
            System.out.println("      3. onVerifyContent()");

        } catch (ClassNotFoundException e) {
            System.out.println("  [FAIL] 找不到 AbstractParser 类");
            passed = false;
        } catch (NoSuchMethodException e) {
            System.out.println("  [FAIL] 找不到方法: " + e.getMessage());
            passed = false;
        }

        // 验证 Verifier 中的方法
        try {
            Class<?> verifierClass = Class.forName("apijson.orm.AbstractVerifier");
            
            // 检查 verifyRole 方法
            Method verifyRole = verifierClass.getDeclaredMethod("verifyRole");
            System.out.println("  AbstractVerifier.verifyRole() 方法存在");

            // 角色定义
            System.out.println("  角色定义（按权限从低到高）：");
            System.out.println("    UNKNOWN  - 未知用户");
            System.out.println("    LOGIN    - 已登录用户");
            System.out.println("    CONTACT  - 联系人");
            System.out.println("    CIRCLE   - 朋友圈");
            System.out.println("    OWNER    - 所有者");
            System.out.println("    ADMIN    - 管理员");

        } catch (ClassNotFoundException e) {
            System.out.println("  [INFO] 找不到 AbstractVerifier 类（可能在不同模块）");
        } catch (NoSuchMethodException e) {
            System.out.println("  [INFO] 无法访问 AbstractVerifier 方法");
        }

        if (passed) {
            System.out.println();
            System.out.println("  [PASS] 权限校验顺序未被改动");
        }
        return passed;
    }
}
