/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import apijson.JSON;
import apijson.NotNull;
import apijson.orm.AbstractSQLConfig;
import apijson.orm.AbstractSQLExecutor;
import apijson.orm.Join;
import apijson.orm.Parser;
import apijson.orm.SQLConfig;

/**
 * FakeSQLExecutor - 模拟 SQL 执行器
 * 用于验证 SQL 生成、JOIN 分流、执行时机等契约
 * 不依赖真实数据库
 */
public class FakeSQLExecutor<T, M extends Map<String, Object>, L extends List<Object>>
    extends AbstractSQLExecutor<T, M, L> {

    private final Map<String, List<M>> queryResults = new HashMap<>();
    private final Map<String, Integer> updateResults = new HashMap<>();
    private boolean shouldThrowException = false;
    private Exception exceptionToThrow = null;

    public void setQueryResult(String tableName, List<M> results) {
        this.queryResults.put(tableName, results);
    }

    public void setUpdateResult(String tableName, int affectedRows) {
        this.updateResults.put(tableName, affectedRows);
    }

    public void setShouldThrowException(boolean shouldThrow) {
        this.shouldThrowException = shouldThrow;
    }

    public void setExceptionToThrow(Exception e) {
        this.exceptionToThrow = e;
    }

    @Override
    public M execute(@NotNull SQLConfig<T, M, L> config, boolean unknownType) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.execute",
            config.getMethod(), config.getTable(), config.isPrepared());

        if (shouldThrowException) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            throw new SQLException("FakeSQLExecutor configured to throw");
        }

        String table = config.getTable();
        switch (config.getMethod()) {
            case GET:
            case GETS:
            case HEAD:
            case HEADS:
                List<M> results = queryResults.get(table);
                if (results != null && !results.isEmpty()) {
                    int pos = config.getPosition();
                    if (pos < results.size()) {
                        return results.get(pos);
                    }
                }
                return JSON.createJSONObject();
            case POST:
            case PUT:
            case DELETE:
                M result = JSON.createJSONObject();
                Integer affected = updateResults.get(table);
                result.put("count", affected != null ? affected : 1);
                result.put("code", 200);
                result.put("msg", "success");
                return result;
            default:
                return JSON.createJSONObject();
        }
    }

    @Override
    public ResultSet executeQuery(@NotNull Statement statement, String sql) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeQuery", sql);
        throw new UnsupportedOperationException("FakeSQLExecutor does not support raw JDBC");
    }

    @Override
    public int executeUpdate(@NotNull Statement statement, String sql) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeUpdate", sql);
        throw new UnsupportedOperationException("FakeSQLExecutor does not support raw JDBC");
    }

    @Override
    public ResultSet execute(@NotNull Statement statement, String sql) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeStatement", sql);
        throw new UnsupportedOperationException("FakeSQLExecutor does not support raw JDBC");
    }

    @Override
    public Connection getConnection(@NotNull SQLConfig<T, M, L> config) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.getConnection", config.getDatabase());
        throw new UnsupportedOperationException("FakeSQLExecutor does not support real connections");
    }

    @Override
    protected void executeAppJoin(SQLConfig<T, M, L> config, List<M> resultList,
        Map<String, List<M>> childMap, Map<String, String> keyMap) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeAppJoin", config.getJoinList());
        List<Join<T, M, L>> joins = config.getJoinList();
        if (joins != null) {
            for (Join<T, M, L> join : joins) {
                if (join.isAppJoin()) {
                    CallRecorder.getInstance().record("SQLExecutor.processAppJoin",
                        join.getJoinConfig().getTable());
                }
            }
        }
    }

    @Override
    public int executeUpdate(SQLConfig<T, M, L> config) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeUpdate", config.getMethod(), config.getTable());
        Integer affected = updateResults.get(config.getTable());
        return affected != null ? affected : 1;
    }

    @Override
    public ResultSet executeQuery(SQLConfig<T, M, L> config) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.executeQuery", config.getTable());
        throw new UnsupportedOperationException("FakeSQLExecutor does not support raw ResultSet");
    }

    @Override
    public PreparedStatement getStatement(@NotNull SQLConfig<T, M, L> config, String sql) throws Exception {
        CallRecorder.getInstance().record("SQLExecutor.getStatement", sql);
        throw new UnsupportedOperationException("FakeSQLExecutor does not support real PreparedStatement");
    }

    @Override
    public PreparedStatement setArgument(@NotNull SQLConfig<T, M, L> config,
        @NotNull PreparedStatement statement, int index, Object value) throws SQLException {
        CallRecorder.getInstance().record("SQLExecutor.setArgument", index, value);
        return statement;
    }
}
