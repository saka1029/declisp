package saka1029.declisp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import static saka1029.declisp.Common.*;

public class TestStr {

    @Test
    public void testEquals() {
        assertEquals(str("abc"), str("abc"));
        assertNotEquals(str("abc"), str("abx"));
        assertNotEquals("abc", str("abc"));
        assertNotEquals(str("abc"), "abc");
    }

    @Test
    public void testHashCode() {
        assertEquals(str("abc").hashCode(), str("abc").hashCode());
        assertNotEquals(str("abc").hashCode(), str("abx").hashCode());
    }

}
