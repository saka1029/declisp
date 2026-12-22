package saka1029.declisp.polynomial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import saka1029.declisp.lisp.DecLispException;

public class Polynomials {

    private Polynomials() {}

    public static class PolException extends RuntimeException {
        public PolException(String format, Object... args) {
            super(format.formatted(args));
        }
        public PolException(Throwable t) {
            super(t);
        }
    }

    public static Rational rat(long numerator) {
        return Rational.of(numerator);
    }

    public static Rational rat(long numerator, long denominator) {
        return Rational.of(numerator, denominator);
    }

    public static boolean isZero(Rational r) {
        return r.equals(Rational.ZERO);
    }

    public static String signed(Rational r) {
        return (r.compareTo(Rational.ZERO) >= 0 ? "+" : "") + r;
    }

    public static class Var {
        final String var;
        final long power;

        Var(String var, long power) {
            if (power <= 0)
                throw new PolException("power must be > 0 but '%d'", power);
            this.var = var;
            this.power = power;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Var v
                && v.var.equals(var)
                && v.power == power;
        }

        @Override
        public int hashCode() {
            return Objects.hash(var, power);
        }

        @Override
        public String toString() {
            return "var(%s, %d)".formatted(var, power);
        }

        public String toBinaryString() {
            return var + (power == 1L ? "" : "^" + power);
        }

        public String toSuperBinaryString() {
            return var + (power == 1L ? "" : superscript(power));
        }

        public Rational value(Map<String , Rational> map) {
            return map.get(var).pow(power);
        }
    }

    public static Var var(String var, long power) {
        return new Var(var, power);
    }

    public static Var var(String var) {
        return new Var(var, 1L);
    }

    static String toBinaryString(Map<String, Long> vars, Rational coef) {
        if (isZero(coef))
            return "+0";
        if (vars.size() == 0)
            return signed(coef);
        StringBuilder sb = new StringBuilder();
        sb.append(coef.equals(Rational.ONE) ? "+" : coef.equals(Rational.MINUS_ONE) ? "-" : signed(coef));
        for (var e : vars.entrySet()) {
            sb.append(e.getKey());
            if (e.getValue() > 1L)
                sb.append("^").append(e.getValue());
        }
        return sb.toString();
    }

    static String SUPERS = "⁰¹²³⁴⁵⁶⁷⁸⁹"; 
    static String superscript(long n) {
        return Long.toString(n).chars()
            .map(i -> Character.digit(i, 10))
            .mapToObj(i -> SUPERS.substring(i, i + 1))
            .collect(Collectors.joining());
    }

    static String toSuperBinaryString(Map<String, Long> vars, Rational coef) {
        if (isZero(coef))
            return "+0";
        if (vars.size() == 0)
            return signed(coef);
        StringBuilder sb = new StringBuilder();
        sb.append(coef.equals(Rational.ONE) ? "+" : coef.equals(Rational.MINUS_ONE) ? "-" : signed(coef));
        for (var e : vars.entrySet()) {
            sb.append(e.getKey());
            if (e.getValue() > 1L)
                sb.append(superscript(e.getValue()));
        }
        return sb.toString();
    }

    static String toLispString(Map<String, Long> vars, Rational coef) {
        if (isZero(coef))
            return "0";
        if (vars.size() == 0)
            return coef.toString();
        StringBuilder sb = new StringBuilder();
        if (!coef.equals(Rational.ONE) || vars.size() > 1)
            sb.append("(*");
        sb.append(coef.equals(Rational.ONE) ? "" : " " + coef);
        for (var e : vars.entrySet()) {
            sb.append(" ");
            if (e.getValue() > 1L)
                sb.append("(^ ");
            sb.append(e.getKey());
            if (e.getValue() > 1L)
                sb.append(" ").append(e.getValue()).append(")");
        }
        if (!coef.equals(Rational.ONE) || vars.size() > 1)
            sb.append(")");
        return sb.toString().trim();
    }

