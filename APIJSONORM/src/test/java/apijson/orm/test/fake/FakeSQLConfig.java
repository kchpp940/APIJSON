/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test.fake;

import apijson.JSON;
import apijson.JSONResponse;
import apijson.RequestMethod;
import apijson.StringUtil;
import apijson.orm.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeSQLConfig implements SQLConfig<Long, Map<String, Object>, List<Object>> {

    private RequestMethod method;
    private String table;
    private String alias;
    private String database;
    private String schema;
    private Map<String, Object> where = new HashMap<>();
    private List<String> column;
    private List<Join<Long, Map<String, Object>, List<Object>>> joinList;
    private int count;
    private int page;
    private int position;
    private Map<String, Object> content;
    private Parser<Long, Map<String, Object>, List<Object>> parser;
    private ObjectParser<Long, Map<String, Object>, List<Object>> objectParser;
    private String role;
    private int type;
    private boolean isTest;
    private List<List<Object>> values;

    private final List<String> callHistory = new ArrayList<>();

    public FakeSQLConfig() {
        this(null, null);
    }

    public FakeSQLConfig(RequestMethod method, String table) {
        this.method = method;
        this.table = table;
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

    @Override
    public Parser<Long, Map<String, Object>, List<Object>> gainParser() {
        recordCall("gainParser");
        return parser;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setParser(Parser<Long, Map<String, Object>, List<Object>> parser) {
        this.parser = parser;
        return this;
    }

    @Override
    public ObjectParser<Long, Map<String, Object>, List<Object>> gainObjectParser() {
        recordCall("gainObjectParser");
        return objectParser;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setObjectParser(ObjectParser<Long, Map<String, Object>, List<Object>> objectParser) {
        this.objectParser = objectParser;
        return this;
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setVersion(int version) {
        return this;
    }

    @Override
    public String getTag() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setTag(String tag) {
        return this;
    }

    @Override
    public boolean isTSQL() {
        return false;
    }

    @Override
    public boolean isMSQL() {
        return false;
    }

    @Override
    public boolean isPSQL() {
        return false;
    }

    @Override
    public boolean isMySQL() {
        return false;
    }

    @Override
    public boolean isPostgreSQL() {
        return false;
    }

    @Override
    public boolean isSQLServer() {
        return false;
    }

    @Override
    public boolean isOracle() {
        return false;
    }

    @Override
    public boolean isDb2() {
        return false;
    }

    @Override
    public boolean isMariaDB() {
        return false;
    }

    @Override
    public boolean isTiDB() {
        return false;
    }

    @Override
    public boolean isCockroachDB() {
        return false;
    }

    @Override
    public boolean isDameng() {
        return false;
    }

    @Override
    public boolean isKingBase() {
        return false;
    }

    @Override
    public boolean isElasticsearch() {
        return false;
    }

    @Override
    public boolean isManticore() {
        return false;
    }

    @Override
    public boolean isClickHouse() {
        return false;
    }

    @Override
    public boolean isHive() {
        return false;
    }

    @Override
    public boolean isPresto() {
        return false;
    }

    @Override
    public boolean isTrino() {
        return false;
    }

    @Override
    public boolean isSnowflake() {
        return false;
    }

    @Override
    public boolean isDatabend() {
        return false;
    }

    @Override
    public boolean isDatabricks() {
        return false;
    }

    @Override
    public boolean isCassandra() {
        return false;
    }

    @Override
    public boolean isMilvus() {
        return false;
    }

    @Override
    public boolean isInfluxDB() {
        return false;
    }

    @Override
    public boolean isTDengine() {
        return false;
    }

    @Override
    public boolean isTimescaleDB() {
        return false;
    }

    @Override
    public boolean isQuestDB() {
        return false;
    }

    @Override
    public boolean isIoTDB() {
        return false;
    }

    @Override
    public boolean isRedis() {
        return false;
    }

    @Override
    public boolean isMongoDB() {
        return false;
    }

    @Override
    public boolean isKafka() {
        return false;
    }

    @Override
    public boolean isMQ() {
        return false;
    }

    @Override
    public boolean isSQLite() {
        return false;
    }

    @Override
    public boolean isDuckDB() {
        return false;
    }

    @Override
    public boolean isSurrealDB() {
        return false;
    }

    @Override
    public boolean isOpenGauss() {
        return false;
    }

    @Override
    public boolean isDoris() {
        return false;
    }

    @Override
    public boolean limitSQLCount() {
        return false;
    }

    @Override
    public boolean isWithAsEnable() {
        return false;
    }

    @Override
    public boolean allowPartialUpdateFailed() {
        return false;
    }

    @Override
    public String getIdKey() {
        return "id";
    }

    @Override
    public String getUserIdKey() {
        return "userId";
    }

    @Override
    public String gainDBVersion() {
        return "5.7";
    }

    @Override
    public String gainDBUri() {
        return "jdbc:mysql://localhost:3306/test";
    }

    @Override
    public String gainDBAccount() {
        return "root";
    }

    @Override
    public String gainDBPassword() {
        return "password";
    }

    @Override
    public String gainSQL(boolean prepared) throws Exception {
        recordCall("gainSQL");
        StringBuilder sb = new StringBuilder();
        if (RequestMethod.isQueryMethod(method)) {
            sb.append("SELECT ");
            if (column != null && !column.isEmpty()) {
                String[] colArray = column.toArray(new String[0]);
                sb.append(StringUtil.join(colArray, ","));
            } else {
                sb.append("*");
            }
            sb.append(" FROM ").append(gainSQLTable());
            if (where != null && !where.isEmpty()) {
                sb.append(" WHERE 1=1");
            }
        } else if (method == RequestMethod.POST) {
            sb.append("INSERT INTO ").append(gainSQLTable()).append(" (...) VALUES (...)");
        } else if (method == RequestMethod.PUT) {
            sb.append("UPDATE ").append(gainSQLTable()).append(" SET ... WHERE 1=1");
        } else if (method == RequestMethod.DELETE) {
            sb.append("DELETE FROM ").append(gainSQLTable()).append(" WHERE 1=1");
        }
        return sb.toString();
    }

    @Override
    public boolean isTest() {
        return isTest;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setTest(boolean test) {
        isTest = test;
        return this;
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setType(int type) {
        this.type = type;
        return this;
    }

    @Override
    public int getCount() {
        return count;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCount(int count) {
        this.count = count;
        return this;
    }

    @Override
    public int getPage() {
        return page;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setPage(int page) {
        this.page = page;
        return this;
    }

    @Override
    public int getQuery() {
        return 0;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setQuery(int query) {
        return this;
    }

    @Override
    public Boolean getCompat() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCompat(Boolean compat) {
        return this;
    }

    @Override
    public int getPosition() {
        return position;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setPosition(int position) {
        this.position = position;
        return this;
    }

    @Override
    public int getCache() {
        return 0;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCache(int cache) {
        return this;
    }

    @Override
    public boolean isExplain() {
        return false;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setExplain(boolean explain) {
        return this;
    }

    @Override
    public RequestMethod getMethod() {
        return method;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setMethod(RequestMethod method) {
        this.method = method;
        return this;
    }

    @Override
    public Object getId() {
        return where.get("id");
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setId(Object id) {
        where.put("id", id);
        return this;
    }

    @Override
    public Object getIdIn() {
        return where.get("id{}");
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setIdIn(Object idIn) {
        where.put("id{}", idIn);
        return this;
    }

    @Override
    public Object getUserId() {
        return where.get("userId");
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setUserId(Object userId) {
        where.put("userId", userId);
        return this;
    }

    @Override
    public Object getUserIdIn() {
        return where.get("userId{}");
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setUserIdIn(Object userIdIn) {
        where.put("userId{}", userIdIn);
        return this;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setRole(String role) {
        this.role = role;
        return this;
    }

    @Override
    public boolean isDistinct() {
        return false;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setDistinct(boolean distinct) {
        return this;
    }

    @Override
    public String getDatabase() {
        return database;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setDatabase(String database) {
        this.database = database;
        return this;
    }

    @Override
    public String getSQLNamespace() {
        return null;
    }

    @Override
    public String getNamespace() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setNamespace(String namespace) {
        return this;
    }

    @Override
    public String gainSQLCatalog() {
        return null;
    }

    @Override
    public String getCatalog() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCatalog(String catalog) {
        return this;
    }

    @Override
    public String gainSQLSchema() {
        return schema;
    }

    @Override
    public String getSchema() {
        return schema;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setSchema(String schema) {
        this.schema = schema;
        return this;
    }

    @Override
    public String getDatasource() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setDatasource(String datasource) {
        return this;
    }

    @Override
    public String getQuote() {
        return "`";
    }

    @Override
    public List<String> getJson() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setJson(List<String> json) {
        return this;
    }

    @Override
    public String getTable() {
        return table;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setTable(String table) {
        this.table = table;
        return this;
    }

    @Override
    public String gainSQLTable() {
        recordCall("gainSQLTable");
        return table;
    }

    @Override
    public String gainTablePath() {
        return table;
    }

    @Override
    public Map<String, String> getKeyMap() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setKeyMap(Map<String, String> keyMap) {
        return this;
    }

    @Override
    public List<String> getRaw() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setRaw(List<String> raw) {
        return this;
    }

    @Override
    public Subquery<Long, Map<String, Object>, List<Object>> getFrom() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setFrom(Subquery<Long, Map<String, Object>, List<Object>> from) {
        return this;
    }

    @Override
    public List<String> getColumn() {
        return column;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setColumn(List<String> column) {
        this.column = column;
        return this;
    }

    @Override
    public List<List<Object>> getValues() {
        return values;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setValues(List<List<Object>> values) {
        this.values = values;
        return this;
    }

    @Override
    public Map<String, Object> getContent() {
        return content;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setContent(Map<String, Object> content) {
        this.content = content;
        return this;
    }

    @Override
    public Map<String, List<String>> getCombineMap() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCombineMap(Map<String, List<String>> combineMap) {
        return this;
    }

    @Override
    public String getCombine() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCombine(String combine) {
        return this;
    }

    @Override
    public Map<String, String> getCast() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setCast(Map<String, String> cast) {
        return this;
    }

    @Override
    public List<String> getNull() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setNull(List<String> nulls) {
        return this;
    }

    @Override
    public Map<String, Object> getWhere() {
        return where;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setWhere(Map<String, Object> where) {
        if (where != null) {
            this.where = where;
        }
        return this;
    }

    @Override
    public String getGroup() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setGroup(String group) {
        return this;
    }

    @Override
    public Map<String, Object> getHaving() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setHaving(Map<String, Object> having) {
        return this;
    }

    @Override
    public String getHavingCombine() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setHavingCombine(String havingCombine) {
        return this;
    }

    @Override
    public String getSample() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setSample(String order) {
        return this;
    }

    @Override
    public String getLatest() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setLatest(String latest) {
        return this;
    }

    @Override
    public String getPartition() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setPartition(String partition) {
        return this;
    }

    @Override
    public String getFill() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setFill(String fill) {
        return this;
    }

    @Override
    public String getOrder() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setOrder(String order) {
        return this;
    }

    @Override
    public Object getWhere(String key) {
        return where.get(key);
    }

    @Override
    public Object getWhere(String key, boolean exactMatch) {
        return where.get(key);
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> putWhere(String key, Object value, boolean prior) {
        where.put(key, value);
        return this;
    }

    @Override
    public boolean isPrepared() {
        return true;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setPrepared(boolean prepared) {
        return this;
    }

    @Override
    public boolean isMain() {
        return false;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setMain(boolean main) {
        return this;
    }

    @Override
    public List<Object> getPreparedValueList() {
        return new ArrayList<>();
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setPreparedValueList(List<Object> preparedValueList) {
        return this;
    }

    @Override
    public String getAlias() {
        return alias;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @Override
    public String gainWhereString(boolean hasPrefix) throws Exception {
        recordCall("gainWhereString");
        return "1=1";
    }

    @Override
    public String gainRawSQL(String key, Object value) throws Exception {
        return gainRawSQL(key, value, false);
    }

    @Override
    public String gainRawSQL(String key, Object value, boolean throwWhenMissing) throws Exception {
        return null;
    }

    @Override
    public boolean isKeyPrefix() {
        return false;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setKeyPrefix(boolean keyPrefix) {
        return this;
    }

    @Override
    public List<Join<Long, Map<String, Object>, List<Object>>> getJoinList() {
        return joinList;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setJoinList(List<Join<Long, Map<String, Object>, List<Object>>> joinList) {
        this.joinList = joinList;
        return this;
    }

    @Override
    public boolean hasJoin() {
        return joinList != null && !joinList.isEmpty();
    }

    @Override
    public String gainSubqueryString(Subquery<Long, Map<String, Object>, List<Object>> subquery) throws Exception {
        return "";
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setProcedure(String procedure) {
        return this;
    }

    @Override
    public List<Object> getWithAsExprPreparedValueList() {
        return null;
    }

    @Override
    public SQLConfig<Long, Map<String, Object>, List<Object>> setWithAsExprPreparedValueList(List<Object> withAsExprePreparedValueList) {
        return this;
    }

    @Override
    public boolean isFakeDelete() {
        return false;
    }

    @Override
    public Map<String, Object> onFakeDelete(Map<String, Object> map) {
        return map;
    }
}
