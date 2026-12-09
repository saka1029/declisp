package saka1029.declisp.lisp;

public class Str implements Expr {

    public final String value;

    public static void test(Str s) {
        System.out.println("value=" + s.value);
        System.out.println("toString=" + s.toString());
        System.out.println("toRawString=" + s.toRawString());
    }

    public Str(String value) {
        this.value = value;
        // test(this);
    }

    @Override
    public Expr eval(Env env) {
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Str str
            && str.value.equals(value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\"");
        for (char ch : value.toCharArray())
            sb.append(switch (ch) {
                case '\n'-> "\\n";
                case '\r'-> "\\r";
                case '\b'-> "\\b";
                case '\f' -> "\\f";
                case '\t' -> "\\t";
                case '\\' -> "\\\\"; 
                case '\'' -> "\\'";
                case '\"' -> "\\\"";
                default -> Character.toString(ch);
            });
        return sb.append("\"").toString();
    }

    public String toRawString() {
        return value;
    }

    @Override
    public String printString() {
        return toRawString();
    }
}
