/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm;

import apijson.StringUtil;
import java.util.*;

/**字段脱敏器 - 用于对查询结果中的敏感字段进行脱敏
 * @author APIJSON
 */
public class Desensitizer {
	
	public static final Desensitizer PHONE = new Desensitizer("PHONE") {
		@Override
		public String desensitize(String value) {
			if (value == null || value.length() < 7) {
				return value;
			}
			return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
		}
	};
	
	public static final Desensitizer EMAIL = new Desensitizer("EMAIL") {
		@Override
		public String desensitize(String value) {
			if (value == null) {
				return null;
			}
			int atIndex = value.indexOf('@');
			if (atIndex <= 0) {
				return value;
			}
			String prefix = value.substring(0, atIndex);
			String suffix = value.substring(atIndex);
			if (prefix.length() <= 1) {
				return "*" + suffix;
			}
			return prefix.substring(0, 1) + "***" + suffix;
		}
	};
	
	public static final Desensitizer ID_CARD = new Desensitizer("ID_CARD") {
		@Override
		public String desensitize(String value) {
			if (value == null || value.length() < 10) {
				return value;
			}
			return value.substring(0, 6) + "********" + value.substring(value.length() - 4);
		}
	};
	
	public static final Desensitizer TOKEN = new Desensitizer("TOKEN") {
		@Override
		public String desensitize(String value) {
			if (value == null || value.length() < 8) {
				return value;
			}
			return value.substring(0, 4) + "********" + value.substring(value.length() - 4);
		}
	};
	
	public static final Desensitizer BANK_CARD = new Desensitizer("BANK_CARD") {
		@Override
		public String desensitize(String value) {
			if (value == null || value.length() < 8) {
				return value;
			}
			return value.substring(0, 4) + "************" + value.substring(value.length() - 4);
		}
	};
	
	public static final Desensitizer NAME = new Desensitizer("NAME") {
		@Override
		public String desensitize(String value) {
			if (value == null || value.length() <= 1) {
				return value;
			}
			if (value.length() == 2) {
				return value.substring(0, 1) + "*";
			}
			StringBuilder sb = new StringBuilder();
			sb.append(value.substring(0, 1));
			for (int i = 1; i < value.length() - 1; i++) {
				sb.append("*");
			}
			sb.append(value.substring(value.length() - 1));
			return sb.toString();
		}
	};
	
	public static final Map<String, Desensitizer> BUILTIN_DESENSITIZERS;
	static {
		BUILTIN_DESENSITIZERS = new LinkedHashMap<>();
		BUILTIN_DESENSITIZERS.put("PHONE", PHONE);
		BUILTIN_DESENSITIZERS.put("EMAIL", EMAIL);
		BUILTIN_DESENSITIZERS.put("ID_CARD", ID_CARD);
		BUILTIN_DESENSITIZERS.put("TOKEN", TOKEN);
		BUILTIN_DESENSITIZERS.put("BANK_CARD", BANK_CARD);
		BUILTIN_DESENSITIZERS.put("NAME", NAME);
	}
	
	private static Map<String, Map<String, Desensitizer>> DESENSITIZATION_MAP = new LinkedHashMap<>();
	
	public static void addDesensitization(String table, String column, Desensitizer desensitizer) {
		if (table == null || table.isEmpty() || column == null || column.isEmpty() || desensitizer == null) {
			throw new IllegalArgumentException("table, column and desensitizer cannot be null or empty");
		}
		Map<String, Desensitizer> columnMap = DESENSITIZATION_MAP.get(table);
		if (columnMap == null) {
			columnMap = new LinkedHashMap<>();
			DESENSITIZATION_MAP.put(table, columnMap);
		}
		columnMap.put(column, desensitizer);
	}
	
	public static void addDesensitization(String table, String column, String desensitizerType) {
		if (table == null || table.isEmpty() || column == null || column.isEmpty() || desensitizerType == null || desensitizerType.isEmpty()) {
			throw new IllegalArgumentException("table, column and desensitizerType cannot be null or empty");
		}
		Desensitizer desensitizer = BUILTIN_DESENSITIZERS.get(desensitizerType.toUpperCase());
		if (desensitizer == null) {
			throw new IllegalArgumentException("Invalid desensitizer type: " + desensitizerType 
					+ ". Valid types: " + BUILTIN_DESENSITIZERS.keySet());
		}
		addDesensitization(table, column, desensitizer);
	}
	
