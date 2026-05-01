/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.JSONResponse;
import apijson.RequestMethod;
import apijson.orm.*;
import apijson.orm.test.fake.FakeSQLConfig;
import apijson.orm.test.fake.FakeSQLExecutor;
import apijson.orm.test.fake.FakeVerifier;
import apijson.orm.test.fake.FakeVisitor;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PermissionOrderTest {

    private FakeVerifier verifier;
    private FakeSQLExecutor sqlExecutor;
    private FakeSQLConfig sqlConfig;
    private FakeVisitor visitor;

    @Before
    public void setUp() {
        verifier = new FakeVerifier();
        sqlExecutor = new FakeSQLExecutor();
        sqlConfig = new FakeSQLConfig();
        visitor = new FakeVisitor();
        verifier.setVisitor(visitor);
    }

    @Test
    public void testVerifyLogin() throws Exception {
        verifier.clearCallHistory();
        verifier.setShouldFailLogin(false);
        
        verifier.verifyLogin();
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyLogin should be called", calls.contains("verifyLogin"));
    }

    @Test(expected = Exception.class)
    public void testVerifyLogin_Failure() throws Exception {
        verifier.setShouldFailLogin(true);
        verifier.verifyLogin();
    }

    @Test
    public void testVerifyRole() throws Exception {
        verifier.clearCallHistory();
        verifier.setShouldFailRole(false);
        
        sqlConfig.setMethod(RequestMethod.GET);
        sqlConfig.setTable("User");
        
        verifier.verifyRole(sqlConfig, "User", RequestMethod.GET, "OWNER");
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyRole should be called", calls.contains("verifyRole"));
    }

    @Test(expected = Exception.class)
    public void testVerifyRole_Failure() throws Exception {
        verifier.setShouldFailRole(true);
        sqlConfig.setMethod(RequestMethod.GET);
        sqlConfig.setTable("User");
        
        verifier.verifyRole(sqlConfig, "User", RequestMethod.GET, "OWNER");
    }

    @Test
    public void testVerifyRequest() throws Exception {
        verifier.clearCallHistory();
        verifier.setShouldFailContent(false);
        
        Map<String, Object> target = new HashMap<>();
        target.put("id", 82001L);
        target.put("name", "Test");
        
        Map<String, Object> request = new HashMap<>();
        request.put("User", target);
        
        Map<String, Object> result = verifier.verifyRequest(
            RequestMethod.GET, "User", target, request, 10,
            "MYSQL", "default", null, null, null
        );
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyRequest should be called", calls.contains("verifyRequest"));
        assertNotNull("result should not be null", result);
    }

    @Test(expected = Exception.class)
    public void testVerifyRequest_Failure() throws Exception {
        verifier.setShouldFailContent(true);
        
        Map<String, Object> target = new HashMap<>();
        target.put("id", 82001L);
        
        Map<String, Object> request = new HashMap<>();
        request.put("User", target);
        
        verifier.verifyRequest(
            RequestMethod.GET, "User", target, request, 10,
            "MYSQL", "default", null, null, null
        );
    }

    @Test
    public void testPermissionOrder_LoginFirst() throws Exception {
        verifier.clearCallHistory();
        
        verifier.verifyLogin();
        verifier.verifyRole(sqlConfig, "User", RequestMethod.GET, "OWNER");
        verifier.verifyRequest(RequestMethod.GET, "User", new HashMap<>(), new HashMap<>(), 10,
            "MYSQL", "default", null, null, null);
        
        List<String> calls = verifier.getCallHistory();
        
        int loginIndex = calls.indexOf("verifyLogin");
        int roleIndex = calls.indexOf("verifyRole");
        int contentIndex = calls.indexOf("verifyRequest");
        
        assertTrue("Login should be before role", loginIndex < roleIndex);
        assertTrue("Role should be before content", roleIndex < contentIndex);
    }

    @Test
    public void testVisitor() {
        assertEquals(Long.valueOf(82001L), visitor.getId());
        assertEquals("LOGIN", visitor.getRole());
        
        visitor.setId(12345L);
        visitor.setRole("OWNER");
        
        assertEquals(Long.valueOf(12345L), visitor.getId());
        assertEquals("OWNER", visitor.getRole());
    }

    @Test
    public void testVerifyAccess() throws Exception {
        verifier.clearCallHistory();
        sqlConfig.setMethod(RequestMethod.GET);
        sqlConfig.setTable("User");
        
        boolean result = verifier.verifyAccess(sqlConfig);
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyAccess should be called", calls.contains("verifyAccess"));
        assertTrue("Access should be granted", result);
    }

    @Test
    public void testVerifyAdmin() throws Exception {
        verifier.clearCallHistory();
        verifier.verifyAdmin();
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyAdmin should be called", calls.contains("verifyAdmin"));
    }

    @Test
    public void testVerifyRepeat() throws Exception {
        verifier.clearCallHistory();
        verifier.verifyRepeat("User", "phone", "13800138000");
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyRepeat should be called", calls.contains("verifyRepeat"));
    }

    @Test
    public void testVerifyRepeat_WithExceptId() throws Exception {
        verifier.clearCallHistory();
        verifier.verifyRepeat("User", "phone", "13800138000", 82002L);
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyRepeat(with exceptId) should be called", 
            calls.contains("verifyRepeat(with exceptId)"));
    }

    @Test
    public void testVerifyResponse() throws Exception {
        verifier.clearCallHistory();
        
        Map<String, Object> target = new HashMap<>();
        target.put("id", 82001L);
        
        Map<String, Object> response = new HashMap<>();
        response.put("ok", true);
        response.put("code", JSONResponse.CODE_SUCCESS);
        response.put("msg", JSONResponse.MSG_SUCCEED);
        response.put("count", 1);
        response.put("id", 82001L);
        
        Map<String, Object> result = verifier.verifyResponse(
            RequestMethod.GET, "User", target, response,
            "MYSQL", "test", null, null
        );
        
        List<String> calls = verifier.getCallHistory();
        assertTrue("verifyResponse should be called", calls.contains("verifyResponse"));
        assertNotNull("result should not be null", result);
    }

    @Test
    public void testGetVisitorIdKey() {
        String key = verifier.getVisitorIdKey(sqlConfig);
        assertEquals("userId", key);
    }

    @Test
    public void testPublicMethod_NoLoginRequired() {
        assertTrue(RequestMethod.isPublicMethod(RequestMethod.GET));
        assertTrue(RequestMethod.isPublicMethod(RequestMethod.HEAD));
        assertFalse(RequestMethod.isPublicMethod(RequestMethod.GETS));
        assertFalse(RequestMethod.isPublicMethod(RequestMethod.POST));
        assertFalse(RequestMethod.isPublicMethod(RequestMethod.PUT));
        assertFalse(RequestMethod.isPublicMethod(RequestMethod.DELETE));
        assertFalse(RequestMethod.isPublicMethod(RequestMethod.CRUD));
    }

    @Test
    public void testPrivateMethod_LoginRequired() {
        assertFalse(RequestMethod.isPrivateMethod(RequestMethod.GET));
        assertFalse(RequestMethod.isPrivateMethod(RequestMethod.HEAD));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.GETS));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.HEADS));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.POST));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.PUT));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.DELETE));
        assertTrue(RequestMethod.isPrivateMethod(RequestMethod.CRUD));
    }
}
