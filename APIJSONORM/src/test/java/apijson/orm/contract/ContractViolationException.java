/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;

/**
 * Contract Verification Exception - 契约验证异常
 * 当核心链路契约被破坏时抛出，包含明确的契约标识信息
 */
public class ContractViolationException extends RuntimeException {

    private final String contractId;
    private final String contractName;
    private final String expected;
    private final String actual;

    public ContractViolationException(String contractId, String contractName, String expected, String actual) {
        super(buildMessage(contractId, contractName, expected, actual));
        this.contractId = contractId;
        this.contractName = contractName;
        this.expected = expected;
        this.actual = actual;
    }

    public ContractViolationException(String contractId, String contractName, String message) {
        super(buildMessage(contractId, contractName, message));
        this.contractId = contractId;
        this.contractName = contractName;
        this.expected = null;
        this.actual = null;
    }

    private static String buildMessage(String contractId, String contractName, String expected, String actual) {
        return String.format(
            "[契约冲突] ID: %s, 名称: %s%n  期望: %s%n  实际: %s",
            contractId, contractName, expected, actual
        );
    }

    private static String buildMessage(String contractId, String contractName, String message) {
        return String.format(
            "[契约冲突] ID: %s, 名称: %s%n  描述: %s",
            contractId, contractName, message
        );
    }

    public String getContractId() {
        return contractId;
    }

    public String getContractName() {
        return contractName;
    }

    public String getExpected() {
        return expected;
    }

    public String getActual() {
        return actual;
    }

    public static void assertContract(String contractId, String contractName, boolean condition, String message) {
        if (!condition) {
            throw new ContractViolationException(contractId, contractName, message);
        }
    }

    public static void assertContractEquals(String contractId, String contractName, Object expected, Object actual) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected == null || !expected.equals(actual)) {
            throw new ContractViolationException(
                contractId, contractName,
                String.valueOf(expected), String.valueOf(actual)
            );
        }
    }

    public static void assertContractNotNull(String contractId, String contractName, Object actual, String message) {
        if (actual == null) {
            throw new ContractViolationException(contractId, contractName, "非null", "null - " + message);
        }
    }

    public static void assertContractInstanceOf(String contractId, String contractName, Object actual, Class<?> expectedType) {
        if (actual == null || !expectedType.isInstance(actual)) {
            throw new ContractViolationException(
                contractId, contractName,
                expectedType.getName(),
                actual == null ? "null" : actual.getClass().getName()
            );
        }
    }

    public static void assertContractContains(String contractId, String contractName, String container, String substring) {
        if (container == null || !container.contains(substring)) {
            throw new ContractViolationException(
                contractId, contractName,
                "包含子串: " + substring,
                container == null ? "null" : container
            );
        }
    }

    public static void assertContractListSize(String contractId, String contractName, List<?> list, int expectedSize) {
        if (list == null || list.size() != expectedSize) {
            throw new ContractViolationException(
                contractId, contractName,
                "List size: " + expectedSize,
                list == null ? "null" : "List size: " + list.size()
            );
        }
    }

    public static void assertContractMapContainsKey(String contractId, String contractName, Map<?, ?> map, Object key) {
        if (map == null || !map.containsKey(key)) {
            throw new ContractViolationException(
                contractId, contractName,
                "Map 包含键: " + key,
                map == null ? "null" : "Map keys: " + map.keySet()
            );
        }
    }
}
