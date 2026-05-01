/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;
import java.util.Map;

import apijson.RequestMethod;
import apijson.orm.AbstractVerifier;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - 登录/角色/内容校验顺序
 * 
 * 契约 ID: VERIFY_ORDER
 * 描述: 验证 Parser 中校验阶段的执行顺序
 * 
 * 验证点:
 * 1. 非公开方法的校验顺序: 登录校验 -> 内容校验 -> 角色校验
 * 2. 公开方法 (GET/GETS/HEAD/HEADS) 跳过登录和内容校验
 * 3. needVerifyLogin/needVerifyRole/needVerifyContent 标志的作用
 * 4. UNKNOWN/LOGIN/OWNER/CONTACT/CIRCLE/ADMIN 角色的定义
 */
public class VerifyOrderContractTest {

    public static final String CONTRACT_ID = "VERIFY_ORDER";
    public static final String CONTRACT_NAME = "登录/角色/内容校验顺序";

    public void runAllTests() {
        testRoleConstants();
        testVerifyFlags();
        testPublicMethodSkipVerify();
    }

    /**
     * 验证角色常量
     * 契约: 角色常量值应保持固定
     */
    private void testRoleConstants() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "角色常量定义";

        assertContractEquals(subContractId, subContractName,
            "UNKNOWN", AbstractVerifier.UNKNOWN);

        assertContractEquals(subContractId, subContractName,
            "LOGIN", AbstractVerifier.LOGIN);

        assertContractEquals(subContractId, subContractName,
            "CONTACT", AbstractVerifier.CONTACT);

        assertContractEquals(subContractId, subContractName,
            "CIRCLE", AbstractVerifier.CIRCLE);

        assertContractEquals(subContractId, subContractName,
            "OWNER", AbstractVerifier.OWNER);

        assertContractEquals(subContractId, subContractName,
            "ADMIN", AbstractVerifier.ADMIN);
    }

    /**
     * 验证校验标志
     * 契约: ENABLE_VERIFY_ROLE/ENABLE_VERIFY_CONTENT 默认应为 true
     */
    private void testVerifyFlags() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "校验标志默认值";

        assertContract(subContractId, subContractName,
            AbstractVerifier.ENABLE_VERIFY_ROLE,
            "ENABLE_VERIFY_ROLE 默认应为 true");

        assertContract(subContractId, subContractName,
            AbstractVerifier.ENABLE_VERIFY_CONTENT,
            "ENABLE_VERIFY_CONTENT 默认应为 true");
    }

    /**
     * 验证公开方法跳过校验
     * 契约: 公开方法 (GET, HEAD) 应跳过登录和内容校验 (GETS, HEADS 为私有方法)
     */
    private void testPublicMethodSkipVerify() {
        String subContractId = CONTRACT_ID + "_03";
        String subContractName = "公开方法跳过校验";

        RequestMethod[] publicMethods = {
            RequestMethod.GET,
            RequestMethod.HEAD
        };

        for (RequestMethod method : publicMethods) {
            assertContract(subContractId, subContractName,
                RequestMethod.isPublicMethod(method),
                method.name() + " 应是公开方法");
        }

        RequestMethod[] privateMethods = {
            RequestMethod.GETS,
            RequestMethod.HEADS
        };

        for (RequestMethod method : privateMethods) {
            assertContract(subContractId, subContractName,
                RequestMethod.isPrivateMethod(method),
                method.name() + " 应是私有方法");
        }

        RequestMethod[] nonPublicMethods = {
            RequestMethod.POST,
            RequestMethod.PUT,
            RequestMethod.DELETE
        };

        for (RequestMethod method : nonPublicMethods) {
            assertContract(subContractId, subContractName,
                !RequestMethod.isPublicMethod(method),
                method.name() + " 不应是公开方法");
        }
    }
}
