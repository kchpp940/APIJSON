/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test.fake;

import apijson.orm.Visitor;

import java.util.ArrayList;
import java.util.List;

public class FakeVisitor implements Visitor<Long> {

    private Long id;
    private String role;
    private List<Long> contactIdList;

    public FakeVisitor() {
        this(82001L, "LOGIN");
    }

    public FakeVisitor(Long id, String role) {
        this.id = id;
        this.role = role;
        this.contactIdList = new ArrayList<>();
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public List<Long> getContactIdList() {
        return contactIdList;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setContactIdList(List<Long> contactIdList) {
        this.contactIdList = contactIdList;
    }
}
