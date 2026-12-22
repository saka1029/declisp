package saka1029.declisp.polynomial;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static saka1029.declisp.polynomial.Polynomials.*;

import java.util.Map;

public class TestPolynomials {

    @Test
    public void testPolException() {
        var ex = new RuntimeException();
        try {
            throw new PolException(ex);
        } catch (PolException x) {
            assertEquals(ex, x.getCause());
        }

    }

    @Test
    public void testVarToString() {
        assertEquals("var(x, 2)", var("x", 2).toString());
        assertEquals("var(x, 1)", var("x").toString());
    }

    @Test
    public void testVarToBinaryString() {
        assertEquals("x^2", var("x", 2).toBinaryString());
        assertEquals("x", var("x").toBinaryString());
    }

    @Test
    public void testVarToSuperBinaryString() {
        assertEquals("x²", var("x", 2).toSuperBinaryString());
        assertEquals("x", var("x").toSuperBinaryString());
    }

    @Test
    public void testValue() {
        Map<String, Rational> map = Map.of("x", rat(2), "y", rat(3));
        assertEquals(rat(13), pol("x^2+3y").value(map));
        assertEquals(rat(125), pow(pol("x+y"), 3).value(map));
        assertEquals(rat(-27), pow(pol("-3x+y"), 3).value(map));
    }

    @Test
    public void testVarEquals() {
        assertEquals(var("x", 1), var("x"));
        assertEquals(var("x", 2), var("x", 2));
        assertNotEquals(var("x"), "x");
        assertNotEquals(var("x"), var("x", 2));
        assertNotEquals(var("x"), var("y"));
    }

    @Test
    public void testVarHashCode() {
        assertEquals(var("x", 1).hashCode(), var("x").hashCode());
    }

    @Test
    public void testVar() {
        try {
            var("x", -1);
            fail();
        } catch (PolException e) {
            assertEquals("power must be > 0 but '-1'", e.getMessage());
        }
    }

    @Test
    public void testTermToString() {
        assertEquals("term(3, {})", term(3).toString());
        assertEquals("term(1, {x=1})", term(var("x")).toString());
        assertEquals("term(1/3, {x=1})", term(rat(1, 3), var("x")).toString());
        assertEquals("term(3, {x=1})", term(3, var("x")).toString());
        assertEquals("term(1, {x=2, y=3})", term(var("x", 2), var("y", 3)).toString());
        assertEquals("term(3, {x=2, y=3})", term(3, var("x", 2), var("y", 3)).toString());
    }

    @Test
    public void testTermToLispString() {
        assertEquals("3", term(3).toLispString());
        assertEquals("x", term(var("x")).toLispString());
        assertEquals("(* 1/3 x)", term(rat(1, 3), var("x")).toLispString());
        assertEquals("(* 3 x)", term(3, var("x")).toLispString());
        assertEquals("(^ x 3)", term(var("x", 3)).toLispString());
        assertEquals("(* -1 x)", term(-1, var("x")).toLispString());
        assertEquals("(* -1 (^ x 2))", term(-1, var("x", 2)).toLispString());
        assertEquals("(* 3 (^ x 3))", term(3, var("x", 3)).toLispString());
        assertEquals("(* (^ x 2) (^ y 3))", term(var("x", 2), var("y", 3)).toLispString());
        assertEquals("(* 3 (^ x 2) (^ y 3))", term(3, var("x", 2), var("y", 3)).toLispString());
    }

    @Test
    public void testTermToBinaryString() {
        assertEquals("+1", term().toBinaryString());
        assertEquals("+0", term(0).toBinaryString());
        assertEquals("+3", term(3).toBinaryString());
        assertEquals("+x", term(var("x")).toBinaryString());
        assertEquals("+1/2x", term(rat(2, 4), var("x")).toBinaryString());
        assertEquals("+3x", term(3, var("x")).toBinaryString());
        assertEquals("+x^2y^3", term(var("x", 2), var("y", 3)).toBinaryString());
        assertEquals("+3x^2y^3", term(3, var("x", 2), var("y", 3)).toBinaryString());
    }

    @Test
    public void testTermToSuperBinaryString() {
        assertEquals("+1", term().toSuperBinaryString());
        assertEquals("+0", term(0).toSuperBinaryString());
        assertEquals("+3", term(3).toSuperBinaryString());
        assertEquals("+x", term(var("x")).toSuperBinaryString());
        assertEquals("+3x", term(3, var("x")).toSuperBinaryString());
        assertEquals("+x²y³", term(var("x", 2), var("y", 3)).toSuperBinaryString());
        assertEquals("+3x²y³", term(3, var("x", 2), var("y", 3)).toSuperBinaryString());
    }