    public static class Term {
        final Rational coef;
        final Map<String, Long> vars;

        Term(Rational coef, Map<String, Long> vars) {
            this.coef = coef;
            this.vars = vars;
        }

        static Map<String, Long> vars(Var... vars) {
            Map<String, Long> map = new LinkedHashMap<>();
            for (Var v : vars)
                map.compute(v.var, (x, y) -> y == null ? v.power : y + v.power);
            return map;
        }

        Term(Rational coef, Var... vars) {
            this(coef, vars(vars));
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Term t
                && t.vars.equals(vars)
                && t.coef.equals(coef);
        }

        @Override
        public int hashCode() {
            return Objects.hash(vars, coef);
        }

        @Override
        public String toString() {
            return "term(%s, %s)".formatted(coef, vars);
        }

        public String toBinaryString() {
            return Polynomials.toBinaryString(vars, coef);
        }

        public String toSuperBinaryString() {
            return Polynomials.toSuperBinaryString(vars, coef);
        }

        public String toLispString() {
            return Polynomials.toLispString(vars, coef);
        }

        public Rational value(Map<String, Rational> map) {
            return coef.multiply(vars.entrySet().stream()
                .map(x -> map.get(x.getKey()).pow(x.getValue()))
                .reduce(Rational.ONE, (a, b) -> a.multiply(b)));
        }
    }

    public static Term term(Rational coef, Var... vars) {
        return new Term(coef, vars);
    }

    public static Term term(long coef, Var... vars) {
        return new Term(rat(coef), vars);
    }

    public static Term term(Var... vars) {
        return new Term(Rational.ONE, vars);
    }

    public static Term mult(Term left, Term right) {
        Rational ncoef = left.coef.multiply(right.coef);
        if (isZero(ncoef))
            return term(Rational.ZERO);
        Map<String, Long> nvars = new LinkedHashMap<>(left.vars);
        for (var e : right.vars.entrySet())
            nvars.compute(e.getKey(), (k, v) -> v == null ? e.getValue() : v + e.getValue());
        return new Term(ncoef, nvars);
    }

    public static class Pol {
        final Map<Map<String, Long>, Rational> terms;

        static void add(Map<Map<String, Long>, Rational> map, Term term) {
            Objects.requireNonNull(term.vars, "term.vars");
            Rational coef = term.coef;
            Rational old = map.get(term.vars);
            if (old != null)
                coef = coef.add(old);
            if (!isZero(coef))
                map.put(term.vars, coef);
            else
                map.remove(term.vars);
        }

        Pol(Term... terms) {
            Map<Map<String, Long>, Rational> map = new LinkedHashMap<>();
            for (Term t : terms)
                add(map, t);
            this.terms = map;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Pol p
                && p.terms.equals(terms);
        }

        @Override
        public int hashCode() {
            return Objects.hash(terms);
        }

        @Override
        public String toString() {
            return "pol(%s)".formatted(terms);
        }

        public String toBinaryString() {
            StringBuilder sb = new StringBuilder();
            for (var e : terms.entrySet())
                sb.append(Polynomials.toBinaryString(e.getKey(), e.getValue()));
            return sb.toString();
        }

        public String toSuperBinaryString() {
            StringBuilder sb = new StringBuilder();
            for (var e : terms.entrySet())
                sb.append(Polynomials.toSuperBinaryString(e.getKey(), e.getValue()));
            return sb.toString();
        }

        public String toLispString() {
            if (terms.size() == 0)
                return "0";
            else if (terms.size() == 1) {
                var first = terms.entrySet().iterator().next();
                return Polynomials.toLispString(first.getKey(), first.getValue());
            }
            StringBuilder sb = new StringBuilder("(+");
            for (var e : terms.entrySet())
                sb.append(" ").append(Polynomials.toLispString(e.getKey(), e.getValue()));
            return sb.append(")").toString();
        }

