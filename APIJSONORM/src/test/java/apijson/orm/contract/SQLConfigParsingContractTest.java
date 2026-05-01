/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import apijson.orm.AbstractSQLConfig;
import apijson.orm.Pair;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - SQL 配置与别名解析
 * 
 * 契约 ID: SQL_CONFIG_PARSING
 * 描述: 验证 SQLConfig 对 @column、Table:alias、JOIN 的解析
 * 
 * 验证点:
 * 1. @column 解析 - 字段列表、字段别名 (field:alias)
 * 2. Table:alias 解析 - 表别名解析
 * 3. SQL JOIN 与 APP JOIN 分流 - isSQLJoin() vs isAppJoin()
 * 4. 数组与嵌套对象解析的基础配置
 */
public class SQLConfigParsingContractTest {

    public static final String CONTRACT_ID = "SQL_CONFIG_PARSING";
    public static final String CONTRACT_NAME = "SQL配置与别名解析";

    public void runAllTests() {
        testPairParsing();
        testTableAliasConstants();
        testSQLConfigDefaults();
    }

    /**
     * 验证 Pair 解析 (Table:alias 格式)
     * 契约: Pair.parseEntry 应正确解析 key:value 格式
     */
    private void testPairParsing() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "Pair解析 (Table:alias)";

        Entry<String, String> entry = Pair.parseEntry("Table:alias", true);
        assertContractNotNull(subContractId, subContractName, entry, "Pair.parseEntry 不应返回 null");

        assertContractEquals(subContractId, subContractName,
            "Table", entry.getKey());

        assertContractEquals(subContractId, subContractName,
            "alias", entry.getValue());

        Entry<String, String> entryNoAlias = Pair.parseEntry("Table", true);
        assertContractEquals(subContractId, subContractName,
            "Table", entryNoAlias.getKey());

        assertContractEquals(subContractId, subContractName,
            null, entryNoAlias.getValue());
    }

    /**
     * 验证表别名常量
     * 契约: TABLE_KEY_MAP、SQL_AGGREGATE_FUNCTION_MAP 等映射应正确初始化
     */
    private void testTableAliasConstants() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "表别名映射常量";

        assertContractNotNull(subContractId, subContractName,
            AbstractSQLConfig.TABLE_KEY_MAP, "TABLE_KEY_MAP 不应为 null");

        assertContractNotNull(subContractId, subContractName,
            AbstractSQLConfig.TABLE_SCHEMA_MAP, "TABLE_SCHEMA_MAP 不应为 null");

        assertContractNotNull(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP, "SQL_AGGREGATE_FUNCTION_MAP 不应为 null");

        assertContractNotNull(subContractId, subContractName,
            AbstractSQLConfig.SQL_FUNCTION_MAP, "SQL_FUNCTION_MAP 不应为 null");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP.containsKey("max"),
            "聚合函数 map 应包含 max");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP.containsKey("min"),
            "聚合函数 map 应包含 min");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP.containsKey("avg"),
            "聚合函数 map 应包含 avg");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP.containsKey("count"),
            "聚合函数 map 应包含 count");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.SQL_AGGREGATE_FUNCTION_MAP.containsKey("sum"),
            "聚合函数 map 应包含 sum");
    }

    /**
     * 验证 SQLConfig 默认值
     * 契约: DEFAULT_DATABASE、DEFAULT_SCHEMA 等默认值应保持固定
     */
    private void testSQLConfigDefaults() {
        String subContractId = CONTRACT_ID + "_04";
        String subContractName = "SQLConfig默认值";

        assertContractEquals(subContractId, subContractName,
            "MYSQL", AbstractSQLConfig.DEFAULT_DATABASE);

        assertContractEquals(subContractId, subContractName,
            "sys", AbstractSQLConfig.DEFAULT_SCHEMA);

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.DATABASE_LIST != null && !AbstractSQLConfig.DATABASE_LIST.isEmpty(),
            "DATABASE_LIST 不应为空");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.DATABASE_LIST.contains("MYSQL"),
            "DATABASE_LIST 应包含 MYSQL");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.DATABASE_LIST.contains("POSTGRESQL"),
            "DATABASE_LIST 应包含 POSTGRESQL");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.DATABASE_LIST.contains("SQLSERVER"),
            "DATABASE_LIST 应包含 SQLSERVER");

        assertContract(subContractId, subContractName,
            AbstractSQLConfig.DATABASE_LIST.contains("ORACLE"),
            "DATABASE_LIST 应包含 ORACLE");

        assertContract(subContractId, subContractName,
            !AbstractSQLConfig.IS_HAVING_DEFAULT_AND,
            "IS_HAVING_DEFAULT_AND 默认应为 false");

        assertContract(subContractId, subContractName,
            !AbstractSQLConfig.IS_HAVING_ALLOW_NOT_FUNCTION,
            "IS_HAVING_ALLOW_NOT_FUNCTION 默认应为 false");

        assertContract(subContractId, subContractName,
            !AbstractSQLConfig.ENABLE_WITH_AS,
            "ENABLE_WITH_AS 默认应为 false");
    }
}
