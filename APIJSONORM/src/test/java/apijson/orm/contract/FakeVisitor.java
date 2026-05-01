/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.List;

import apijson.orm.Visitor;

/**
 * FakeVisitor - 模拟访问者（用户身份）
 * 用于验证登录和角色校验
 */
public class FakeVisitor<T> implements Visitor<T> {

    private final T id;
    private final List<T> contactIdList;
    private final boolean isLoggedIn;

    public FakeVisitor(T id) {
        this(id, null, id != null);
    }

    public FakeVisitor(T id, List<T> contactIdList) {
        this(id, contactIdList, id != null);
    }

    public FakeVisitor(T id, List<T> contactIdList, boolean isLoggedIn) {
        this.id = id;
        this.contactIdList = contactIdList;
        this.isLoggedIn = isLoggedIn;
    }

    @Override
    public T getId() {
        CallRecorder.getInstance().record("Visitor.getId", id);
        return id;
    }

    @Override
    public List<T> getContactIdList() {
        CallRecorder.getInstance().record("Visitor.getContactIdList", contactIdList);
        return contactIdList;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public static <T> FakeVisitor<T> loggedIn(T id) {
        return new FakeVisitor<>(id);
    }

    public static <T> FakeVisitor<T> loggedOut() {
        return new FakeVisitor<>(null, null, false);
    }

    public static <T> FakeVisitor<T> withContacts(T id, List<T> contactIdList) {
        return new FakeVisitor<>(id, contactIdList);
    }
}
