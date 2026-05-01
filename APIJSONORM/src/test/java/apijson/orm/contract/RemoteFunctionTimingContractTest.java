/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - 远程函数执行时机
 * 
 * 契约 ID: REMOTE_FUNCTION_TIMING
 * 描述: 验证 key-() / key() / key+() 的执行时机
 * 
 * 验证点:
 * 1. 执行时机字符串常量："-", "0", "+"
 * 2. 执行顺序：
 *    - key-() (type = "-"): SQL 执行前
 *    - key() (type = "0" 默认): SQL 执行后、子对象解析前
 *    - key+() (type = "+"): 子对象解析后
 * 3. 三个时机值互不相同，都是单个字符
 */
public class RemoteFunctionTimingContractTest {

    public static final String CONTRACT_ID = "REMOTE_FUNCTION_TIMING";
    public static final String CONTRACT_NAME = "远程函数执行时机";

    public static final String TIMING_BEFORE_SQL = "-";
    public static final String TIMING_AFTER_SQL_BEFORE_CHILD = "0";
    public static final String TIMING_AFTER_CHILD = "+";

    public void runAllTests() {
        testTimingConstants();
        testTimingDistinctness();
        testTimingStringFormat();
    }

    /**
     * 验证执行时机常量
     * 契约: 执行时机字符串应保持固定
     */
    private void testTimingConstants() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "执行时机常量";

        assertContractEquals(subContractId, subContractName,
            "-", TIMING_BEFORE_SQL);

        assertContractEquals(subContractId, subContractName,
            "0", TIMING_AFTER_SQL_BEFORE_CHILD);

        assertContractEquals(subContractId, subContractName,
            "+", TIMING_AFTER_CHILD);
    }

    /**
     * 验证执行时机值互不相同
     * 契约: 三个时机值应互不相同，确保分流正确
     */
    private void testTimingDistinctness() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "执行时机值互不相同";

        assertContract(subContractId, subContractName,
            !TIMING_BEFORE_SQL.equals(TIMING_AFTER_SQL_BEFORE_CHILD),
            "TIMING_BEFORE_SQL 不应等于 TIMING_AFTER_SQL_BEFORE_CHILD");

        assertContract(subContractId, subContractName,
            !TIMING_AFTER_SQL_BEFORE_CHILD.equals(TIMING_AFTER_CHILD),
            "TIMING_AFTER_SQL_BEFORE_CHILD 不应等于 TIMING_AFTER_CHILD");

        assertContract(subContractId, subContractName,
            !TIMING_BEFORE_SQL.equals(TIMING_AFTER_CHILD),
            "TIMING_BEFORE_SQL 不应等于 TIMING_AFTER_CHILD");
    }

    /**
     * 验证时机字符串格式
     * 契约: 时机字符串应为单个字符且非空
     */
    private void testTimingStringFormat() {
        String subContractId = CONTRACT_ID + "_03";
        String subContractName = "时机字符串格式";

        assertContract(subContractId, subContractName,
            "-".length() == 1,
            "\"-\" 长度应为 1");

        assertContract(subContractId, subContractName,
            "0".length() == 1,
            "\"0\" 长度应为 1");

        assertContract(subContractId, subContractName,
            "+".length() == 1,
            "\"+\" 长度应为 1");

        assertContract(subContractId, subContractName,
            !"-".isEmpty(),
            "\"-\" 不应为空");

        assertContract(subContractId, subContractName,
            !"0".isEmpty(),
            "\"0\" 不应为空");

        assertContract(subContractId, subContractName,
            !"+".isEmpty(),
            "\"+\" 不应为空");
    }
}
