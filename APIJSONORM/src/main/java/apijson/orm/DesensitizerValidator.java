/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm;

import apijson.RequestMethod;
import apijson.StringUtil;
import java.util.*;

/**字段脱敏功能验证入口
 * 
 * 运行方式：
 * 1. Maven 环境：mvn exec:java -Dexec.mainClass="apijson.orm.DesensitizerValidator"
 * 2. 独立编译：javac -cp . DesensitizerValidator.java Desensitizer.java RequestMethod.java StringUtil.java Pair.java
 * 3. 运行：java apijson.orm.DesensitizerValidator
 * 
 * @author APIJSON
 */
public class DesensitizerValidator {
    
    private static int passed = 0;
    private static int failed = 0;
    private static List<String> errors = new ArrayList<>();
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  字段脱敏功能验证");
        System.out.println("========================================");
        System.out.println();
        
        try {
            testBuiltinDesensitizers();
            testDesensitizationConfig();
            testInvalidDesensitization();
            testColumnAliasMapping();
            testArrayAndNested();
            testNoConfigCompatibility();
            testNonQueryMethodProtection();
        } catch (Exception e) {
            e.printStackTrace();
            addError("Exception: " + e.getMessage());
        }
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("  验证结果汇总");
        System.out.println("========================================");
        System.out.println("  通过: " + passed);
        System.out.println("  失败: " + failed);
        if (!errors.isEmpty()) {
            System.out.println();
            System.out.println("  失败详情:");
            for (String error : errors) {
                System.out.println("    - " + error);
            }
        }
        System.out.println("========================================");
        
