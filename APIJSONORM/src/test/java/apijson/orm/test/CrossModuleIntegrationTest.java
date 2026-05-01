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

import java.util.*;

import static org.junit.Assert.*;

public class CrossModuleIntegrationTest {

    private FakeSQLExecutor sqlExecutor;
    private FakeSQLConfig sqlConfig;
    private FakeVerifier verifier;
    private FakeVisitor visitor;

    @Before
    public void setUp() {
        sqlExecutor = new FakeSQLExecutor();
        sqlConfig = new FakeSQLConfig();
        verifier = new FakeVerifier();
        visitor = new FakeVisitor();
        verifier.setVisitor(visitor);
    }

    @Test
    public void testGETRequest_QueryMethod() throws Exception {
        sqlConfig.setMethod(RequestMethod.GET);
        sqlConfig.setTable("User");
        sqlConfig.setCount(10);
        sqlConfig.setPage(0);
        sqlConfig.putWhere("id", 82001L, true);

        assertTrue("GET should be query method", 
            RequestMethod.isQueryMethod(RequestMethod.GET));
        assertFalse("GET should not be update method", 
            RequestMethod.isUpdateMethod(RequestMethod.GET));

        Map<String, Object> result = sqlExecutor.execute(sqlConfig, false);
        
        assertNotNull("Result should not be null", result);
        assertTrue("ok should be true", (Boolean) result.get(JSONResponse.KEY_OK));
        assertEquals("code should be 200", 
            JSONResponse.CODE_SUCCESS, result.get(JSONResponse.KEY_CODE));
        assertEquals("msg should be success", 
            JSONResponse.MSG_SUCCEED, result.get(JSONResponse.KEY_MSG));
        
        List<SQLConfig<Long, Map<String, Object>, List<Object>>> executedConfigs = 
            sqlExecutor.getExecutedConfigs();
        assertEquals("Should have executed 1 config", 1, executedConfigs.size());
        assertEquals("Table should be User", "User", executedConfigs.get(0).getTable());
        assertEquals("Method should be GET", RequestMethod.GET, executedConfigs.get(0).getMethod());
    }