    @Test
    public void testTermEquals() {
        assertEquals(term(3), term(3));
        assertNotEquals(term(3), 3);
        assertNotEquals(term(var("x", 1)), term(var("y")));
        assertNotEquals(term(3), term(2));
    }

    @Test
    public void testTermHashCode() {
        assertEquals(term(3).hashCode(), term(3).hashCode());
        assertNotEquals(term(3).hashCode(), term(2).hashCode());
    }

    @Test
    public void testTermMult() {
        assertEquals(term(3, var("x", 2)), mult(term(var("x", 2)), term(3)));
        assertEquals(term(0), mult(term(var("x", 2)), term(0)));
        assertEquals(term(var("x", 2), var("y")), mult(term(var("x", 2)), term(var("y"))));
        assertEquals(term(var("x", 3)), mult(term(var("x", 2)), term(var("x"))));
        assertEquals(term(var("x", 3)), mult(term(var("x"), var("x")), term(var("x"))));
    }

    @Test
    public void testPolToString() {
        assertEquals("pol({})", pol().toString());
        assertEquals("pol({{}=3})", pol(term(3)).toString());
        assertEquals("pol({})", pol(term(3), term(-3)).toString());
        assertEquals("pol({{x=2}=1})", pol(term(var("x", 2))).toString());
        assertEquals("pol({{x=2}=3})", pol(term(3, var("x", 2))).toString());
        assertEquals("pol({{x=2, y=3}=9})", pol(term(9, var("x", 2), var("y", 3))).toString());
        assertEquals("pol({{x=2, y=3}=9, {}=8})", pol(term(9, var("x", 2), var("y", 3)), term(8)).toString());
    }

    @Test
    public void testPolToBinaryString() {
        assertEquals("", pol().toBinaryString());
        assertEquals("", pol(term(0)).toBinaryString());
        assertEquals("+3", pol(term(3)).toBinaryString());
        assertEquals("", pol(term(3), term(-3)).toBinaryString());
        assertEquals("+x^2", pol(term(var("x", 2))).toBinaryString());
        assertEquals("+3x^2", pol(term(3, var("x", 2))).toBinaryString());
        assertEquals("+9x^2y^3", pol(term(9, var("x", 2), var("y", 3))).toBinaryString());
        assertEquals("+9x^2y^3+8", pol(term(9, var("x", 2), var("y", 3)), term(8)).toBinaryString());
    }

    @Test
    public void testPolToSuperBinaryString() {
        assertEquals("", pol().toSuperBinaryString());
        assertEquals("", pol(term(0)).toSuperBinaryString());
        assertEquals("+3", pol(term(3)).toSuperBinaryString());
        assertEquals("+x", pol(term(var("x"))).toSuperBinaryString());
        assertEquals("-x", pol(term(-1, var("x"))).toSuperBinaryString());
        assertEquals("", pol(term(3), term(-3)).toSuperBinaryString());
        assertEquals("+x²", pol(term(var("x", 2))).toSuperBinaryString());
        assertEquals("+3x²", pol(term(3, var("x", 2))).toSuperBinaryString());
        assertEquals("+9x²y³", pol(term(9, var("x", 2), var("y", 3))).toSuperBinaryString());
        assertEquals("+9x²y³+8", pol(term(9, var("x", 2), var("y", 3)), term(8)).toSuperBinaryString());
    }

    @Test
    public void testPolToLispString() {
        assertEquals("0", pol().toLispString());
        assertEquals("0", pol(term(0)).toLispString());
        assertEquals("3", pol(term(3)).toLispString());
        assertEquals("x", pol(term(var("x"))).toLispString());
        assertEquals("(* -1 x)", pol(term(-1, var("x"))).toLispString());
        assertEquals("0", pol(term(3), term(-3)).toLispString());
        assertEquals("(^ x 2)", pol(term(var("x", 2))).toLispString());
        assertEquals("(* 3 (^ x 2))", pol(term(3, var("x", 2))).toLispString());
        assertEquals("(* 9 (^ x 2) (^ y 3))", pol(term(9, var("x", 2), var("y", 3))).toLispString());
        assertEquals("(+ (* 9 (^ x 2) (^ y 3)) 8)", pol(term(9, var("x", 2), var("y", 3)), term(8)).toLispString());
    }

    @Test
    public void testPolEquals() {
        assertEquals(pol(term(5)), pol(term(3), term(2)));
        assertNotEquals(pol(term(5)), 5);
        assertNotEquals(pol(term(5)), pol(term(3)));
    }

