package saka1029.declisp.lisp;

public interface Applicable extends Expr {

    Expr apply(Expr args, Env env);

}