    @Test
    public void testGETSRequest_PrivateQueryMethod() throws Exception {
        sqlConfig.setMethod(RequestMethod.GETS);
        sqlConfig.setTable("User");

        assertTrue("GETS should be query method", 
            RequestMethod.isQueryMethod(RequestMethod.GETS));
        assertTrue("GETS should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.GETS));
        assertFalse("GETS should not be public method", 
            RequestMethod.isPublicMethod(RequestMethod.GETS));

        Map<String, Object> result = sqlExecutor.execute(sqlConfig, false);
        
        assertNotNull("Result should not be null", result);
        assertTrue("ok should be true", (Boolean) result.get(JSONResponse.KEY_OK));
        assertEquals("code should be 200", 
            JSONResponse.CODE_SUCCESS, result.get(JSONResponse.KEY_CODE));
    }

    @Test
    public void testPOSTRequest_UpdateMethod() throws Exception {
        sqlConfig.setMethod(RequestMethod.POST);
        sqlConfig.setTable("User");
        
        Map<String, Object> content = new HashMap<>();
        content.put("name", "NewUser");
        content.put("phone", "13800138000");
        sqlConfig.setContent(content);

        assertFalse("POST should not be query method", 
            RequestMethod.isQueryMethod(RequestMethod.POST));
        assertTrue("POST should be update method", 
            RequestMethod.isUpdateMethod(RequestMethod.POST));
        assertTrue("POST should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.POST));

        sqlExecutor.setUpdateCount(1);
        Map<String, Object> result = sqlExecutor.execute(sqlConfig, false);
        
        assertNotNull("Result should not be null", result);
        assertTrue("ok should be true", (Boolean) result.get(JSONResponse.KEY_OK));
        assertEquals("code should be 200", 
            JSONResponse.CODE_SUCCESS, result.get(JSONResponse.KEY_CODE));
        assertEquals("count should be 1", 1, result.get(JSONResponse.KEY_COUNT));
        assertEquals("name should be returned", "NewUser", result.get("name"));
    }

    @Test
    public void testPUTRequest_UpdateMethod() throws Exception {
        sqlConfig.setMethod(RequestMethod.PUT);
        sqlConfig.setTable("User");
        
        Map<String, Object> content = new HashMap<>();
        content.put("id", 82001L);
        content.put("name", "UpdatedUser");
        sqlConfig.setContent(content);

        assertFalse("PUT should not be query method", 
            RequestMethod.isQueryMethod(RequestMethod.PUT));
        assertTrue("PUT should be update method", 
            RequestMethod.isUpdateMethod(RequestMethod.PUT));

        sqlExecutor.setUpdateCount(1);
        Map<String, Object> result = sqlExecutor.execute(sqlConfig, false);
        
        assertNotNull("Result should not be null", result);
        assertTrue("ok should be true", (Boolean) result.get(JSONResponse.KEY_OK));
        assertEquals("code should be 200", 
            JSONResponse.CODE_SUCCESS, result.get(JSONResponse.KEY_CODE));
    }

    @Test
    public void testDELETERequest_UpdateMethod() throws Exception {
        sqlConfig.setMethod(RequestMethod.DELETE);
        sqlConfig.setTable("User");
        sqlConfig.putWhere("id", 82001L, true);

        assertFalse("DELETE should not be query method", 
            RequestMethod.isQueryMethod(RequestMethod.DELETE));
        assertTrue("DELETE should be update method", 
            RequestMethod.isUpdateMethod(RequestMethod.DELETE));

        sqlExecutor.setUpdateCount(1);
        Map<String, Object> result = sqlExecutor.execute(sqlConfig, false);
        
        assertNotNull("Result should not be null", result);
        assertTrue("ok should be true", (Boolean) result.get(JSONResponse.KEY_OK));
        assertEquals("code should be 200", 
            JSONResponse.CODE_SUCCESS, result.get(JSONResponse.KEY_CODE));
        assertEquals("count should be 1", 1, result.get(JSONResponse.KEY_COUNT));
    }

    @Test
    public void testQueryVsUpdateMethodClassification() {
        RequestMethod[] queryMethods = {
            RequestMethod.GET, RequestMethod.GETS,
            RequestMethod.HEAD, RequestMethod.HEADS
        };

        for (RequestMethod method : queryMethods) {
            assertTrue(method + " should be query method", 
                RequestMethod.isQueryMethod(method));
            assertFalse(method + " should not be update method", 
                RequestMethod.isUpdateMethod(method));
        }

        RequestMethod[] updateMethods = {
            RequestMethod.POST, RequestMethod.PUT, 
            RequestMethod.DELETE, RequestMethod.CRUD
        };

        for (RequestMethod method : updateMethods) {
            assertFalse(method + " should not be query method", 
                RequestMethod.isQueryMethod(method));
            assertTrue(method + " should be update method", 
                RequestMethod.isUpdateMethod(method));
        }
    }

    @Test
    public void testSQLConfig_Alias() {
        sqlConfig.setTable("User");
        sqlConfig.setAlias("owner");

        assertEquals("Table should be User", "User", sqlConfig.getTable());
        assertEquals("Alias should be owner", "owner", sqlConfig.getAlias());
        assertEquals("gainTableKey should be User:owner", "User:owner", sqlConfig.gainTableKey());
    }

    @Test
    public void testSQLConfig_ColumnList() {
        List<String> columns = Arrays.asList("id", "name", "phone:mobile");
        sqlConfig.setColumn(columns);

        assertEquals("Column list should have 3 items", 3, sqlConfig.getColumn().size());
        assertEquals("First column should be id", "id", sqlConfig.getColumn().get(0));
        assertEquals("Second column should be name", "name", sqlConfig.getColumn().get(1));
        assertEquals("Third column should be phone:mobile", "phone:mobile", sqlConfig.getColumn().get(2));
    }

    @Test
    public void testSQLConfig_WhereConditions() {
        sqlConfig.putWhere("id", 82001L, true);
        sqlConfig.putWhere("name", "TestUser", false);
        sqlConfig.putWhere("userId{}", Arrays.asList(82001L, 82002L), false);

        assertEquals("id should be in where", 82001L, sqlConfig.getWhere("id"));
        assertEquals("name should be in where", "TestUser", sqlConfig.getWhere("name"));
        assertNotNull("userId{} should be in where", sqlConfig.getWhere("userId{}"));
    }

    @Test
    public void testResponseStructure_Success() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_OK, true);
        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_SUCCESS);
        response.put(JSONResponse.KEY_MSG, JSONResponse.MSG_SUCCEED);
        response.put(JSONResponse.KEY_COUNT, 10);
        response.put(JSONResponse.KEY_TOTAL, 100);

