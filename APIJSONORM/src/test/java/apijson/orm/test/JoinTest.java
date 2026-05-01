/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.orm.Join;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JoinTest {

    @Test
    public void testJoinType_IsAppJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setJoinType("@");
        assertTrue(join.isAppJoin());
        assertFalse(join.isSQLJoin());
    }

    @Test
    public void testJoinType_IsSQLJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();

        join.setJoinType("<");
        assertFalse(join.isAppJoin());
        assertTrue(join.isSQLJoin());

        join.setJoinType(">");
        assertTrue(join.isSQLJoin());

        join.setJoinType("&");
        assertTrue(join.isSQLJoin());

        join.setJoinType("*");
        assertTrue(join.isSQLJoin());

        join.setJoinType("|");
        assertTrue(join.isSQLJoin());

        join.setJoinType("!");
        assertTrue(join.isSQLJoin());

        join.setJoinType("^");
        assertTrue(join.isSQLJoin());

        join.setJoinType("(");
        assertTrue(join.isSQLJoin());

        join.setJoinType(")");
        assertTrue(join.isSQLJoin());

        join.setJoinType("~");
        assertTrue(join.isSQLJoin());
    }

    @Test
    public void testJoinType_IsLeftJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("<");
        assertTrue(join.isLeftJoin());
    }

    @Test
    public void testJoinType_IsRightJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType(">");
        assertTrue(join.isRightJoin());
    }

    @Test
    public void testJoinType_IsCrossJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("*");
        assertTrue(join.isCrossJoin());
    }

    @Test
    public void testJoinType_IsInnerJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("&");
        assertTrue(join.isInnerJoin());
    }

    @Test
    public void testJoinType_IsFullJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setJoinType("|");
        assertTrue(join.isFullJoin());

        join.setJoinType("");
        assertTrue(join.isFullJoin());
    }

    @Test
    public void testJoinType_IsOuterJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("!");
        assertTrue(join.isOuterJoin());
    }

    @Test
    public void testJoinType_IsSideJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("^");
        assertTrue(join.isSideJoin());
    }

    @Test
    public void testJoinType_IsAntiJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("(");
        assertTrue(join.isAntiJoin());
    }

    @Test
    public void testJoinType_IsForeignJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType(")");
        assertTrue(join.isForeignJoin());
    }

    @Test
    public void testJoinType_IsAsofJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        join.setJoinType("~");
        assertTrue(join.isAsofJoin());
    }

    @Test
    public void testJoinType_IsLeftOrRightJoin() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setJoinType("<");
        assertTrue(join.isLeftOrRightJoin());

        join.setJoinType(">");
        assertTrue(join.isLeftOrRightJoin());

        join.setJoinType("&");
        assertFalse(join.isLeftOrRightJoin());
    }

    @Test
    public void testJoinType_StaticMethods() {
        Join<Long, Map<String, Object>, List<Object>> appJoin = new Join<>();
        appJoin.setJoinType("@");

        Join<Long, Map<String, Object>, List<Object>> sqlJoin = new Join<>();
        sqlJoin.setJoinType("<");

        assertTrue(Join.isAppJoin(appJoin));
        assertFalse(Join.isAppJoin(sqlJoin));
        assertFalse(Join.isAppJoin(null));

        assertTrue(Join.isSQLJoin(sqlJoin));
        assertFalse(Join.isSQLJoin(appJoin));
        assertFalse(Join.isSQLJoin(null));

        assertTrue(Join.isLeftOrRightJoin(sqlJoin));
        assertFalse(Join.isLeftOrRightJoin(appJoin));
        assertFalse(Join.isLeftOrRightJoin(null));
    }

    @Test
    public void testOne2OneVsOne2Many() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setCount(1);
        join.setPath("/User/id@");
        assertTrue(join.isOne2One());
        assertFalse(join.isOne2Many());

        join.setCount(5);
        assertFalse(join.isOne2One());
        assertTrue(join.isOne2Many());

        join.setCount(1);
        join.setPath("/User[]/id@");
        assertFalse(join.isOne2One());
        assertTrue(join.isOne2Many());
    }

    @Test
    public void testCanCacheViceTable() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setJoinType("@");
        assertTrue(join.canCacheViceTable());

        join.setJoinType("<");
        assertTrue(join.canCacheViceTable());

        join.setJoinType(">");
        assertTrue(join.canCacheViceTable());

        join.setJoinType("&");
        assertTrue(join.canCacheViceTable());

        join.setJoinType("*");
        assertTrue(join.canCacheViceTable());

        join.setJoinType(")");
        assertTrue(join.canCacheViceTable());

        join.setJoinType("|");
        assertFalse(join.canCacheViceTable());
    }

    @Test
    public void testJoinProperties() {
        Join<Long, Map<String, Object>, List<Object>> join = new Join<>();
        
        join.setPath("/User/id@");
        assertEquals("/User/id@", join.getPath());

        join.setTable("User");
        assertEquals("User", join.getTable());

        join.setAlias("owner");
        assertEquals("owner", join.getAlias());

        join.setCount(1);
        assertEquals(1, join.getCount());

        List<Join.On> onList = new ArrayList<>();
        join.setOnList(onList);
        assertEquals(onList, join.getOnList());
    }
}
