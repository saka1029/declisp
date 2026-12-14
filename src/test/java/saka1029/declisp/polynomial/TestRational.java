package saka1029.declisp.polynomial;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TestRational {

    static Rational rat(long numerator, long denominator) {
        return Rational.of(numerator, denominator);
    }

    static Rational rat(long numerator) {
        return Rational.of(numerator);
    }

    @Test
    public void testSum() {
        long num = 0, den = 1;
        Rational r = Rational.ZERO;
        for (int i = 1; i <= 20; ++i) {
            Rational add = rat(1, i);
            Rational sum = r.add(add);
            num = num * i + den;
            den *= i;
            assertEquals(rat(num, den), sum);
            // System.out.printf("%s + %s -> %s (%d/%d)%n", r, add, sum, num, den);
            r = sum;
        }
        assertEquals(4L, r.numerator % 11);
    }

    @Test
    public void test2() {
        long den = 1;
        for (int i = 2; i <= 10; ++i)
            den *= i;
        // System.out.println(den);
        assertEquals(3628800L, den);
        long num = 0;
        for (int i = 1; i <= 10; ++i)
            num += den / i;
        // System.out.println(num + "/" + den);
        assertEquals(10628640L, num);
        assertEquals(3628800L, den);
        for (int i = 2; i <= num; ++i)
            if (num % i == 0 && den % i == 0) {
                num /= i;
                den /= i;
                --i;
            }
        // System.out.println(num + "/" + den);
        assertEquals(7381L, num);
        assertEquals(2520L, den);
    }

    /**
     * 【中学受験算数】何秒で解ける？ちょっと変わったキセル算！　【毎日１題！中学受験算数７】 - YouTube
     * https://www.youtube.com/watch?v=84IXyRluoEM
     *
     * <pre>
     *  1     1     1      1
     * --- + --- + --- + ----
     * 3×5   5×7   7×9   9×11
     *
     * = (1/2)(1/3 - 1/5 + 1/5 - 1/7 + 1/7 - 1/9 + 1/9 - 1/11)
     * = (1/2)(1/3 - 1/11)
     * = 4/33
     * </pre>
     */
    @Test
    public void testキセル算() {
        Rational r = Rational.ZERO;
        for (int i = 3; i <= 9; i += 2) {
            Rational e = rat(1, i * (i + 2));
            Rational x = r.add(e);
//            System.out.println(r + " + " + e + " -> " + x);
            r = x;
        }
        assertEquals(rat(4, 33), r);
    }

    @Test
    public void testGCD() {
        assertEquals(29, Rational.gcd(493, 667));
    }

    /**
     * いい感じの難易度に仕上げた(?)大小比較パズル - YouTube
     * https://www.youtube.com/watch?v=LjQeOP-nZr4
     */
    @Test
    public void testYoutube() {
        Rational left = Rational.ONE;
        for (int n = 1; n < 24; n += 2) {
            // Rational t = rat(n, n + 1);
            Rational m = left.multiply(rat(n, n + 1));
            // System.out.printf("%s = %s * %s = %s%n", m, left, t, m.doubleValue());
            left = m;
        }
        // System.out.printf("left = %s = %s%n", left, left.doubleValue());
        assertEquals(676039L, left.numerator);
        assertEquals(4194304L, left.denominator);
        assertEquals(((double)676039L)/4194394L, left.doubleValue(), 1e-5);
    }

    @Test
    public void testPow() {
        assertEquals(rat(1), rat(1).pow(3));
        assertEquals(rat(8), rat(2).pow(3));
        assertEquals(rat(8, 27), rat(2, 3).pow(3));
        assertEquals(rat(8, 27), rat(2, 3).pow(3));
    }
}