        assertTrue("Response should be success", JSONResponse.isSuccess(response));
        assertEquals("Code should be 200", 
            JSONResponse.CODE_SUCCESS, JSONResponse.getCode(response));
        assertEquals("Msg should be success", 
            JSONResponse.MSG_SUCCEED, JSONResponse.getMsg(response));
    }

    @Test
    public void testResponseStructure_Error() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_OK, false);
        response.put(JSONResponse.KEY_CODE, JSONResponse.CODE_NOT_FOUND);
        response.put(JSONResponse.KEY_MSG, "Not Found");
        response.put(JSONResponse.KEY_COUNT, 0);

        assertFalse("Response should not be success", JSONResponse.isSuccess(response));
        assertEquals("Code should be 404", 
            JSONResponse.CODE_NOT_FOUND, JSONResponse.getCode(response));
    }

    @Test
    public void testResponseStructure_NullResponse() {
        assertFalse("Null response should not be success", 
            JSONResponse.isSuccess((Map<String, Object>) null));
        assertEquals("Null response code should be 0", 0, JSONResponse.getCode(null));
        assertNull("Null response msg should be null", JSONResponse.getMsg(null));
    }

    @Test
    public void testSQLExecutor_Cache() {
        String sql = "SELECT * FROM User";
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("id", 82001L);
        row.put("name", "Test");
        data.add(row);

        sqlExecutor.putCache(sql, data, sqlConfig);
        
        List<String> calls = sqlExecutor.getCallHistory();
        assertTrue("putCache should be called", calls.contains("putCache"));

        List<Map<String, Object>> cached = sqlExecutor.getCache(sql, sqlConfig);
        assertNotNull("Cache should not be null", cached);
        assertEquals("Cache should have 1 item", 1, cached.size());

        sqlExecutor.removeCache(sql, sqlConfig);
        cached = sqlExecutor.getCache(sql, sqlConfig);
        assertNull("Cache should be null after remove", cached);
    }

    @Test
    public void testSQLExecutor_MultipleExecutions() throws Exception {
        sqlExecutor.clearCallHistory();

        FakeSQLConfig config1 = new FakeSQLConfig();
        config1.setMethod(RequestMethod.GET);
        config1.setTable("User");
        sqlExecutor.execute(config1, false);

        FakeSQLConfig config2 = new FakeSQLConfig();
        config2.setMethod(RequestMethod.GET);
        config2.setTable("Moment");
        sqlExecutor.execute(config2, false);

        FakeSQLConfig config3 = new FakeSQLConfig();
        config3.setMethod(RequestMethod.POST);
        config3.setTable("Comment");
        sqlExecutor.setUpdateCount(1);
        sqlExecutor.execute(config3, false);

        List<SQLConfig<Long, Map<String, Object>, List<Object>>> executedConfigs = 
            sqlExecutor.getExecutedConfigs();
        assertEquals("Should have executed 3 configs", 3, executedConfigs.size());
        
        assertEquals("First table should be User", "User", executedConfigs.get(0).getTable());
        assertEquals("First method should be GET", RequestMethod.GET, executedConfigs.get(0).getMethod());
        
        assertEquals("Second table should be Moment", "Moment", executedConfigs.get(1).getTable());
        assertEquals("Second method should be GET", RequestMethod.GET, executedConfigs.get(1).getMethod());
        
        assertEquals("Third table should be Comment", "Comment", executedConfigs.get(2).getTable());
        assertEquals("Third method should be POST", RequestMethod.POST, executedConfigs.get(2).getMethod());
    }

    @Test
    public void testSQLExecutor_TransactionMethods() throws Exception {
        sqlExecutor.clearCallHistory();

        sqlExecutor.begin(1);
        sqlExecutor.commit();
        sqlExecutor.rollback();
        sqlExecutor.close();

        List<String> calls = sqlExecutor.getCallHistory();
        assertTrue("begin should be called", calls.contains("begin"));
        assertTrue("commit should be called", calls.contains("commit"));
        assertTrue("rollback should be called", calls.contains("rollback"));
        assertTrue("close should be called", calls.contains("close"));
    }

    @Test
    public void testCountAndTotal_QueryResponse() {
        Map<String, Object> response = new HashMap<>();
        response.put(JSONResponse.KEY_COUNT, 10);
        response.put(JSONResponse.KEY_TOTAL, 150);
        response.put(JSONResponse.KEY_FIRST, true);
        response.put(JSONResponse.KEY_LAST, false);
        response.put(JSONResponse.KEY_MORE, true);
        response.put(JSONResponse.KEY_MAX, 15);

        assertTrue("Should exist (count > 0)", JSONResponse.isExist(10));
        assertFalse("Should not exist (count = 0)", JSONResponse.isExist(0));
    }
}
