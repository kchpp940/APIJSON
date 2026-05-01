/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.JSONResponse;
import apijson.RequestMethod;
import org.junit.Test;

import static org.junit.Assert.*;

public class RequestMethodTest {

    @Test
    public void testIsQueryMethod() {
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
    }

    @Test
    public void testIsUpdateMethod() {
        RequestMethod[] updateMethods = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE,
            RequestMethod.CRUD
        };

        for (RequestMethod method : updateMethods) {
            assertFalse(method + " should not be query method", 
                RequestMethod.isQueryMethod(method));
            assertTrue(method + " should be update method", 
                RequestMethod.isUpdateMethod(method));
        }
    }

    @Test
    public void testIsPublicMethod() {
        assertTrue("GET should be public method", 
            RequestMethod.isPublicMethod(RequestMethod.GET));
        assertTrue("HEAD should be public method", 
            RequestMethod.isPublicMethod(RequestMethod.HEAD));
        assertTrue("null should be public method", 
            RequestMethod.isPublicMethod(null));

        assertFalse("GETS should not be public method", 
            RequestMethod.isPublicMethod(RequestMethod.GETS));
        assertFalse("POST should not be public method", 
            RequestMethod.isPublicMethod(RequestMethod.POST));
    }

    @Test
    public void testIsPrivateMethod() {
        assertFalse("GET should not be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.GET));
        assertFalse("HEAD should not be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.HEAD));

        assertTrue("GETS should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.GETS));
        assertTrue("HEADS should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.HEADS));
        assertTrue("POST should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.POST));
        assertTrue("PUT should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.PUT));
        assertTrue("DELETE should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.DELETE));
        assertTrue("CRUD should be private method", 
            RequestMethod.isPrivateMethod(RequestMethod.CRUD));
    }

    @Test
    public void testIsGetMethod() {
        assertTrue("GET should be get method", 
            RequestMethod.isGetMethod(RequestMethod.GET, true));
        assertTrue("GET should be get method", 
            RequestMethod.isGetMethod(RequestMethod.GET, false));

        assertTrue("GETS should be get method when containPrivate=true", 
            RequestMethod.isGetMethod(RequestMethod.GETS, true));
        assertFalse("GETS should not be get method when containPrivate=false", 
            RequestMethod.isGetMethod(RequestMethod.GETS, false));

        assertFalse("HEAD should not be get method", 
            RequestMethod.isGetMethod(RequestMethod.HEAD, true));
    }

    @Test
    public void testIsHeadMethod() {
        assertTrue("HEAD should be head method", 
            RequestMethod.isHeadMethod(RequestMethod.HEAD, true));
        assertTrue("HEAD should be head method", 
            RequestMethod.isHeadMethod(RequestMethod.HEAD, false));

        assertTrue("HEADS should be head method when containPrivate=true", 
            RequestMethod.isHeadMethod(RequestMethod.HEADS, true));
        assertFalse("HEADS should not be head method when containPrivate=false", 
            RequestMethod.isHeadMethod(RequestMethod.HEADS, false));

        assertFalse("GET should not be head method", 
            RequestMethod.isHeadMethod(RequestMethod.GET, true));
    }

    @Test
    public void testGetName() {
        assertEquals("GET", RequestMethod.getName(RequestMethod.GET));
        assertEquals("POST", RequestMethod.getName(RequestMethod.POST));
        assertEquals("PUT", RequestMethod.getName(RequestMethod.PUT));
        assertEquals("DELETE", RequestMethod.getName(RequestMethod.DELETE));
        assertEquals("GET", RequestMethod.getName(null));
    }

    @Test
    public void testAllMethods() {
        assertEquals(8, RequestMethod.ALL.length);
        assertArrayEquals(
            new RequestMethod[]{
                RequestMethod.GET, RequestMethod.HEAD, 
                RequestMethod.GETS, RequestMethod.HEADS,
                RequestMethod.POST, RequestMethod.PUT, 
                RequestMethod.DELETE, RequestMethod.CRUD
            },
            RequestMethod.ALL
        );
    }

    @Test
    public void testAllNameList() {
        assertEquals(8, RequestMethod.ALL_NAME_LIST.size());
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("GET"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("POST"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("PUT"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("DELETE"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("GETS"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("HEADS"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("HEAD"));
        assertTrue(RequestMethod.ALL_NAME_LIST.contains("CRUD"));
    }
}