        public Rational value(Map<String, Rational> map) {
            return terms.entrySet().stream()
                .map(x -> x.getValue().multiply(x.getKey().entrySet().stream()
                    .map(y -> map.get(y.getKey()).pow(y.getValue()))
                    .reduce(Rational.ONE, (a, b) -> a.multiply(b))))
                .reduce(Rational.ZERO, (a, b) -> a.add(b));
        }
    }

    public static Pol pol(Term... terms) {
        return new Pol(terms);
    }

    public static Pol pol(List<Term> terms) {
        return new Pol(terms.toArray(Term[]::new));
    }

    public static Pol add(Pol... pols) {
        List<Term> terms = new ArrayList<>();
        for (Pol pol : pols)
            for (var t : pol.terms.entrySet())
                terms.add(new Term(t.getValue(),t.getKey()));
        return pol(terms);
    }

    public static Pol mult(Pol... pols) {
        int size = pols.length;
        if (size == 0)
            return pol();
        List<Term> elements = new ArrayList<>();
        new Object() {
            Term[] terms = new Term[size];

            void process(int i) {
                if (i >= size)
                    elements.add(terms[size - 1]);
                else
                    for (var e : pols[i].terms.entrySet()) {
                        Term t = new Term(e.getValue(), e.getKey());
                        terms[i] = i == 0 ? t : mult(terms[i - 1], t);
                        process(i + 1);
                    }
            }
        }.process(0);
        return pol(elements.toArray(Term[]::new));
    }

    public static Pol pow(Pol pol, long power) {
        if (power < 0L)
            throw new PolException("power must be >= 0 but '%d'", power);
        Pol m = pol(term(Rational.ONE));
        for (long i = 0; i < power; ++i)
            m = mult(m, pol);
        return m;
    }

    public static class Parser {
        final int[] input;
        int index = 0, ch;

        Parser(String input) {
            this.input = input.codePoints().toArray();
            get();
        }

        int get() {
            return ch = index < input.length ? input[index++] : -1;
        }

        void spaces() {
            while (Character.isWhitespace(ch))
                get();
        }

        boolean eat(int expect) {
            spaces();
            if (ch == expect) {
                get();
                return true;
            }
            return false;
        }

        static boolean isDigit(int ch) {
            return ch >= '0' && ch <= '9';
        }

        static boolean isVariable(int ch) {
            return Character.isLetter(ch);
        }

        long parseDigits() {
            StringBuilder sb = new StringBuilder();
            while (isDigit(ch)) {
                sb.appendCodePoint(ch);
                get();
            }
            return Long.parseLong(sb.toString());
        }

        Rational parseRational() {
            StringBuilder sb = new StringBuilder();
            while (isDigit(ch)) {
                sb.appendCodePoint(ch);
                get();
            }
            if (eat('/')) {
                sb.appendCodePoint('/');
                while (isDigit(ch)) {
                    sb.appendCodePoint(ch);
                    get();
                }
            }
            return Rational.parseRational(sb.toString());
        }

        long parsePower() {
            if (eat('^')) {
                spaces();
                if (!isDigit(ch))
                    throw new PolException("digit expected after '^' but '%s'",
                        Character.toString(ch));
                return parseDigits();
            }
            return 1L;
        }

        Term parsePrimary(Term term) {
            spaces();
            if (isVariable(ch)) {
                String variable = Character.toString(ch);
                get();      // skip variable;
                return mult(term, term(var(variable, parsePower())));
            } else if (isDigit(ch)) {
                Rational number = parseRational();
                return mult(term, term(number.pow(parsePower())));
            } else
                throw new PolException("unexpected char '%s'",
                    Character.toString(ch));
        }

        Term parseTerm(Rational sign) {
            Term term = term(sign);
            term = parsePrimary(term);
            while (true)
                if (eat('*') || isDigit(ch) || isVariable(ch))
                    term = parsePrimary(term);
                else
                    break;
            return term;
        }

