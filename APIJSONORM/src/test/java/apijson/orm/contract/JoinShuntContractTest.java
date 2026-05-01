/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;

import apijson.JSON;
import apijson.orm.Join;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - SQL JOIN 与 APP JOIN 分流识别
 * 
 * 契约 ID: JOIN_SHUNT
 * 描述: 验证 JOIN 类型的分流逻辑和识别方式
 * 
 * 验证点:
 * 1. JOIN 类型常量："@" (APP), "<" (LEFT), ">" (RIGHT), "&" (INNER), "*" (CROSS), "|" (FULL), "!" (OUTER), "^" (SIDE), "(" (ANTI), ")" (FOREIGN), "~" (ASOF)
 * 2. isAppJoin() - 只有 joinType == "@" 时返回 true
 * 3. isSQLJoin() - 返回 !isAppJoin()
 * 4. 静态方法 Join.isAppJoin(j) / Join.isSQLJoin(j)
 */
public class JoinShuntContractTest {

    public static final String CONTRACT_ID = "JOIN_SHUNT";
    public static final String CONTRACT_NAME = "SQL JOIN 与 APP JOIN 分流识别";

    public void runAllTests() {
        testAppJoinShunt();
        testSQLJoinShunt();
        testJoinTypeCategory();
        testStaticHelperMethods();
    }

    /**
     * 验证 APP JOIN 分流
     * 契约: 只有 joinType == "@" 时 isAppJoin() 返回 true
     */
    private void testAppJoinShunt() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "APP JOIN 分流识别";

        Join<Object, Map<String, Object>, List<Object>> appJoin = new Join<>();
        appJoin.setJoinType("@");

        assertContract(subContractId, subContractName,
            appJoin.isAppJoin(),
            "joinType = \"@\" 时 isAppJoin() 应返回 true");

        assertContract(subContractId, subContractName,
            !appJoin.isSQLJoin(),
            "APP JOIN 的 isSQLJoin() 应返回 false");

        Join<Object, Map<String, Object>, List<Object>> nonAppJoin = new Join<>();
        nonAppJoin.setJoinType("<");

        assertContract(subContractId, subContractName,
            !nonAppJoin.isAppJoin(),
            "joinType = \"<\" 时 isAppJoin() 应返回 false");

        assertContract(subContractId, subContractName,
            nonAppJoin.isSQLJoin(),
            "非 APP JOIN 的 isSQLJoin() 应返回 true");
    }

    /**
     * 验证 SQL JOIN 分流
     * 契约: 所有非 "@" 类型的 joinType 都是 SQL JOIN
     */
    private void testSQLJoinShunt() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "SQL JOIN 分流识别";

        String[] sqlJoinTypes = {
            "<",   // LEFT JOIN
            ">",   // RIGHT JOIN
            "&",   // INNER JOIN
            "*",   // CROSS JOIN
            "|",   // FULL JOIN
            "!",   // OUTER JOIN
            "^",   // SIDE JOIN
            "(",   // ANTI JOIN
            ")",   // FOREIGN JOIN
            "~",   // ASOF JOIN
            ""     // 默认 FULL JOIN
        };

        for (String joinType : sqlJoinTypes) {
            Join<Object, Map<String, Object>, List<Object>> join = new Join<>();
            join.setJoinType(joinType);

            assertContract(subContractId, subContractName,
                !join.isAppJoin(),
                "joinType = \"" + joinType + "\" 时 isAppJoin() 应返回 false");

            assertContract(subContractId, subContractName,
                join.isSQLJoin(),
                "joinType = \"" + joinType + "\" 时 isSQLJoin() 应返回 true");
        }
    }

    /**
     * 验证 JOIN 类型分类
     * 契约: 各类 JOIN 类型的辅助方法返回正确值
     */
    private void testJoinTypeCategory() {
        String subContractId = CONTRACT_ID + "_03";
        String subContractName = "JOIN 类型分类验证";

        Join<Object, Map<String, Object>, List<Object>> leftJoin = new Join<>();
        leftJoin.setJoinType("<");
        assertContract(subContractId, subContractName,
            leftJoin.isLeftJoin(),
            "joinType = \"<\" 时 isLeftJoin() 应返回 true");

        Join<Object, Map<String, Object>, List<Object>> rightJoin = new Join<>();
        rightJoin.setJoinType(">");
        assertContract(subContractId, subContractName,
            rightJoin.isRightJoin(),
            "joinType = \">\" 时 isRightJoin() 应返回 true");

        Join<Object, Map<String, Object>, List<Object>> innerJoin = new Join<>();
        innerJoin.setJoinType("&");
        assertContract(subContractId, subContractName,
            innerJoin.isInnerJoin(),
            "joinType = \"&\" 时 isInnerJoin() 应返回 true");

        Join<Object, Map<String, Object>, List<Object>> crossJoin = new Join<>();
        crossJoin.setJoinType("*");
        assertContract(subContractId, subContractName,
            crossJoin.isCrossJoin(),
            "joinType = \"*\" 时 isCrossJoin() 应返回 true");

        Join<Object, Map<String, Object>, List<Object>> fullJoin1 = new Join<>();
        fullJoin1.setJoinType("");
        assertContract(subContractId, subContractName,
            fullJoin1.isFullJoin(),
            "joinType = \"\" 时 isFullJoin() 应返回 true");

        Join<Object, Map<String, Object>, List<Object>> fullJoin2 = new Join<>();
        fullJoin2.setJoinType("|");
        assertContract(subContractId, subContractName,
            fullJoin2.isFullJoin(),
            "joinType = \"|\" 时 isFullJoin() 应返回 true");
    }

    /**
     * 验证静态辅助方法
     * 契约: Join.isAppJoin(j) 和 Join.isSQLJoin(j) 应正确处理 null
     */
    private void testStaticHelperMethods() {
        String subContractId = CONTRACT_ID + "_04";
        String subContractName = "静态辅助方法验证";

        Join<Object, Map<String, Object>, List<Object>> appJoin = new Join<>();
        appJoin.setJoinType("@");

        Join<Object, Map<String, Object>, List<Object>> sqlJoin = new Join<>();
        sqlJoin.setJoinType("<");

        assertContract(subContractId, subContractName,
            Join.isAppJoin(appJoin),
            "Join.isAppJoin(appJoin) 应返回 true");

        assertContract(subContractId, subContractName,
            !Join.isAppJoin(sqlJoin),
            "Join.isAppJoin(sqlJoin) 应返回 false");

        assertContract(subContractId, subContractName,
            !Join.isAppJoin(null),
            "Join.isAppJoin(null) 应返回 false");

        assertContract(subContractId, subContractName,
            !Join.isSQLJoin(appJoin),
            "Join.isSQLJoin(appJoin) 应返回 false");

        assertContract(subContractId, subContractName,
            Join.isSQLJoin(sqlJoin),
            "Join.isSQLJoin(sqlJoin) 应返回 true");

        assertContract(subContractId, subContractName,
            !Join.isSQLJoin(null),
            "Join.isSQLJoin(null) 应返回 false");
    }
}
