package saka1029.declisp.lisp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import static saka1029.declisp.lisp.Common.*;

public class TestStr {

    @Test
    public void testEquals() {
        assertEquals(str("abc"), str("abc"));
        assertNotEquals(str("abc"), str("abx"));
        assertNotEquals("abc", str("abc"));
        assertNotEquals(str("abc"), "abc");
    }

    @Test
    public void testString() {
        String s = "\"ab\\\\n\"";
        // System.out.println(s);
        assertEquals(s, read(s).toString());
    }

    @Test
    public void testString2() {
        String s = "\"ab\\nc\"";
        // System.out.println(s);
        // System.out.println(read(s).toString());
        // System.out.println(((Str)read(s)).toRawString());
        assertEquals(s, read(s).toString());
    }

    @Test
    public void testHashCode() {
        assertEquals(str("abc").hashCode(), str("abc").hashCode());
        assertNotEquals(str("abc").hashCode(), str("abx").hashCode());
    }
}
