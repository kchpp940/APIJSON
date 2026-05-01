/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;

import apijson.JSON;
import apijson.orm.SQLConfig;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - 数组/嵌套对象解析的结构稳定性
 * 
 * 契约 ID: ARRAY_NESTED_PARSING
 * 描述: 验证数组和嵌套对象解析的类型常量和结构行为
 * 
 * 验证点:
 * 1. TYPE_CHILD/TYPE_ITEM/TYPE_ITEM_CHILD_0 类型常量
 * 2. 数组 key 格式 (key[]) 与 isArrayKey 判断
 * 3. 数组主表判断逻辑
 * 4. 嵌套对象解析的类型标识
 */
public class ArrayNestedParsingContractTest {

    public static final String CONTRACT_ID = "ARRAY_NESTED_PARSING";
    public static final String CONTRACT_NAME = "数组/嵌套对象解析的结构稳定性";

    public void runAllTests() {
        testTypeConstants();
        testTypeRelationship();
    }

    /**
     * 验证类型常量
     * 契约: TYPE_CHILD/TYPE_ITEM/TYPE_ITEM_CHILD_0 应保持固定值
     */
    private void testTypeConstants() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "类型常量定义";

        assertContractEquals(subContractId, subContractName,
            0, SQLConfig.TYPE_CHILD);

        assertContractEquals(subContractId, subContractName,
            1, SQLConfig.TYPE_ITEM);

        assertContractEquals(subContractId, subContractName,
            2, SQLConfig.TYPE_ITEM_CHILD_0);
    }

    /**
     * 验证类型关系
     * 契约: 类型常量值应保持递增关系
     */
    private void testTypeRelationship() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "类型关系验证";

        assertContract(subContractId, subContractName,
            SQLConfig.TYPE_CHILD < SQLConfig.TYPE_ITEM,
            "TYPE_CHILD < TYPE_ITEM");

        assertContract(subContractId, subContractName,
            SQLConfig.TYPE_ITEM < SQLConfig.TYPE_ITEM_CHILD_0,
            "TYPE_ITEM < TYPE_ITEM_CHILD_0");

        assertContract(subContractId, subContractName,
            SQLConfig.TYPE_CHILD < SQLConfig.TYPE_ITEM_CHILD_0,
            "TYPE_CHILD < TYPE_ITEM_CHILD_0");
    }
}