    @Test
    public void testPolHashCode() {
        assertEquals(pol(term(5)).hashCode(), pol(term(3), term(2)).hashCode());
    }

    @Test
    public void testPolMult() {
        Pol xp1 = pol(term(var("x")), term(1));
        assertEquals("pol({})", mult().toString());
        assertEquals("pol({{x=2}=1, {x=1}=2, {}=1})", mult(xp1, xp1).toString());
        // 和と差の積
        assertEquals("+x^2-y^2", mult(pol(term(var("x")), term(var("y"))), pol(term(var("x")), term(-1, var("y")))).toBinaryString());
        assertEquals(pol(term(var("x", 2)), term(2, var("x")), term(1)), mult(xp1, xp1));
        assertEquals("pol({{x=3}=1, {x=2}=3, {x=1}=3, {}=1})", mult(xp1, mult(xp1, xp1)).toString());
        assertEquals("pol({{x=4}=1, {x=3}=4, {x=2}=6, {x=1}=4, {}=1})", mult(mult(xp1, xp1), mult(xp1, xp1)).toString());
        assertEquals("pol({{x=4}=1, {x=3}=4, {x=2}=6, {x=1}=4, {}=1})", mult(xp1, xp1, xp1, xp1).toString());
    }

    @Test
    public void testPolPow() {
        Pol xp1 = pol(term(var("x")), term(1));
        assertEquals("pol({{}=1})", pow(xp1, 0).toString());
        assertEquals("+1", pow(xp1, 0).toBinaryString());
        assertEquals("pol({{x=1}=1, {}=1})", pow(xp1, 1).toString());
        assertEquals("+x+1", pow(xp1, 1).toBinaryString());
        assertEquals("pol({{x=2}=1, {x=1}=2, {}=1})", pow(xp1, 2).toString());
        assertEquals("+x^2+2x+1", pow(xp1, 2).toBinaryString());
        assertEquals(pol(term(var("x", 2)), term(2, var("x")), term(1)), pow(xp1, 2));
        assertEquals("pol({{x=3}=1, {x=2}=3, {x=1}=3, {}=1})", pow(xp1, 3).toString());
        assertEquals("+x^3+3x^2+3x+1", pow(xp1, 3).toBinaryString());
        assertEquals("pol({{x=4}=1, {x=3}=4, {x=2}=6, {x=1}=4, {}=1})", pow(xp1, 4).toString());
        assertEquals("+x^4+4x^3+6x^2+4x+1", pow(xp1, 4).toBinaryString());
        try {
            pow(xp1, -1);
            fail();
        } catch (PolException x) {
            assertEquals("power must be >= 0 but '-1'", x.getMessage());
        }
    }

    @Test
    public void testParser() {
        assertEquals(pol(term(-1L)), pol("-1"));
        assertEquals(pol(term(-3L, var("x"))), pol("-x * 3"));
        assertEquals(pol(term(-8L)), pol("-2^3"));
        assertEquals(pol(term(var("x", 2))), pol("x^2"));
        assertEquals(pol(term(-3L, var("x", 2))), pol("-3x^2"));
        assertEquals(pol(term(var("x", 2)), term(var("x")), term(1)), pol("x^2 + x + 1"));
        assertEquals(pol(term(2, var("x", 2), var("y", 3))), pol("2x^2y^3"));
        assertEquals(pol(term(-3L, var("x"))), pol("-x3"));
        assertEquals(pol(term(-3L, var("x")), term(-2L)), pol("-x3-2"));
        assertEquals(pol(term(-2L, var("x", 5))), pol("-x^3*2x^2"));
        assertEquals(pol(term(var("x"))), pol("+x"));
        assertEquals(pol(term(var("x"))), pol("+  x   "));
        assertEquals(pol(term(var("𩸽", 2))), pol("𩸽𩸽"));
        assertEquals(pol(term(var("x", 2)), term(-4L)), mult(pol("x+2"), pol("x-2")));
        assertEquals(pol(term(rat(1, 3), var("x"))), pol("1/3x"));
        assertEquals(pol(term(rat(2, 3), var("x")), term(rat(1, 2), var("y"))), pol("1/3x+2/4y+1/3x"));
        assertEquals(pol(term(rat(1, 2), var("y"))), pol("-1/3x+2/4y+1/3x"));
    }

