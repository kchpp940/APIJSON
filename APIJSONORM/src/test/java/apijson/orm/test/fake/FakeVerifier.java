/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test.fake;

import apijson.RequestMethod;
import apijson.orm.*;
import apijson.orm.exception.NotLoggedInException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FakeVerifier implements Verifier<Long, Map<String, Object>, List<Object>> {

    private Parser<Long, Map<String, Object>, List<Object>> parser;
    private Visitor<Long> visitor;
    private final List<String> callHistory = new ArrayList<>();
    private boolean shouldFailLogin = false;
    private boolean shouldFailRole = false;
    private boolean shouldFailContent = false;

    public FakeVerifier() {
    }

    public void recordCall(String methodName) {
        callHistory.add(methodName);
    }

    public List<String> getCallHistory() {
        return callHistory;
    }

    public void clearCallHistory() {
        callHistory.clear();
    }

    public void setShouldFailLogin(boolean shouldFailLogin) {
        this.shouldFailLogin = shouldFailLogin;
    }

    public void setShouldFailRole(boolean shouldFailRole) {
        this.shouldFailRole = shouldFailRole;
    }

    public void setShouldFailContent(boolean shouldFailContent) {
        this.shouldFailContent = shouldFailContent;
    }

    @Override
    public boolean verifyAccess(SQLConfig<Long, Map<String, Object>, List<Object>> config) throws Exception {
        recordCall("verifyAccess");
        return true;
    }

    @Override
    public void verifyRole(SQLConfig<Long, Map<String, Object>, List<Object>> config, String table, RequestMethod method, String role) throws Exception {
        recordCall("verifyRole");
        if (shouldFailRole) {
            throw new Exception("Role verification failed for role: " + role);
        }
    }

    @Override
    public void verifyLogin() throws Exception {
        recordCall("verifyLogin");
        if (shouldFailLogin) {
            throw new NotLoggedInException("Not logged in");
        }
    }

    @Override
    public void verifyAdmin() throws Exception {
        recordCall("verifyAdmin");
    }

    @Override
    public void verifyRepeat(String table, String key, Object value) throws Exception {
        recordCall("verifyRepeat");
    }

    @Override
    public void verifyRepeat(String table, String key, Object value, long exceptId) throws Exception {
        recordCall("verifyRepeat(with exceptId)");
    }

    @Override
    public Map<String, Object> verifyRequest(RequestMethod method, String name, Map<String, Object> target, 
            Map<String, Object> request, int maxUpdateCount, String database, 
            String datasource, String namespace, String catalog, String schema) throws Exception {
        recordCall("verifyRequest");
        if (shouldFailContent) {
            throw new Exception("Content verification failed");
        }
        return target;
    }

    @Override
    public Map<String, Object> verifyResponse(RequestMethod method, String name, 
            Map<String, Object> target, Map<String, Object> response,
            String database, String schema, Parser<Long, Map<String, Object>, List<Object>> parser,
            OnParseCallback<Long, Map<String, Object>, List<Object>> callback) throws Exception {
        recordCall("verifyResponse");
        return response;
    }

    @Override
    public Parser<Long, Map<String, Object>, List<Object>> createParser() {
        recordCall("createParser");
        return parser;
    }

    @Override
    public Parser<Long, Map<String, Object>, List<Object>> getParser() {
        return parser;
    }

    @Override
    public Verifier<Long, Map<String, Object>, List<Object>> setParser(AbstractParser<Long, Map<String, Object>, List<Object>> parser) {
        this.parser = parser;
        return this;
    }

    @Override
    public Visitor<Long> getVisitor() {
        return visitor;
    }

    @Override
    public Verifier<Long, Map<String, Object>, List<Object>> setVisitor(Visitor<Long> visitor) {
        this.visitor = visitor;
        return this;
    }

    @Override
    public String getVisitorIdKey(SQLConfig<Long, Map<String, Object>, List<Object>> config) {
        return "userId";
    }
}