	public static void removeDesensitization(String table) {
		if (table != null) {
			DESENSITIZATION_MAP.remove(table);
		}
	}
	
	public static void removeDesensitization(String table, String column) {
		if (table == null || column == null) {
			return;
		}
		Map<String, Desensitizer> columnMap = DESENSITIZATION_MAP.get(table);
		if (columnMap != null) {
			columnMap.remove(column);
		}
	}
	
	public static void clearDesensitization() {
		DESENSITIZATION_MAP.clear();
	}
	
	public static Map<String, Map<String, Desensitizer>> getDesensitizationMap() {
		return DESENSITIZATION_MAP;
	}
	
	public static boolean hasDesensitizationRules() {
		return DESENSITIZATION_MAP != null && !DESENSITIZATION_MAP.isEmpty();
	}
	
	public static Map<String, Desensitizer> getDesensitizersForTable(String table) {
		if (table == null) {
			return null;
		}
		return DESENSITIZATION_MAP.get(table);
	}
	
	private final String name;
	
	public Desensitizer(String name) {
		this.name = name;
	}
	
	public String getName() {
		return name;
	}
	
	public String desensitize(String value) {
		return value;
	}
	
	public static <T, M extends Map<String, Object>, L extends List<Object>> Map<String, String> parseColumnAliasMap(
			SQLConfig<T, M, L> config) {
		Map<String, String> aliasToColumn = new LinkedHashMap<>();
		
		if (config == null) {
			return aliasToColumn;
		}
		
		List<String> columns = config.getColumn();
		if (columns == null || columns.isEmpty()) {
			return aliasToColumn;
		}
		
		for (String colExpr : columns) {
			if (colExpr == null || colExpr.isEmpty()) {
				continue;
			}
			
			ColumnAlias ca = parseColumnExpression(colExpr);
			if (ca != null) {
				if (ca.alias != null && !ca.alias.equals(ca.column)) {
					aliasToColumn.put(ca.alias, ca.column);
				}
			}
		}
		
		return aliasToColumn;
	}
	
	private static ColumnAlias parseColumnExpression(String expr) {
		if (expr == null || expr.isEmpty()) {
			return null;
		}
		
		int lastColon = findLastAliasSeparator(expr);
		
		if (lastColon < 0) {
			String column = extractColumnName(expr);
			return column != null ? new ColumnAlias(column, null) : null;
		}
		
		String leftPart = expr.substring(0, lastColon);
		String alias = expr.substring(lastColon + 1);
		
		if (alias == null || alias.isEmpty() || !StringUtil.isName(alias)) {
			String column = extractColumnName(expr);
			return column != null ? new ColumnAlias(column, null) : null;
		}
		
		String column = extractColumnName(leftPart);
		if (column == null) {
			column = alias;
		}
		
		return new ColumnAlias(column, alias);
	}
	
	private static int findLastAliasSeparator(String expr) {
		int parenCount = 0;
		for (int i = expr.length() - 1; i >= 0; i--) {
			char c = expr.charAt(i);
			if (c == ')') {
				parenCount++;
			} else if (c == '(') {
				parenCount--;
			} else if (c == ':' && parenCount == 0) {
				return i;
			}
		}
		return -1;
	}
	
	private static String extractColumnName(String expr) {
		if (expr == null || expr.isEmpty()) {
			return null;
		}
		
		expr = expr.trim();
		
		int parenStart = expr.indexOf('(');
		if (parenStart < 0) {
			return StringUtil.isName(expr) ? expr : null;
		}
		
		int parenEnd = expr.lastIndexOf(')');
		if (parenEnd <= parenStart) {
			return StringUtil.isName(expr) ? expr : null;
		}
		
		String funcName = expr.substring(0, parenStart).trim();
		if (!StringUtil.isName(funcName)) {
			return null;
		}
		
		String args = expr.substring(parenStart + 1, parenEnd).trim();
		return findFirstColumnName(args);
	}
	
