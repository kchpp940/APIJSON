/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test.fake;

import apijson.JSONResponse;
import apijson.RequestMethod;
import apijson.orm.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeSQLExecutor implements SQLExecutor<Long, Map<String, Object>, List<Object>> {

    private Parser<Long, Map<String, Object>, List<Object>> parser;
    private final List<String> callHistory = new ArrayList<>();
    private final List<SQLConfig<Long, Map<String, Object>, List<Object>>> executedConfigs = new ArrayList<>();
    private final Map<String, List<Map<String, Object>>> cache = new HashMap<>();

    private boolean shouldThrowException = false;
    private Exception exceptionToThrow = null;
    private int updateCount = 1;
    private List<Map<String, Object>> queryResults = new ArrayList<>();

    public FakeSQLExecutor() {
        Map<String, Object> defaultRow = new HashMap<>();
        defaultRow.put("id", 82001L);
        defaultRow.put("userId", 82001L);
        defaultRow.put("name", "TestUser");
        defaultRow.put("phone", "13800138000");
        defaultRow.put("createTime", System.currentTimeMillis());
        queryResults.add(defaultRow);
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

    public List<SQLConfig<Long, Map<String, Object>, List<Object>>> getExecutedConfigs() {
        return executedConfigs;
    }

    public void setShouldThrowException(boolean shouldThrowException) {
        this.shouldThrowException = shouldThrowException;
    }

    public void setExceptionToThrow(Exception exceptionToThrow) {
        this.exceptionToThrow = exceptionToThrow;
    }

    public void setUpdateCount(int updateCount) {
        this.updateCount = updateCount;
    }

    public void setQueryResults(List<Map<String, Object>> queryResults) {
        this.queryResults = queryResults;
    }

    @Override
    public Parser<Long, Map<String, Object>, List<Object>> getParser() {
        return parser;
    }

    @Override
    public SQLExecutor<Long, Map<String, Object>, List<Object>> setParser(Parser<Long, Map<String, Object>, List<Object>> parser) {
        this.parser = parser;
        return this;
    }

    @Override
    public void putCache(String sql, List<Map<String, Object>> list, SQLConfig<Long, Map<String, Object>, List<Object>> config) {
        recordCall("putCache");
        cache.put(sql, list);
    }

    @Override
    public List<Map<String, Object>> getCache(String sql, SQLConfig<Long, Map<String, Object>, List<Object>> config) {
        recordCall("getCache");
        return cache.get(sql);
    }

    @Override
    public Map<String, Object> getCacheItem(String sql, int position, SQLConfig<Long, Map<String, Object>, List<Object>> config) {
        recordCall("getCacheItem");
        List<Map<String, Object>> list = cache.get(sql);
        return (list != null && position >= 0 && position < list.size()) ? list.get(position) : null;
    }

    @Override
    public void removeCache(String sql, SQLConfig<Long, Map<String, Object>, List<Object>> config) {
        recordCall("removeCache");
        cache.remove(sql);
    }

    @Override
    public Map<String, Object> execute(SQLConfig<Long, Map<String, Object>, List<Object>> config, boolean unknownType) throws Exception {
        recordCall("execute");
        executedConfigs.add(config);

        if (shouldThrowException && exceptionToThrow != null) {
            throw exceptionToThrow;
        }

        Map<String, Object> result = new HashMap<>();
        RequestMethod method = config.getMethod();

        if (RequestMethod.isQueryMethod(method)) {
            result.put(JSONResponse.KEY_OK, true);
            result.put(JSONResponse.KEY_CODE, JSONResponse.CODE_SUCCESS);
            result.put(JSONResponse.KEY_MSG, JSONResponse.MSG_SUCCEED);
            result.put(JSONResponse.KEY_COUNT, queryResults.size());
            result.put(JSONResponse.KEY_TOTAL, queryResults.size());

            if (config.getType() == SQLConfig.TYPE_ITEM) {
                if (!queryResults.isEmpty()) {
                    result.putAll(queryResults.get(0));
                }
            } else {
                List<Object> items = new ArrayList<>(queryResults);
                result.put(config.getTable() + "List", items);
            }
        } else {
            result.put(JSONResponse.KEY_OK, true);
            result.put(JSONResponse.KEY_CODE, JSONResponse.CODE_SUCCESS);
            result.put(JSONResponse.KEY_MSG, JSONResponse.MSG_SUCCEED);
            result.put(JSONResponse.KEY_COUNT, updateCount);

            if (config.getContent() != null) {
                result.putAll(config.getContent());
            }
        }

        return result;
    }

    @Override
    public ResultSet executeQuery(SQLConfig<Long, Map<String, Object>, List<Object>> config, String sql) throws Exception {
        recordCall("executeQuery");
        executedConfigs.add(config);
        throw new UnsupportedOperationException("FakeSQLExecutor.executeQuery not implemented - use execute instead");
    }

    @Override
    public int executeUpdate(SQLConfig<Long, Map<String, Object>, List<Object>> config, String sql) throws Exception {
        recordCall("executeUpdate");
        executedConfigs.add(config);
        return updateCount;
    }

    @Override
    public boolean isJSONType(SQLConfig<Long, Map<String, Object>, List<Object>> config, ResultSetMetaData rsmd, int position, String label) {
        return false;
    }

    @Override
    public Connection getConnection(SQLConfig<Long, Map<String, Object>, List<Object>> config) throws Exception {
        recordCall("getConnection");
        throw new UnsupportedOperationException("FakeSQLExecutor.getConnection not implemented");
    }

    @Override
    public Statement getStatement(SQLConfig<Long, Map<String, Object>, List<Object>> config, String sql) throws Exception {
        recordCall("getStatement");
        throw new UnsupportedOperationException("FakeSQLExecutor.getStatement not implemented");
    }

    @Override
    public int getTransactionIsolation() {
        return Connection.TRANSACTION_READ_COMMITTED;
    }

    @Override
    public void setTransactionIsolation(int transactionIsolation) {
    }

    @Override
    public void begin(int transactionIsolation) throws SQLException {
        recordCall("begin");
    }

    @Override
    public void rollback() throws SQLException {
        recordCall("rollback");
    }

    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        recordCall("rollback(savepoint)");
    }

    @Override
    public void commit() throws SQLException {
        recordCall("commit");
    }

    @Override
    public void close() {
        recordCall("close");
    }

    @Override
    public ResultSet executeQuery(Statement statement, String sql) throws Exception {
        recordCall("executeQuery(statement, sql)");
        throw new UnsupportedOperationException("FakeSQLExecutor.executeQuery(statement, sql) not implemented");
    }

    @Override
    public int executeUpdate(Statement statement, String sql) throws Exception {
        recordCall("executeUpdate(statement, sql)");
        return updateCount;
    }

    @Override
    public ResultSet execute(Statement statement, String sql) throws Exception {
        recordCall("execute(statement, sql)");
        throw new UnsupportedOperationException("FakeSQLExecutor.execute(statement, sql) not implemented");
    }

    @Override
    public int getGeneratedSQLCount() {
        return executedConfigs.size();
    }

    @Override
    public int getCachedSQLCount() {
        return cache.size();
    }

    @Override
    public int getExecutedSQLCount() {
        return executedConfigs.size();
    }

    @Override
    public long getExecutedSQLDuration() {
        return 0;
    }

    @Override
    public long getSqlResultDuration() {
        return 0;
    }
}
