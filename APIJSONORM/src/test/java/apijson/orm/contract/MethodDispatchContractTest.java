/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.Map;
import java.util.List;

import apijson.JSONResponse;
import apijson.RequestMethod;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - 请求方法分发
 * 
 * 契约 ID: METHOD_DISPATCH
 * 描述: 验证 Parser 对不同 RequestMethod 的分发行为
 * 
 * 验证点:
 * 1. GET/GETS/HEAD/HEADS 作为查询方法的行为一致性
 * 2. POST/PUT/DELETE 作为写方法的行为一致性
 * 3. 方法类型判断的正确性 (isQueryMethod, isGetMethod, isHeadMethod, isUpdateMethod)
 * 4. CRUD 方法的特殊处理
 */
public class MethodDispatchContractTest {

    public static final String CONTRACT_ID = "METHOD_DISPATCH";
    public static final String CONTRACT_NAME = "请求方法分发";

    public void runAllTests() {
        testQueryMethodClassification();
        testGetMethodClassification();
        testHeadMethodClassification();
        testUpdateMethodClassification();
        testPublicMethodClassification();
        testMethodDefaults();
    }

    /**
     * 验证查询方法分类
     * 契约: isQueryMethod 应正确识别 GET, GETS, HEAD, HEADS
     */
    private void testQueryMethodClassification() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "查询方法分类";

        assertContract(subContractId, subContractName,
            RequestMethod.isQueryMethod(RequestMethod.GET),
            "GET 应被识别为查询方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isQueryMethod(RequestMethod.GETS),
            "GETS 应被识别为查询方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isQueryMethod(RequestMethod.HEAD),
            "HEAD 应被识别为查询方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isQueryMethod(RequestMethod.HEADS),
            "HEADS 应被识别为查询方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isQueryMethod(RequestMethod.POST),
            "POST 不应被识别为查询方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isQueryMethod(RequestMethod.PUT),
            "PUT 不应被识别为查询方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isQueryMethod(RequestMethod.DELETE),
            "DELETE 不应被识别为查询方法");
    }

    /**
     * 验证 GET 方法分类
     * 契约: isGetMethod 应正确识别 GET, GETS
     */
    private void testGetMethodClassification() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "GET方法分类";

        assertContract(subContractId, subContractName,
            RequestMethod.isGetMethod(RequestMethod.GET, true),
            "GET 应被识别为GET方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isGetMethod(RequestMethod.GETS, true),
            "GETS 应被识别为GET方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isGetMethod(RequestMethod.HEAD, true),
            "HEAD 不应被识别为GET方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isGetMethod(RequestMethod.HEADS, true),
            "HEADS 不应被识别为GET方法");
    }

    /**
     * 验证 HEAD 方法分类
     * 契约: isHeadMethod 应正确识别 HEAD, HEADS
     */
    private void testHeadMethodClassification() {
        String subContractId = CONTRACT_ID + "_03";
        String subContractName = "HEAD方法分类";

        assertContract(subContractId, subContractName,
            RequestMethod.isHeadMethod(RequestMethod.HEAD, true),
            "HEAD 应被识别为HEAD方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isHeadMethod(RequestMethod.HEADS, true),
            "HEADS 应被识别为HEAD方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isHeadMethod(RequestMethod.GET, true),
            "GET 不应被识别为HEAD方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isHeadMethod(RequestMethod.GETS, true),
            "GETS 不应被识别为HEAD方法");
    }

    /**
     * 验证写方法分类
     * 契约: isUpdateMethod 应正确识别 POST, PUT, DELETE
     */
    private void testUpdateMethodClassification() {
        String subContractId = CONTRACT_ID + "_04";
        String subContractName = "写方法分类";

        assertContract(subContractId, subContractName,
            RequestMethod.isUpdateMethod(RequestMethod.POST),
            "POST 应被识别为写方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isUpdateMethod(RequestMethod.PUT),
            "PUT 应被识别为写方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isUpdateMethod(RequestMethod.DELETE),
            "DELETE 应被识别为写方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isUpdateMethod(RequestMethod.GET),
            "GET 不应被识别为写方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isUpdateMethod(RequestMethod.HEAD),
            "HEAD 不应被识别为写方法");
    }

    /**
     * 验证公开方法分类
     * 契约: isPublicMethod 应正确识别 GET, HEAD (GETS, HEADS 为私有方法)
     */
    private void testPublicMethodClassification() {
        String subContractId = CONTRACT_ID + "_05";
        String subContractName = "公开方法分类";

        assertContract(subContractId, subContractName,
            RequestMethod.isPublicMethod(RequestMethod.GET),
            "GET 应被识别为公开方法");

        assertContract(subContractId, subContractName,
            RequestMethod.isPublicMethod(RequestMethod.HEAD),
            "HEAD 应被识别为公开方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isPublicMethod(RequestMethod.GETS),
            "GETS 不应被识别为公开方法 (私有方法)");

        assertContract(subContractId, subContractName,
            !RequestMethod.isPublicMethod(RequestMethod.HEADS),
            "HEADS 不应被识别为公开方法 (私有方法)");

        assertContract(subContractId, subContractName,
            !RequestMethod.isPublicMethod(RequestMethod.POST),
            "POST 不应被识别为公开方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isPublicMethod(RequestMethod.PUT),
            "PUT 不应被识别为公开方法");

        assertContract(subContractId, subContractName,
            !RequestMethod.isPublicMethod(RequestMethod.DELETE),
            "DELETE 不应被识别为公开方法");
    }

    /**
     * 验证方法默认值
     * 契约: 默认方法应为 GET
     */
    private void testMethodDefaults() {
        String subContractId = CONTRACT_ID + "_06";
        String subContractName = "方法默认值";

        assertContract(subContractId, subContractName,
            RequestMethod.isGetMethod(null, true),
            "null 方法值应默认为 GET 类型");

        assertContract(subContractId, subContractName,
            RequestMethod.isPublicMethod(null),
            "null 方法值应默认为公开方法");

        assertContractEquals(subContractId, subContractName,
            "GET", RequestMethod.getName(null));
    }
}