	private static String findFirstColumnName(String args) {
		if (args == null || args.isEmpty()) {
			return null;
		}
		
		int parenCount = 0;
		StringBuilder current = new StringBuilder();
		
		for (int i = 0; i < args.length(); i++) {
			char c = args.charAt(i);
			
			if (c == '(') {
				parenCount++;
				current.append(c);
			} else if (c == ')') {
				parenCount--;
				current.append(c);
			} else if (c == ',' && parenCount == 0) {
				break;
			} else {
				current.append(c);
			}
		}
		
		String result = current.toString().trim();
		
		if (result.isEmpty()) {
			return null;
		}
		
		if (result.startsWith("'") || result.startsWith("\"")) {
			return null;
		}
		
		int dotIndex = result.indexOf('.');
		if (dotIndex > 0 && dotIndex < result.length() - 1) {
			String afterDot = result.substring(dotIndex + 1).trim();
			if (StringUtil.isName(afterDot)) {
				return afterDot;
			}
		}
		
		return StringUtil.isName(result) ? result : null;
	}
	
	private static class ColumnAlias {
		final String column;
		final String alias;
		
		ColumnAlias(String column, String alias) {
			this.column = column;
			this.alias = alias;
		}
	}
	
	@SuppressWarnings("unchecked")
	public static <M extends Map<String, Object>, L extends List<Object>> void desensitizeObject(
			M obj, String table, Map<String, String> aliasToColumn) {
		if (obj == null || table == null || !hasDesensitizationRules()) {
			return;
		}
		
		Map<String, Desensitizer> desensitizers = getDesensitizersForTable(table);
		if (desensitizers == null || desensitizers.isEmpty()) {
			return;
		}
		
		for (Map.Entry<String, Desensitizer> entry : desensitizers.entrySet()) {
			String column = entry.getKey();
			Desensitizer desensitizer = entry.getValue();
			
			Object value = obj.get(column);
			if (value instanceof String) {
				obj.put(column, desensitizer.desensitize((String) value));
			}
			
			if (aliasToColumn != null && !aliasToColumn.isEmpty()) {
				for (Map.Entry<String, String> aliasEntry : aliasToColumn.entrySet()) {
					String alias = aliasEntry.getKey();
					String mappedColumn = aliasEntry.getValue();
					
					if (column.equals(mappedColumn)) {
						Object aliasValue = obj.get(alias);
						if (aliasValue instanceof String) {
							obj.put(alias, desensitizer.desensitize((String) aliasValue));
						}
					}
				}
			}
		}
		
		for (Map.Entry<String, Object> entry : new LinkedHashMap<>(obj).entrySet()) {
			String key = entry.getKey();
			Object value = entry.getValue();
			
			if (value == null) {
				continue;
			}
			
			if (value instanceof Map) {
				String nestedTable = extractTableName(key);
				desensitizeObject((M) value, nestedTable, null);
			} else if (value instanceof List) {
				String nestedTable = extractTableName(key);
				desensitizeList((L) value, nestedTable, null);
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	public static <M extends Map<String, Object>> void desensitizeList(
			List<?> list, String table, Map<String, String> aliasToColumn) {
		if (list == null || list.isEmpty() || table == null || !hasDesensitizationRules()) {
			return;
		}
		
		for (Object item : list) {
			if (item instanceof Map) {
				desensitizeObject((M) item, table, aliasToColumn);
			}
		}
	}
	
	private static String extractTableName(String key) {
		if (key == null) {
			return null;
		}
		
		String tableKey = key;
		
		if (tableKey.endsWith("[]")) {
			tableKey = tableKey.substring(0, tableKey.length() - 2);
		}
		if (tableKey.endsWith("List")) {
			tableKey = tableKey.substring(0, tableKey.length() - 4);
		}
		
		apijson.orm.Entry<String, String> entry = Pair.parseEntry(tableKey, true);
		return entry.getKey();
	}
}
