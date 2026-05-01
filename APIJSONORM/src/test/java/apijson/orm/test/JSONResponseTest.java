/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.JSONResponse;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JSONResponseTest {

    @Test
    public void testIsSuccess_Code() {
        assertTrue(JSONResponse.isSuccess(JSONResponse.CODE_SUCCESS));
        
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_ILLEGAL_ACCESS));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_SERVER_ERROR));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_NOT_FOUND));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_ILLEGAL_ARGUMENT));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_NOT_LOGGED_IN));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_TIME_OUT));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_CONFLICT));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_CONDITION_ERROR));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_UNSUPPORTED_TYPE));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_OUT_OF_RANGE));
        assertFalse(JSONResponse.isSuccess(JSONResponse.CODE_NULL_POINTER));
    }

    @Test
    public void testStatusCodeConstants() {
        assertEquals(200, JSONResponse.CODE_SUCCESS);
        assertEquals(400, JSONResponse.CODE_UNSUPPORTED_ENCODING);
        assertEquals(401, JSONResponse.CODE_ILLEGAL_ACCESS);
        assertEquals(403, JSONResponse.CODE_UNSUPPORTED_OPERATION);
        assertEquals(404, JSONResponse.CODE_NOT_FOUND);
        assertEquals(406, JSONResponse.CODE_ILLEGAL_ARGUMENT);
        assertEquals(407, JSONResponse.CODE_NOT_LOGGED_IN);
        assertEquals(408, JSONResponse.CODE_TIME_OUT);
        assertEquals(409, JSONResponse.CODE_CONFLICT);
        assertEquals(412, JSONResponse.CODE_CONDITION_ERROR);
        assertEquals(415, JSONResponse.CODE_UNSUPPORTED_TYPE);
        assertEquals(416, JSONResponse.CODE_OUT_OF_RANGE);
        assertEquals(417, JSONResponse.CODE_NULL_POINTER);
        assertEquals(500, JSONResponse.CODE_SERVER_ERROR);
    }

    @Test
    public void testResponseFieldKeys() {
        assertEquals("ok", JSONResponse.KEY_OK);
        assertEquals("code", JSONResponse.KEY_CODE);
        assertEquals("msg", JSONResponse.KEY_MSG);
        assertEquals("count", JSONResponse.KEY_COUNT);
        assertEquals("total", JSONResponse.KEY_TOTAL);
        assertEquals("info", JSONResponse.KEY_INFO);
        assertEquals("first", JSONResponse.KEY_FIRST);
        assertEquals("last", JSONResponse.KEY_LAST);
        assertEquals("max", JSONResponse.KEY_MAX);
        assertEquals("more", JSONResponse.KEY_MORE);
    }

    @Test
    public void testMessageConstants() {
        assertEquals("success", JSONResponse.MSG_SUCCEED);
        assertEquals("Internal Server Error!", JSONResponse.MSG_SERVER_ERROR);
    }

    @Test
    public void testGetCode_FromMap() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_SUCCESS);
        assertEquals(JSONResponse.CODE_SUCCESS, JSONResponse.getCode(response));

        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_NOT_FOUND);
        assertEquals(JSONResponse.CODE_NOT_FOUND, JSONResponse.getCode(response));

        assertEquals(0, JSONResponse.getCode(null));

        response = new HashMap<>();
        assertEquals(0, JSONResponse.getCode(response));
    }

    @Test
    public void testGetMsg_FromMap() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_MSG, JSONResponse.MSG_SUCCEED);
        assertEquals(JSONResponse.MSG_SUCCEED, JSONResponse.getMsg(response));

        response.put(JSONResponse.KEY_MSG, JSONResponse.MSG_SERVER_ERROR);
        assertEquals(JSONResponse.MSG_SERVER_ERROR, JSONResponse.getMsg(response));

        assertNull(JSONResponse.getMsg(null));

        response = new HashMap<>();
        assertNull(JSONResponse.getMsg(response));
    }

    @Test
    public void testIsSuccess_FromMap() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_SUCCESS);
        assertTrue(JSONResponse.isSuccess(response));

        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_NOT_FOUND);
        assertFalse(JSONResponse.isSuccess(response));

        assertFalse(JSONResponse.isSuccess((Map<String, Object>) null));

        response = new HashMap<>();
        assertFalse(JSONResponse.isSuccess(response));
    }

    @Test
    public void testIsExist_Count() {
        assertTrue(JSONResponse.isExist(1));
        assertTrue(JSONResponse.isExist(10));
        assertTrue(JSONResponse.isExist(Integer.MAX_VALUE));

        assertFalse(JSONResponse.isExist(0));
        assertFalse(JSONResponse.isExist(-1));
        assertFalse(JSONResponse.isExist(Integer.MIN_VALUE));
    }

    @Test
    public void testGetTableName() {
        assertEquals("User", JSONResponse.getTableName("User"));
        assertEquals("User", JSONResponse.getTableName("User:owner"));
        assertEquals("Moment", JSONResponse.getTableName("Moment:moment"));
        assertEquals("Comment", JSONResponse.getTableName("Comment:comment"));
        assertEquals("a", JSONResponse.getTableName("a:b:c"));
        
        assertNull(JSONResponse.getTableName(null));
    }

    @Test
    public void testFormatColon() {
        assertEquals("alias", JSONResponse.formatColon("key:alias"));
        assertEquals("User", JSONResponse.formatColon("User"));
        assertEquals("owner", JSONResponse.formatColon(":owner"));
        assertEquals("", JSONResponse.formatColon("key:"));
        assertEquals("b:c", JSONResponse.formatColon("a:b:c"));
    }

    @Test
    public void testFormatAt() {
        assertEquals("column", JSONResponse.formatAt("@column"));
        assertEquals("column", JSONResponse.formatAt("column"));
        assertEquals("test", JSONResponse.formatAt("@test"));
        assertEquals("@test", JSONResponse.formatAt("@@test"));
    }

    @Test
    public void testFormatObjectKey() {
        assertEquals("owner", JSONResponse.formatObjectKey("User:owner"));
        assertEquals("user", JSONResponse.formatObjectKey("User"));
        assertEquals("owner", JSONResponse.formatObjectKey(":owner"));
    }

    @Test
    public void testFormatArrayKey() {
        assertEquals("ownerList", JSONResponse.formatArrayKey("User:owner[]"));
        assertEquals("userList", JSONResponse.formatArrayKey("User[]"));
        assertEquals("list", JSONResponse.formatArrayKey("[]"));
    }

    @Test
    public void testFormatHyphen() {
        assertEquals("aBCdEfg", JSONResponse.formatHyphen("A-b-cd-Efg"));
        assertEquals("aBC", JSONResponse.formatHyphen("A-B-C"));
        assertEquals("abcdefg", JSONResponse.formatHyphen("A-b-cd-Efg", false));
    }

    @Test
    public void testFormatUnderline() {
        assertEquals("aBCdEfg", JSONResponse.formatUnderline("A_b_cd_Efg"));
        assertEquals("aBC", JSONResponse.formatUnderline("A_B_C"));
        assertEquals("abcdefg", JSONResponse.formatUnderline("A_b_cd_Efg", false));
    }

    @Test
    public void testFormatDollar() {
        assertEquals("a$b$cd$efg", JSONResponse.formatDollar("A$b$cd$Efg"));
        assertEquals("a$b$c", JSONResponse.formatDollar("A$B$C"));
        assertEquals("a$b$cd$efg", JSONResponse.formatDollar("A$b$cd$Efg", false));
    }

    @Test
    public void testFormatDivider() {
        assertEquals("abcdefg", JSONResponse.formatDivider("A/b/cd/Efg", false));
        assertEquals("ABCdEfg", JSONResponse.formatDivider("A/b/cd/Efg", true));
    }
}
