/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import apijson.orm.Entry;
import apijson.orm.Pair;
import org.junit.Test;

import static org.junit.Assert.*;

public class PairTest {

    @Test
    public void testParseEntry_TableAlias() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("User:owner", true);
        assertEquals("User", entry.getKey());
        assertEquals("owner", entry.getValue());

        entry = Pair.parseEntry("Moment:moment", true);
        assertEquals("Moment", entry.getKey());
        assertEquals("moment", entry.getValue());

        entry = Pair.parseEntry("Comment:comment", true);
        assertEquals("Comment", entry.getKey());
        assertEquals("comment", entry.getValue());
    }

    @Test
    public void testParseEntry_TableWithoutAlias() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("User", true);
        assertEquals("User", entry.getKey());
        assertNull(entry.getValue());

        entry = Pair.parseEntry("Moment", true);
        assertEquals("Moment", entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    public void testParseEntry_ColumnAlias() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("phone:mobile", false);
        assertEquals("phone", entry.getKey());
        assertEquals("mobile", entry.getValue());

        entry = Pair.parseEntry("userId:creatorId", false);
        assertEquals("userId", entry.getKey());
        assertEquals("creatorId", entry.getValue());

        entry = Pair.parseEntry("createTime:ct", false);
        assertEquals("createTime", entry.getKey());
        assertEquals("ct", entry.getValue());
    }

    @Test
    public void testParseEntry_ColumnWithoutAlias() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("phone", false);
        assertNull(entry.getKey());
        assertEquals("phone", entry.getValue());

        entry = Pair.parseEntry("userId", false);
        assertNull(entry.getKey());
        assertEquals("userId", entry.getValue());
    }

    @Test
    public void testParseEntry_EmptyString() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("", true);
        assertNull(entry.getKey());
        assertNull(entry.getValue());

        entry = Pair.parseEntry("", false);
        assertNull(entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    public void testParseEntry_Null() {
        Entry<String, String> entry;

        entry = Pair.parseEntry(null, true);
        assertNull(entry.getKey());
        assertNull(entry.getValue());

        entry = Pair.parseEntry(null, false);
        assertNull(entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    public void testParseEntry_WithDefaultValue() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("User", true, "defaultAlias");
        assertEquals("User", entry.getKey());
        assertEquals("defaultAlias", entry.getValue());

        entry = Pair.parseEntry("phone", false, "defaultKey");
        assertEquals("defaultKey", entry.getKey());
        assertEquals("phone", entry.getValue());
    }

    @Test
    public void testParseEntry_MultipleColons() {
        Entry<String, String> entry;

        entry = Pair.parseEntry("a:b:c", true);
        assertEquals("a", entry.getKey());
        assertEquals("b:c", entry.getValue());

        entry = Pair.parseEntry("a:b:c", false);
        assertEquals("a", entry.getKey());
        assertEquals("b:c", entry.getValue());
    }

    @Test
    public void testParseEntry_OnlyColon() {
        Entry<String, String> entry;

        entry = Pair.parseEntry(":", true);
        assertEquals("", entry.getKey());
        assertEquals("", entry.getValue());

        entry = Pair.parseEntry(":", false);
        assertEquals("", entry.getKey());
        assertEquals("", entry.getValue());
    }

    @Test
    public void testIsCorrect() {
        Entry<String, String> entry;

        entry = new Entry<>("key", "value");
        assertTrue(Pair.isCorrect(entry));

        entry = new Entry<>("", "value");
        assertTrue(Pair.isCorrect(entry));

        entry = new Entry<>("key", "");
        assertFalse(Pair.isCorrect(entry));

        entry = new Entry<>("key", null);
        assertFalse(Pair.isCorrect(entry));

        entry = new Entry<>(null, "value");
        assertTrue(Pair.isCorrect(entry));

        assertFalse(Pair.isCorrect(null));
    }

    @Test
    public void testToPairString() {
        assertEquals("String:hello", Pair.toPairString(String.class, "hello"));
        assertEquals("int:123", Pair.toPairString(int.class, 123));
        assertEquals("Integer:456", Pair.toPairString(Integer.class, 456));
        assertEquals("Object:test", Pair.toPairString(Object.class, "test"));
    }

    @Test
    public void testIsEmpty() {
        Pair pair;

        pair = new Pair();
        pair.setKey(null);
        pair.setValue(null);
        assertTrue(pair.isEmpty(true));
        assertTrue(pair.isEmpty(false));

        pair.setKey("");
        pair.setValue("");
        assertTrue(pair.isEmpty(true));
        assertTrue(pair.isEmpty(false));

        pair.setKey("key");
        pair.setValue("");
        assertFalse(pair.isEmpty(true));
        assertFalse(pair.isEmpty(false));

        pair.setKey("");
        pair.setValue("value");
        assertFalse(pair.isEmpty(true));
        assertFalse(pair.isEmpty(false));

        pair.setKey("   ");
        pair.setValue("");
        assertFalse(pair.isEmpty(false));
        assertTrue(pair.isEmpty(true));
    }
}