    @Test
    public void testParserError() {
        try {
            pol("x ^ y");
            fail();
        } catch (PolException x) {
            assertEquals("digit expected after '^' but 'y'", x.getMessage());
        }
        try {
            pol("x + %");
            fail();
        } catch (PolException x) {
            assertEquals("unexpected char '%'", x.getMessage());
        }
       
        try {
            pol("x %");
            fail();
        } catch (PolException x) {
            assertEquals("extra string '%'", x.getMessage());
        }
    }

    @Test
    public void testLispPerserEat() {
        LispParser parser = new LispParser(" (  *  P )");
        assertFalse(parser.eat('(', '+'));
        assertTrue(parser.eat('(', '*'));
        assertTrue(parser.eat('P'));
        assertTrue(parser.eat(')'));
        assertEquals(-1, parser.ch);
    }

    @Test
    public void testLispPerser() {
        assertEquals(pol(term(-1L)), lispPol("-1"));
        assertEquals(pol(term(-3L, var("x"))), lispPol("(* -3 x)"));
        assertEquals(pol(term(-8L)), lispPol("(^ -2 3)"));
        assertEquals(pol(term(var("x", 2))), lispPol("(^ x 2)"));
        assertEquals(pol(term(-3L, var("x", 2))), lispPol("(* -3 (^ x 2))"));
        assertEquals(pol(term(var("x", 2)), term(var("x")), term(1)), lispPol("(+ (^ x 2) x 1)"));
        assertEquals(pol(term(2, var("x", 2), var("y", 3))), lispPol("(* 2 (^ x 2)(^ y 3))"));
        assertEquals(pol(term(-3L, var("x"))), lispPol("(* x -3)"));
        assertEquals(pol(term(-3L, var("x")), term(-2L)), lispPol("(+ (* -3 x) -2)"));
        assertEquals(pol(term(-2L, var("x", 5))), lispPol("(* -1 (^ x 3) 2 (^ x 2))"));
        assertEquals(pol(term(var("x"))), lispPol("(+ x)"));
        assertEquals(pol(term(var("x"))), lispPol("(+  x   )"));
        assertEquals(pol(term(var("𩸽", 2))), lispPol("(* 𩸽 𩸽)"));
        assertEquals(pol(term(var("x", 2)), term(-4L)), mult(lispPol("(+ x 2)"), lispPol("(+ x -2)")));
        assertEquals(pol(term(rat(1, 3), var("x"))), lispPol("(* 1/3 x)"));
        assertEquals(pol(term(rat(2, 3), var("x")), term(rat(1, 2), var("y"))), lispPol("(+ (* 1/3 x) (* 2/4 y) (* 1/3 x))"));
        assertEquals(pol(term(rat(1, 2), var("y"))), lispPol("(+ (* -1/3 x) (* 2/4 y) (* 1/3 x))"));
    }

    @Test
    public void testLispPerserString() {
        assertEquals("-1", lispPol("-1").toLispString());
        assertEquals("(* -3 x)", lispPol("(* -3 x)").toLispString());
        assertEquals("-8", lispPol("(^ -2 3)").toLispString());
        assertEquals("(^ x 2)", lispPol("(^ x 2)").toLispString());
        assertEquals("(* -3 (^ x 2))", lispPol("(* -3 (^ x 2))").toLispString());
        assertEquals("(+ (^ x 2) x 1)", lispPol("(+ (^ x 2) x 1)").toLispString());
        assertEquals("(* 2 (^ x 2) (^ y 3))", lispPol("(* 2 (^ x 2)(^ y 3))").toLispString());
        assertEquals("(* -3 x)", lispPol("(* x -3)").toLispString());
        assertEquals("(+ (* -3 x) -2)", lispPol("(+ (* -3 x) -2)").toLispString());
        assertEquals("(* -2 (^ x 5))", lispPol("(* -1 (^ x 3) 2 (^ x 2))").toLispString());
        assertEquals("x", lispPol("(+ x)").toLispString());
        assertEquals("x", lispPol("(+  x   )").toLispString());
        assertEquals("(^ 𩸽 2)", lispPol("(* 𩸽 𩸽)").toLispString());
        assertEquals("(+ (^ x 2) -4)", mult(lispPol("(+ x 2)"), lispPol("(+ x -2)")).toLispString());
        assertEquals("(* 1/3 x)", lispPol("(* 1/3 x)").toLispString());
        assertEquals("(+ (* 2/3 x) (* 1/2 y))", lispPol("(+ (* 1/3 x) (* 2/4 y) (* 1/3 x))").toLispString());
        assertEquals("(* 1/2 y)", lispPol("(+ (* -1/3 x) (* 2/4 y) (* 1/3 x))").toLispString());
    }
}