        Pol parsePol() {
            List<Term> terms = new ArrayList<>();
            Rational sign = eat('-') ? Rational.MINUS_ONE
                : eat('+') ? Rational.ONE
                : Rational.ONE;
            terms.add(parseTerm(sign));
            while (true)
                if (eat('+'))
                    terms.add(parseTerm(Rational.ONE));
                else if (eat('-'))
                    terms.add(parseTerm(Rational.MINUS_ONE));
                else
                    break;
            // eat('+')で末尾の空白は消費されている。
            if (ch != -1)
                throw new PolException("extra string '%s'",
                    new String(input, index - 1, input.length - index + 1));
            return pol(terms.toArray(Term[]::new));
        }
    }

    public static Pol pol(String input) {
        return new Parser(input).parsePol();
    }

    public static class LispParser {
        final int[] input;
        int index = 0, ch;

        LispParser(String input) {
            this.input = input.codePoints().toArray();
            get();
        }

        int get() {
            return ch = index < input.length ? input[index++] : -1;
        }

        static boolean isSpace(int ch) {
            return Character.isWhitespace(ch);
        }

        void spaces() {
            while (isSpace(ch))
                get();
        }

        boolean eat(int... expects) {
            int saveIndex = index;
            for (int expect : expects) {
                spaces();
                if (ch != expect) {
                    index = saveIndex - 1;
                    get();
                    return false;
                }
                get();
            }
            return true;
        }

        static boolean isDigit(int ch) {
            return ch >= '0' && ch <= '9';
        }

        static boolean isRational(int ch) {
            return switch (ch) {
                case '+', '-' -> true;
                default -> isDigit(ch);
            };
        }

        static boolean isVariable(int ch) {
            return Character.isLetter(ch);
        }

        long parseDigits() {
            StringBuilder sb = new StringBuilder();
            while (isDigit(ch)) {
                sb.appendCodePoint(ch);
                get();
            }
            return Long.parseLong(sb.toString());
        }

        Rational parseRational() {
            StringBuilder sb = new StringBuilder();
            if (eat('+')) sb.append("+");
            if (eat('-')) sb.append("-");
            while (isDigit(ch)) {
                sb.appendCodePoint(ch);
                get();
            }
            if (eat('/')) {
                sb.appendCodePoint('/');
                while (isDigit(ch)) {
                    sb.appendCodePoint(ch);
                    get();
                }
            }
            return Rational.parseRational(sb.toString());
        }

        public Term parsePrimary(boolean powered) {
            spaces();
            if (isVariable(ch)) {
                String var = Character.toString(ch);
                get();   // skip variable
                spaces();
                if (powered)
                    return term(var(var, parseDigits()));
                else
                    return term(var(var));
            } else if (isRational(ch)) {
                Rational rat = parseRational();
                spaces();
                if (powered)
                    return term(rat.pow(parseDigits()));
                else
                    return term(rat);
            } else
                throw new DecLispException("variable or rational expected");
        }

        public Term parsePower() {
            if (eat('(' , '^')) {
                Term term = parsePrimary(true);
                if (!eat(')'))
                    throw new DecLispException("')' expected");
                return term;
            } else 
                return parsePrimary(false);
        }

        public Term parseTerm() {
            if (eat('(' , '*')) {
                Term term = parsePower();
                spaces();
                while (ch != -1 && ch != ')') {
                    term = Polynomials.mult(term, parsePower());
                    spaces();
                }
                if (!eat(')'))
                    throw new DecLispException("')' expected");
                return term;
            } else
                return parsePower();
        }

        public Pol parsePol() {
            if (eat('(' , '+')) {
                List<Term> terms = new ArrayList<>();
                terms.add(parseTerm());
                spaces();
                while (ch != -1 && ch != ')') {
                    terms.add(parseTerm());
                    spaces();
                }
                if (!eat(')'))
                    throw new DecLispException("')' expected");
                return pol(terms.toArray(Term[]::new));
            } else
                return pol(parseTerm());
        }
    }

    public static Pol lispPol(String input) {
        return new LispParser(input).parsePol();
    }
}