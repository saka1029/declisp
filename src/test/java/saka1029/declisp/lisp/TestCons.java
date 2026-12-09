package saka1029.declisp.lisp;

import static org.junit.Assert.*;
import static saka1029.declisp.lisp.DecLisp.*;

import java.util.NoSuchElementException;

import static saka1029.declisp.lisp.Common.*;

import org.junit.Test;

public class TestCons {

    @Test
    public void testCons() {
        assertEquals("(1)", cons(dec(1), Nil.NIL).toString());
        assertEquals("(1 2)", cons(dec(1), cons(dec(2), Nil.NIL)).toString());
        assertEquals("(1 . 2)", cons(dec(1), dec(2)).toString());
        var iter = read("(1 2)").iterator();
        assertTrue(iter.hasNext()); assertEquals(dec(1), iter.next());
        assertTrue(iter.hasNext()); assertEquals(dec(2), iter.next());
        assertFalse(iter.hasNext());
        try {
            iter.next();
            fail();
        } catch (NoSuchElementException x) {
            assertEquals(null, x.getMessage());
        }
    }

    @Test 
    public void testEval() {
        Env env = defaultEnv();
        env.define(sym("a"), Nil.NIL);
        try {
            eval(env, "(car (a 1))");
            fail();
        } catch (DecLispException x) {
            assertEquals("cannot apply '()' to '(1)'", x.getMessage());
        }
    }

    @Test
    public void testEvalNameSpace() {
        Env env = defaultEnv();
        Env nameSpace = new Env(env);
        nameSpace.define(sym("+"), eval(env,"(lambda (a b) (+ (* 10 a) b))"));
        nameSpace.define(sym("variable"), dec(3));
        env.define(sym("nameSpace"), nameSpace);
        assertEquals(dec(3), eval(env, "(nameSpace . variable)"));
        assertEquals(dec(12), eval(env, "(nameSpace + 1 2)"));
        // 先頭のnameSpaceは次のsetを検索するためだけに使用するので、
        // 変数varはスコープ外になる。
        try {
            assertEquals(dec(12), eval(env, "(nameSpace set variable 100)"));
            fail();
        } catch (DecLispException x) {
            assertEquals("Env.set(): symbol 'variable' not found", x.getMessage());
        }
        assertEquals("(closure (a b) (+ (* 10 a) b))", eval(env, "(nameSpace . +)").toString());
    }

}