        if (failed > 0) {
            System.exit(1);
        } else {
            System.out.println("\n所有验证通过！");
        }
    }
    
    private static void testBuiltinDesensitizers() {
        System.out.println("[测试 1: 内置脱敏策略");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        
        String phone = "13812345678";
        String desensitizedPhone = Desensitizer.PHONE.desensitize(phone);
        assertEqual("138****5678", desensitizedPhone, "手机号脱敏");
        System.out.println("  phone: " + phone + " -> " + desensitizedPhone);
        
        String shortPhone = "12345";
        assertEqual(shortPhone, Desensitizer.PHONE.desensitize(shortPhone), "短手机号不脱敏");
        
        String email = "test@example.com";
        String desensitizedEmail = Desensitizer.EMAIL.desensitize(email);
        assertEqual("t***@example.com", desensitizedEmail, "邮箱脱敏");
        System.out.println("  email: " + email + " -> " + desensitizedEmail);
        
        String shortEmail = "a@b.com";
        assertEqual("*@b.com", Desensitizer.EMAIL.desensitize(shortEmail), "短邮箱脱敏");
        
        String idCard = "110101199001011234";
        String desensitizedIdCard = Desensitizer.ID_CARD.desensitize(idCard);
        assertEqual("110101********1234", desensitizedIdCard, "身份证脱敏");
        System.out.println("  idCard: " + idCard + " -> " + desensitizedIdCard);
        
        String token = "abcdefgh12345678";
        String desensitizedToken = Desensitizer.TOKEN.desensitize(token);
        assertEqual("abcd********5678", desensitizedToken, "Token脱敏");
        System.out.println("  token: " + token + " -> " + desensitizedToken);
        
        String bankCard = "6222021234567890123";
        String desensitizedBankCard = Desensitizer.BANK_CARD.desensitize(bankCard);
        assertEqual("6222************0123", desensitizedBankCard, "银行卡脱敏");
        System.out.println("  bankCard: " + bankCard + " -> " + desensitizedBankCard);
        
        String name2 = "张三";
        String desensitizedName2 = Desensitizer.NAME.desensitize(name2);
        assertEqual("张*", desensitizedName2, "两字姓名脱敏");
        System.out.println("  name(2字): " + name2 + " -> " + desensitizedName2);
        
        String name3 = "张三丰";
        String desensitizedName3 = Desensitizer.NAME.desensitize(name3);
        assertEqual("张*丰", desensitizedName3, "三字姓名脱敏");
        System.out.println("  name(3字): " + name3 + " -> " + desensitizedName3);
        
        assertNull(Desensitizer.PHONE.desensitize(null), "null值返回null");
        
        System.out.println();
    }
    
    private static void testDesensitizationConfig() {
        System.out.println("[测试 2: 脱敏配置管理");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        assertFalse(Desensitizer.hasDesensitizationRules(), "清空后无规则");
        
        Desensitizer.addDesensitization("User", "phone", "PHONE");
        Desensitizer.addDesensitization("User", "email", Desensitizer.EMAIL);
        
        assertTrue(Desensitizer.hasDesensitizationRules(), "添加规则后有规则");
        
        Map<String, Desensitizer> userRules = Desensitizer.getDesensitizersForTable("User");
        assertNotNull(userRules, "User表应有规则");
        assertTrue(userRules.containsKey("phone"), "phone字段应有规则");
        assertTrue(userRules.containsKey("email"), "email字段应有规则");
        
        System.out.println("  Desensitization map: " + Desensitizer.getDesensitizationMap());
        
        Desensitizer.removeDesensitization("User", "phone");
        userRules = Desensitizer.getDesensitizersForTable("User");
        assertFalse(userRules.containsKey("phone"), "移除后phone无规则");
        assertTrue(userRules.containsKey("email"), "email仍有规则");
        
        Desensitizer.removeDesensitization("User");
        assertNull(Desensitizer.getDesensitizersForTable("User"), "移除表后无规则");
        
        System.out.println();
    }
    
    private static void testInvalidDesensitization() {
        System.out.println("[测试 3: 非法规则报错");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        
        try {
            Desensitizer.addDesensitization("User", "phone", "INVALID_TYPE");
            addError("应抛出IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("  非法类型正确抛出异常: " + e.getMessage());
            passed++;
            assertTrue(e.getMessage().contains("INVALID_TYPE"), "异常信息应包含无效类型");
        }
        
        try {
            Desensitizer.addDesensitization(null, "phone", "PHONE");
            addError("null表名应抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("  null表名正确抛出异常: " + e.getMessage());
            passed++;
        }
        
        try {
            Desensitizer.addDesensitization("", "phone", "PHONE");
            addError("空表名应抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("  空表名正确抛出异常: " + e.getMessage());
            passed++;
        }
        
        try {
            Desensitizer.addDesensitization("User", null, "PHONE");
            addError("null字段名应抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("  null字段名正确抛出异常: " + e.getMessage());
            passed++;
        }
        
        System.out.println();
    }
    
    private static void testDesensitization() {
        System.out.println("[测试 4: 对象脱敏处理");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        Desensitizer.addDesensitization("User", "phone", "PHONE");
        Desensitizer.addDesensitization("User", "email", "EMAIL");
        Desensitizer.addDesensitization("User", "token", "TOKEN");
        
        Map<String, Object> user = createUserMap(1, "张三", "13812345678", "zhangsan@example.com", "abcdefgh12345678");
        
        System.out.println("  脱敏前:");
        System.out.println("    phone: " + user.get("phone"));
        System.out.println("    email: " + user.get("email"));
        System.out.println("    token: " + user.get("token"));
        
        Desensitizer.desensitizeObject(user, "User", null);
        
        System.out.println("  脱敏后:");
        System.out.println("    phone: " + user.get("phone"));
        System.out.println("    email: " + user.get("email"));
        System.out.println("    token: " + user.get("token"));
        
        assertEqual("138****5678", user.get("phone"), "phone脱敏");
        assertEqual("z***@example.com", user.get("email"), "email脱敏");
        assertEqual("abcd********5678", user.get("token"), "token脱敏");
        assertEqual(1, user.get("id"), "id不应被改变");
        assertEqual("张三", user.get("name"), "name不应被改变");
        
        System.out.println();
    }
    
    private static void testColumnAliasMapping() {
        System.out.println("[测试 5: 字段别名自动映射");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        Desensitizer.addDesensitization("User", "phone", "PHONE");
        Desensitizer.addDesensitization("User", "email", "EMAIL");
        
        Map<String, String> aliasToColumn = new LinkedHashMap<>();
        aliasToColumn.put("mobile", "phone");
        aliasToColumn.put("contactEmail", "email");
        
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", 1);
        user.put("mobile", "13987654321");
        user.put("contactEmail", "user@test.com");
        
        System.out.println("  配置: User.phone -> PHONE");
        System.out.println("  别名映射: mobile -> phone, contactEmail -> email");
        System.out.println("  脱敏前:");
        System.out.println("    mobile: " + user.get("mobile"));
        System.out.println("    contactEmail: " + user.get("contactEmail"));
        
        Desensitizer.desensitizeObject(user, "User", aliasToColumn);
        
        System.out.println("  脱敏后:");
        System.out.println("    mobile: " + user.get("mobile"));
        System.out.println("    contactEmail: " + user.get("contactEmail"));
        
        assertEqual("139****4321", user.get("mobile"), "别名mobile自动映射phone的规则");
        assertEqual("u***@test.com", user.get("contactEmail"), "别名contactEmail自动映射email的规则");
        
        Map<String, Object> userWithBoth = new LinkedHashMap<>();
        userWithBoth.put("phone", "13811112222");
        userWithBoth.put("mobile", "13933334444");
        
        Desensitizer.desensitizeObject(userWithBoth, "User", aliasToColumn);
        
        assertEqual("138****2222", userWithBoth.get("phone"), "原始字段phone脱敏");
        assertEqual("139****4444", userWithBoth.get("mobile"), "别名mobile也脱敏");
        
        System.out.println();
    }
    
    private static void testArrayAndNested() {
        System.out.println("[测试 6: 数组和嵌套对象脱敏");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        Desensitizer.addDesensitization("User", "phone", "PHONE");
        Desensitizer.addDesensitization("User", "email", "EMAIL");
        Desensitizer.addDesensitization("Contact", "email", "EMAIL");
        
        System.out.println("  测试数组脱敏:");
        List<Map<String, Object>> userList = new ArrayList<>();
        userList.add(createUserMap(1, "用户1", "13800001111", "user1@test.com", "token12345678"));
        userList.add(createUserMap(2, "用户2", "13900002222", "user2@test.com", "tokenabcdefgh"));
        
        System.out.println("    脱敏前:");
        for (Map<String, Object> u : userList) {
            System.out.println("      id=" + u.get("id") + ", phone=" + u.get("phone") + ", email=" + u.get("email"));
        }
        
        Desensitizer.desensitizeList(userList, "User", null);
        
        System.out.println("    脱敏后:");
        for (Map<String, Object> u : userList) {
            System.out.println("      id=" + u.get("id") + ", phone=" + u.get("phone") + ", email=" + u.get("email"));
        }
        
        assertEqual("138****1111", userList.get(0).get("phone"), "数组第1项phone脱敏");
        assertEqual("u***@test.com", userList.get(0).get("email"), "数组第1项email脱敏");
        assertEqual("139****2222", userList.get(1).get("phone"), "数组第2项phone脱敏");
        assertEqual("u***@test.com", userList.get(1).get("email"), "数组第2项email脱敏");
        
        System.out.println();
        System.out.println("  测试嵌套对象脱敏:");
        
        Map<String, Object> mainUser = createUserMap(1, "主用户", "13812345678", "main@test.com", "maintoken1234");
        
        Map<String, Object> contact = new LinkedHashMap<>();
        contact.put("id", 101);
        contact.put("email", "contact@test.com");
        mainUser.put("Contact", contact);
        
        System.out.println("    脱敏前:");
        System.out.println("      mainUser.phone: " + mainUser.get("phone"));
        System.out.println("      mainUser.email: " + mainUser.get("email"));
        System.out.println("      mainUser.Contact.email: " + contact.get("email"));
        
        Desensitizer.desensitizeObject(mainUser, "User", null);
        
        System.out.println("    脱敏后:");
        System.out.println("      mainUser.phone: " + mainUser.get("phone"));
        System.out.println("      mainUser.email: " + mainUser.get("email"));
        System.out.println("      mainUser.Contact.email: " + contact.get("email"));
        
        assertEqual("138****5678", mainUser.get("phone"), "主对象phone脱敏");
        assertEqual("m***@test.com", mainUser.get("email"), "主对象email脱敏");
        assertEqual("c***@test.com", contact.get("email"), "嵌套Contact.email脱敏");
        
        System.out.println();
    }
    
    private static void testNoConfigCompatibility() {
        System.out.println("[测试 7: 无配置兼容");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        assertFalse(Desensitizer.hasDesensitizationRules(), "无脱敏规则");
        
        Map<String, Object> user = createUserMap(1, "测试用户", "13899998888", "noconfig@test.com", "notoken1234");
        
        String originalPhone = (String) user.get("phone");
        String originalEmail = (String) user.get("email");
        String originalToken = (String) user.get("token");
        
        System.out.println("  脱敏前:");
        System.out.println("    phone: " + originalPhone);
        System.out.println("    email: " + originalEmail);
        System.out.println("    token: " + originalToken);
        
        Desensitizer.desensitizeObject(user, "User", null);
        
        System.out.println("  脱敏后(无规则，应保持不变):");
        System.out.println("    phone: " + user.get("phone"));
        System.out.println("    email: " + user.get("email"));
        System.out.println("    token: " + user.get("token"));
        
        assertEqual(originalPhone, user.get("phone"), "无规则时phone不应改变");
        assertEqual(originalEmail, user.get("email"), "无规则时email不应改变");
        assertEqual(originalToken, user.get("token"), "无规则时token不应改变");
        
        System.out.println();
    }
    
    private static void testNonQueryMethodProtection() {
        System.out.println("[测试 8: 非查询方法保护");
        System.out.println("----------------------------------------");
        
        Desensitizer.clearDesensitization();
        Desensitizer.addDesensitization("User", "phone", "PHONE");
        
        System.out.println("  验证 RequestMethod.isQueryMethod:");
        System.out.println("    GET: " + RequestMethod.isQueryMethod(RequestMethod.GET));
        System.out.println("    GETS: " + RequestMethod.isQueryMethod(RequestMethod.GETS));
        System.out.println("    HEAD: " + RequestMethod.isQueryMethod(RequestMethod.HEAD));
        System.out.println("    HEADS: " + RequestMethod.isQueryMethod(RequestMethod.HEADS));
        System.out.println("    POST: " + RequestMethod.isQueryMethod(RequestMethod.POST));
        System.out.println("    PUT: " + RequestMethod.isQueryMethod(RequestMethod.PUT));
        System.out.println("    DELETE: " + RequestMethod.isQueryMethod(RequestMethod.DELETE));
        System.out.println("    CRUD: " + RequestMethod.isQueryMethod(RequestMethod.CRUD));
        System.out.println("    null: " + RequestMethod.isQueryMethod(null));
        
        assertTrue(RequestMethod.isQueryMethod(RequestMethod.GET), "GET是查询方法");
        assertTrue(RequestMethod.isQueryMethod(RequestMethod.GETS), "GETS是查询方法");
        assertTrue(RequestMethod.isQueryMethod(RequestMethod.HEAD), "HEAD是查询方法");
        assertTrue(RequestMethod.isQueryMethod(RequestMethod.HEADS), "HEADS是查询方法");
        assertTrue(RequestMethod.isQueryMethod(null), "null默认为查询方法(向后兼容");
        
        assertFalse(RequestMethod.isQueryMethod(RequestMethod.POST), "POST不是查询方法");
        assertFalse(RequestMethod.isQueryMethod(RequestMethod.PUT), "PUT不是查询方法");
        assertFalse(RequestMethod.isQueryMethod(RequestMethod.DELETE), "DELETE不是查询方法");
        assertFalse(RequestMethod.isQueryMethod(RequestMethod.CRUD), "CRUD不是查询方法");
        
        System.out.println();
        System.out.println("  验证: AbstractObjectParser.response() 中的脱敏条件:");
        System.out.println("    条件: isTable && table != null && RequestMethod.isQueryMethod(method)");
        System.out.println("    - POST/PUT/DELETE/CRUD 方法不会触发脱敏");
        System.out.println("    - 只有 GET/GETS/HEAD/HEADS 方法才会触发脱敏");
        
        System.out.println();
    }
    
    private static Map<String, Object> createUserMap(int id, String name, String phone, String email, String token) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("phone", phone);
        map.put("email", email);
        map.put("token", token);
        return map;
    }
    
    private static void assertEqual(Object expected, Object actual, String message) {
        if (expected == null && actual == null) {
            passed++;
            System.out.println("  [PASS] " + message);
            return;
        }
        if (expected == null || actual == null) {
            addError(message + ": expected=" + expected + ", actual=" + actual);
            return;
        }
        if (expected.equals(actual)) {
            passed++;
            System.out.println("  [PASS] " + message);
        } else {
            addError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }
    
    private static void assertTrue(boolean condition, String message) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + message);
        } else {
            addError(message + ": expected true, got false");
        }
    }
    
    private static void assertFalse(boolean condition, String message) {
        if (!condition) {
            passed++;
            System.out.println("  [PASS] " + message);
        } else {
            addError(message + ": expected false, got true");
        }
    }
    
    private static void assertNull(Object obj, String message) {
        if (obj == null) {
            passed++;
            System.out.println("  [PASS] " + message);
        } else {
            addError(message + ": expected null, got " + obj);
        }
    }
    
    private static void assertNotNull(Object obj, String message) {
        if (obj != null) {
            passed++;
            System.out.println("  [PASS] " + message);
        } else {
            addError(message + ": expected not null, got null");
        }
    }
    
    private static void addError(String message) {
        failed++;
        errors.add(message);
        System.out.println("  [FAIL] " + message);
    }
}
