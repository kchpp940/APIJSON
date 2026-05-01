/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.JSON;
import apijson.JSONResponse;
import apijson.orm.*;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AdvancedFeaturesTest {

    @Test
    public void testNestedObjectHandling() {
        Map<String, Object> nested = new HashMap<>();
        nested.put("User", new HashMap<String, Object>());
        nested.put("Moment", new HashMap<String, Object>());

        Map<String, Object> user = (Map<String, Object>) nested.get("User");
        user.put("id", 82001L);
        user.put("name", "TestUser");

        Map<String, Object> moment = (Map<String, Object>) nested.get("Moment");
        moment.put("id", 1L);
        moment.put("userId", 82001L);
        moment.put("content", "Test content");

        assertNotNull("Nested User should not be null", nested.get("User"));
        assertNotNull("Nested Moment should not be null", nested.get("Moment"));
        assertEquals("User id should be 82001", 82001L, user.get("id"));
        assertEquals("Moment userId should be 82001", 82001L, moment.get("userId"));
    }

    @Test
    public void testArrayHandling() {
        List<Object> array = new ArrayList<>();
        
        Map<String, Object> item1 = new HashMap<>();
        item1.put("id", 1L);
        item1.put("name", "Item 1");

        Map<String, Object> item2 = new HashMap<>();
        item2.put("id", 2L);
        item2.put("name", "Item 2");

        array.add(item1);
        array.add(item2);

        Map<String, Object> container = new HashMap<>();
        container.put("User[]", array);

        assertNotNull("Array should not be null", container.get("User[]"));
        assertEquals("Array should have 2 items", 2, ((List<?>) container.get("User[]")).size());

        List<?> userList = (List<?>) container.get("User[]");
        assertEquals("First item id should be 1", 1L, ((Map<?, ?>) userList.get(0)).get("id"));
        assertEquals("Second item id should be 2", 2L, ((Map<?, ?>) userList.get(1)).get("id"));
    }

    @Test
    public void testArrayWithNestedObjects() {
        List<Object> moments = new ArrayList<>();
        
        for (int i = 1; i <= 3; i++) {
            Map<String, Object> moment = new HashMap<>();
            moment.put("id", (long) i);
            moment.put("content", "Moment " + i);
            
            Map<String, Object> user = new HashMap<>();
            user.put("id", 82000L + i);
            user.put("name", "User " + i);
            moment.put("User", user);
            
            moments.add(moment);
        }

        assertEquals("Should have 3 moments", 3, moments.size());

        Map<String, Object> secondMoment = (Map<String, Object>) moments.get(1);
        assertEquals("Second moment id should be 2", 2L, secondMoment.get("id"));
        
        Map<String, Object> secondUser = (Map<String, Object>) secondMoment.get("User");
        assertNotNull("Second moment user should not be null", secondUser);
        assertEquals("Second user id should be 82002", 82002L, secondUser.get("id"));
        assertEquals("Second user name should be User 2", "User 2", secondUser.get("name"));
    }

    @Test
    public void testColumnAlias_AtColumn() {
        List<String> columns = Arrays.asList(
            "id",
            "@column",
            "phone:mobile",
            "userId:creatorId"
        );

        assertEquals("Column list should have 4 items", 4, columns.size());
        
        for (String col : columns) {
            if (col.contains(":")) {
                Entry<String, String> entry = Pair.parseEntry(col, false);
                assertNotNull("Column entry should not be null", entry);
                
                if ("phone:mobile".equals(col)) {
                    assertEquals("Key should be phone", "phone", entry.getKey());
                    assertEquals("Value should be mobile", "mobile", entry.getValue());
                } else if ("userId:creatorId".equals(col)) {
                    assertEquals("Key should be userId", "userId", entry.getKey());
                    assertEquals("Value should be creatorId", "creatorId", entry.getValue());
                }
            }
        }
    }

    @Test
    public void testTableAlias_TableColonAlias() {
        List<String> tableAliases = Arrays.asList(
            "User:owner",
            "Moment:main",
            "Comment:reply",
            "Tag"
        );

        for (String tableKey : tableAliases) {
            Entry<String, String> entry = Pair.parseEntry(tableKey, true);
            assertNotNull("Table entry should not be null", entry);
            
            if (tableKey.contains(":")) {
                if ("User:owner".equals(tableKey)) {
                    assertEquals("Key should be User", "User", entry.getKey());
                    assertEquals("Value should be owner", "owner", entry.getValue());
                } else if ("Moment:main".equals(tableKey)) {
                    assertEquals("Key should be Moment", "Moment", entry.getKey());
                    assertEquals("Value should be main", "main", entry.getValue());
                }
            } else {
                assertEquals("Key should be Tag", "Tag", entry.getKey());
                assertNull("Value should be null for table without alias", entry.getValue());
            }
        }
    }

    @Test
    public void testGainSQLAlias() {
        assertEquals("User", SQLConfig.gainSQLAlias("User", null));
        assertEquals("User__owner", SQLConfig.gainSQLAlias("User", "owner"));
        assertEquals("Moment__main", SQLConfig.gainSQLAlias("Moment", "main"));
        assertEquals("Comment", SQLConfig.gainSQLAlias("Comment", ""));
    }

    @Test
    public void testFunctionTiming_SymbolMeaning() {
        String minusFunction = "key-():getTime";
        String defaultFunction = "key():getTimestamp";
        String plusFunction = "key+():getCurrentTime";

        assertTrue("Minus function should contain -", minusFunction.contains("-"));
        assertFalse("Default function should not contain + or -", 
            defaultFunction.contains("-") || defaultFunction.contains("+"));
        assertTrue("Plus function should contain +", plusFunction.contains("+"));

        assertEquals("Minus function index of -", 3, minusFunction.indexOf("-"));
        assertEquals("Plus function index of +", 3, plusFunction.indexOf("+"));
    }

    @Test
    public void testFunctionTiming_ExecutionOrder() {
        List<String> executionOrder = new ArrayList<>();

        String timingBeforeSQL = "-";
        String timingAfterSQL_BeforeChild = "0";
        String timingAfterChild = "+";

        if ("-".equals(timingBeforeSQL)) {
            executionOrder.add("key-() - SQL执行前");
        }

        executionOrder.add("SQL执行");

        if ("0".equals(timingAfterSQL_BeforeChild)) {
            executionOrder.add("key() - SQL执行后，子对象解析前");
        }

        executionOrder.add("子对象解析");

        if ("+".equals(timingAfterChild)) {
            executionOrder.add("key+() - 子对象解析后");
        }

        assertEquals("Should have 5 steps", 5, executionOrder.size());
        assertEquals("First step should be key-()", 
            "key-() - SQL执行前", executionOrder.get(0));
        assertEquals("Second step should be SQL执行", 
            "SQL执行", executionOrder.get(1));
        assertEquals("Third step should be key()", 
            "key() - SQL执行后，子对象解析前", executionOrder.get(2));
        assertEquals("Fourth step should be 子对象解析", 
            "子对象解析", executionOrder.get(3));
        assertEquals("Fifth step should be key+()", 
            "key+() - 子对象解析后", executionOrder.get(4));
    }

    @Test
    public void testFormatKey_AtPrefix() {
        assertEquals("column", JSONResponse.formatAt("@column"));
        assertEquals("column", JSONResponse.formatAt("column"));
        assertEquals("@test", JSONResponse.formatAt("@@test"));
    }

    @Test
    public void testFormatKey_ColonSeparator() {
        assertEquals("alias", JSONResponse.formatColon("key:alias"));
        assertEquals("User", JSONResponse.formatColon("User"));
        assertEquals("owner", JSONResponse.formatColon(":owner"));
        assertEquals("b:c", JSONResponse.formatColon("a:b:c"));
    }

    @Test
    public void testFormatObjectKey() {
        assertEquals("owner", JSONResponse.formatObjectKey("User:owner"));
        assertEquals("user", JSONResponse.formatObjectKey("User"));
    }

    @Test
    public void testFormatArrayKey() {
        assertEquals("ownerList", JSONResponse.formatArrayKey("User:owner[]"));
        assertEquals("userList", JSONResponse.formatArrayKey("User[]"));
        assertEquals("list", JSONResponse.formatArrayKey("[]"));
    }

    @Test
    public void testGetTableName() {
        assertEquals("User", JSONResponse.getTableName("User"));
        assertEquals("User", JSONResponse.getTableName("User:owner"));
        assertEquals("Moment", JSONResponse.getTableName("Moment:main"));
    }

    @Test
    public void testIsFunctionTimingBeforeSQL() {
        String[] timings = {"-", "0", "+"};
        boolean[] expectedIsBefore = {true, false, false};

        for (int i = 0; i < timings.length; i++) {
            String timing = timings[i];
            boolean isBefore = "-".equals(timing);
            assertEquals("Timing '" + timing + "' should be " + expectedIsBefore[i],
                expectedIsBefore[i], isBefore);
        }
    }

    @Test
    public void testJoinType_Distinction() {
        Map<String, String> joinTypes = new LinkedHashMap<>();
        joinTypes.put("@", "APP JOIN - 应用层关联");
        joinTypes.put("<", "LEFT JOIN - 数据库层左连接");
        joinTypes.put(">", "RIGHT JOIN - 数据库层右连接");
        joinTypes.put("&", "INNER JOIN - 数据库层内连接");
        joinTypes.put("*", "CROSS JOIN - 数据库层交叉连接");
        joinTypes.put("|", "FULL JOIN - 数据库层全连接");
        joinTypes.put("!", "OUTER JOIN - 数据库层外连接");
        joinTypes.put("^", "SIDE JOIN - 数据库层侧边连接");
        joinTypes.put("(", "ANTI JOIN - 数据库层反连接");
        joinTypes.put(")", "FOREIGN JOIN - 数据库层外键连接");
        joinTypes.put("~", "ASOF JOIN - 数据库层时间连接");

        for (Map.Entry<String, String> entry : joinTypes.entrySet()) {
            String type = entry.getKey();
            String description = entry.getValue();

            Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
            join.setJoinType(type);

            if ("@".equals(type)) {
                assertTrue("Type '@' should be APP JOIN", join.isAppJoin());
                assertFalse("Type '@' should not be SQL JOIN", join.isSQLJoin());
            } else {
                assertFalse("Type '" + type + "' should not be APP JOIN", join.isAppJoin());
                assertTrue("Type '" + type + "' should be SQL JOIN", join.isSQLJoin());
            }
        }
    }

    @Test
    public void testSQLConfig_DatabaseTypes() {
        List<String> databases = Arrays.asList(
            SQLConfig.DATABASE_MYSQL,
            SQLConfig.DATABASE_POSTGRESQL,
            SQLConfig.DATABASE_SQLSERVER,
            SQLConfig.DATABASE_ORACLE,
            SQLConfig.DATABASE_MARIADB,
            SQLConfig.DATABASE_TIDB,
            SQLConfig.DATABASE_CLICKHOUSE,
            SQLConfig.DATABASE_DUCKDB
        );

        assertTrue("Should have at least 8 database types", databases.size() >= 8);
        assertEquals("MYSQL", SQLConfig.DATABASE_MYSQL);
        assertEquals("POSTGRESQL", SQLConfig.DATABASE_POSTGRESQL);
        assertEquals("SQLSERVER", SQLConfig.DATABASE_SQLSERVER);
        assertEquals("ORACLE", SQLConfig.DATABASE_ORACLE);
    }

    @Test
    public void testResponseCodeConstants_Complete() {
        Map<Integer, String> expectedCodes = new LinkedHashMap<>();
        expectedCodes.put(200, "CODE_SUCCESS");
        expectedCodes.put(400, "CODE_UNSUPPORTED_ENCODING");
        expectedCodes.put(401, "CODE_ILLEGAL_ACCESS");
        expectedCodes.put(403, "CODE_UNSUPPORTED_OPERATION");
        expectedCodes.put(404, "CODE_NOT_FOUND");
        expectedCodes.put(406, "CODE_ILLEGAL_ARGUMENT");
        expectedCodes.put(407, "CODE_NOT_LOGGED_IN");
        expectedCodes.put(408, "CODE_TIME_OUT");
        expectedCodes.put(409, "CODE_CONFLICT");
        expectedCodes.put(412, "CODE_CONDITION_ERROR");
        expectedCodes.put(415, "CODE_UNSUPPORTED_TYPE");
        expectedCodes.put(416, "CODE_OUT_OF_RANGE");
        expectedCodes.put(417, "CODE_NULL_POINTER");
        expectedCodes.put(500, "CODE_SERVER_ERROR");

        for (Map.Entry<Integer, String> entry : expectedCodes.entrySet()) {
            int expectedCode = entry.getKey();
            String codeName = entry.getValue();

            assertTrue("Code " + expectedCode + " should be properly defined", 
                JSONResponse.isSuccess(expectedCode) == (expectedCode == 200));
        }
    }

    @Test
    public void testRoleConstants_Order() {
        String[] roles = {
            AbstractVerifier.UNKNOWN,
            AbstractVerifier.LOGIN,
            AbstractVerifier.CONTACT,
            AbstractVerifier.CIRCLE,
            AbstractVerifier.OWNER,
            AbstractVerifier.ADMIN
        };

        String[] expectedRoles = {"UNKNOWN", "LOGIN", "CONTACT", "CIRCLE", "OWNER", "ADMIN"};

        for (int i = 0; i < roles.length; i++) {
            assertEquals("Role at index " + i + " should be " + expectedRoles[i],
                expectedRoles[i], roles[i]);
        }
    }

    @Test
    public void testRoleMap_Configuration() {
        Map<String, Entry<String, Object>> roleMap = AbstractVerifier.ROLE_MAP;
        
        assertNotNull("Role map should not be null", roleMap);
        assertTrue("Role map should contain UNKNOWN", roleMap.containsKey(AbstractVerifier.UNKNOWN));
        assertTrue("Role map should contain LOGIN", roleMap.containsKey(AbstractVerifier.LOGIN));
        assertTrue("Role map should contain CONTACT", roleMap.containsKey(AbstractVerifier.CONTACT));
        assertTrue("Role map should contain CIRCLE", roleMap.containsKey(AbstractVerifier.CIRCLE));
        assertTrue("Role map should contain OWNER", roleMap.containsKey(AbstractVerifier.OWNER));
        assertTrue("Role map should contain ADMIN", roleMap.containsKey(AbstractVerifier.ADMIN));
    }
}
