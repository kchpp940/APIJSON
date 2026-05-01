/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import apijson.JSON;
import apijson.JSONResponse;
import apijson.orm.AbstractParser;
import apijson.orm.AbstractSQLConfig;
import apijson.orm.Join;
import apijson.orm.Pair;
import apijson.orm.SQLConfig;

import static apijson.orm.contract.ContractViolationException.*;

/**
 * 核心链路契约测试 - 响应结构
 * 
 * 契约 ID: RESPONSE_STRUCTURE
 * 描述: 验证 JSONResponse 的 code/msg/count 结构
 * 
 * 验证点:
 * 1. CODE_SUCCESS = 200, MSG_SUCCEED = "success"
 * 2. 错误码常量 (400, 401, 403, 404, 500 等)
 * 3. KEY_OK, KEY_CODE, KEY_MSG, KEY_COUNT 等常量
 * 4. isSuccess() 方法的判断逻辑
 * 5. formatObjectKey, formatArrayKey, formatColon 等别名解析
 */
public class ResponseStructureContractTest {

    public static final String CONTRACT_ID = "RESPONSE_STRUCTURE";
    public static final String CONTRACT_NAME = "响应 code/msg/count 结构";

    public void runAllTests() {
        testResponseCodeConstants();
        testResponseKeyConstants();
        testIsSuccessLogic();
        testAliasFormatting();
    }

    /**
     * 验证响应码常量
     * 契约: 响应码常量值应保持固定
     */
    private void testResponseCodeConstants() {
        String subContractId = CONTRACT_ID + "_01";
        String subContractName = "响应码常量";

        assertContractEquals(subContractId, subContractName,
            200, JSONResponse.CODE_SUCCESS);

        assertContractEquals(subContractId, subContractName,
            "success", JSONResponse.MSG_SUCCEED);

        assertContractEquals(subContractId, subContractName,
            500, JSONResponse.CODE_SERVER_ERROR);

        assertContractEquals(subContractId, subContractName,
            "Internal Server Error!", JSONResponse.MSG_SERVER_ERROR);

        assertContractEquals(subContractId, subContractName,
            400, JSONResponse.CODE_UNSUPPORTED_ENCODING);

        assertContractEquals(subContractId, subContractName,
            401, JSONResponse.CODE_ILLEGAL_ACCESS);

        assertContractEquals(subContractId, subContractName,
            403, JSONResponse.CODE_UNSUPPORTED_OPERATION);

        assertContractEquals(subContractId, subContractName,
            404, JSONResponse.CODE_NOT_FOUND);

        assertContractEquals(subContractId, subContractName,
            406, JSONResponse.CODE_ILLEGAL_ARGUMENT);

        assertContractEquals(subContractId, subContractName,
            407, JSONResponse.CODE_NOT_LOGGED_IN);

        assertContractEquals(subContractId, subContractName,
            408, JSONResponse.CODE_TIME_OUT);

        assertContractEquals(subContractId, subContractName,
            409, JSONResponse.CODE_CONFLICT);

        assertContractEquals(subContractId, subContractName,
            412, JSONResponse.CODE_CONDITION_ERROR);

        assertContractEquals(subContractId, subContractName,
            415, JSONResponse.CODE_UNSUPPORTED_TYPE);

        assertContractEquals(subContractId, subContractName,
            416, JSONResponse.CODE_OUT_OF_RANGE);

        assertContractEquals(subContractId, subContractName,
            417, JSONResponse.CODE_NULL_POINTER);
    }

    /**
     * 验证响应键常量
     * 契约: 响应键常量值应保持固定
     */
    private void testResponseKeyConstants() {
        String subContractId = CONTRACT_ID + "_02";
        String subContractName = "响应键常量";

        assertContractEquals(subContractId, subContractName,
            "ok", JSONResponse.KEY_OK);

        assertContractEquals(subContractId, subContractName,
            "code", JSONResponse.KEY_CODE);

        assertContractEquals(subContractId, subContractName,
            "msg", JSONResponse.KEY_MSG);

        assertContractEquals(subContractId, subContractName,
            "count", JSONResponse.KEY_COUNT);

        assertContractEquals(subContractId, subContractName,
            "total", JSONResponse.KEY_TOTAL);

        assertContractEquals(subContractId, subContractName,
            "info", JSONResponse.KEY_INFO);

        assertContractEquals(subContractId, subContractName,
            "first", JSONResponse.KEY_FIRST);

        assertContractEquals(subContractId, subContractName,
            "last", JSONResponse.KEY_LAST);

        assertContractEquals(subContractId, subContractName,
            "max", JSONResponse.KEY_MAX);

        assertContractEquals(subContractId, subContractName,
            "more", JSONResponse.KEY_MORE);
    }

    /**
     * 验证 isSuccess 逻辑
     * 契约: isSuccess() 只在 code == 200 时返回 true
     */
    private void testIsSuccessLogic() {
        String subContractId = CONTRACT_ID + "_03";
        String subContractName = "isSuccess 逻辑";

        assertContract(subContractId, subContractName,
            JSONResponse.isSuccess(200),
            "code=200 应返回 success=true");

        assertContract(subContractId, subContractName,
            !JSONResponse.isSuccess(400),
            "code=400 应返回 success=false");

        assertContract(subContractId, subContractName,
            !JSONResponse.isSuccess(401),
            "code=401 应返回 success=false");

        assertContract(subContractId, subContractName,
            !JSONResponse.isSuccess(500),
            "code=500 应返回 success=false");

        assertContract(subContractId, subContractName,
            !JSONResponse.isSuccess(0),
            "code=0 应返回 success=false");
    }

    /**
     * 验证别名格式化
     * 契约: formatColon, formatObjectKey, formatArrayKey 应正确解析别名
     */
    private void testAliasFormatting() {
        String subContractId = CONTRACT_ID + "_04";
        String subContractName = "别名格式化";

        assertContractEquals(subContractId, subContractName,
            "alias", JSONResponse.formatColon("Table:alias"));

        assertContractEquals(subContractId, subContractName,
            "Table", JSONResponse.formatColon("Table"));

        assertContractEquals(subContractId, subContractName,
            "alias", JSONResponse.formatObjectKey("Table:alias"));

        assertContractEquals(subContractId, subContractName,
            "table", JSONResponse.formatObjectKey("Table"));

        assertContractEquals(subContractId, subContractName,
            "table", JSONResponse.formatObjectKey("table"));

        assertContractEquals(subContractId, subContractName,
            "aliasList", JSONResponse.formatArrayKey("Table:alias[]"));

        assertContractEquals(subContractId, subContractName,
            "tableList", JSONResponse.formatArrayKey("Table[]"));

        assertContractEquals(subContractId, subContractName,
            "tableList", JSONResponse.formatArrayKey("table[]"));
    }
}
