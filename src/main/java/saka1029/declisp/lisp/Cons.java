package saka1029.declisp.lisp;

import static saka1029.declisp.lisp.Common.*;

/**
 * イミュータブルである。(car, cdrの更新はできない)
 * 点対はある。
 * 
 * @param car 任意のExprが指定可。
 * @param cdr 任意のExprが指定可。
 */
public record Cons(Expr car, Expr cdr) implements Expr {

    public Cons(Expr car, Expr cdr) {
        this.car = car;
        this.cdr = cdr;
    }

    @Override
    public Expr eval(Env env) {
        Expr head = car.eval(env);
        Expr body = cdr;
        // resolve name spaces
        while (head instanceof Env nameSpace && body instanceof Cons cons) {
            head = cons.car.eval(nameSpace);
            body = cons.cdr;
        }
        if (head instanceof Applicable app)
            return app.apply(body, env);
        else if (head instanceof Env nameSpace)
            return body.eval(nameSpace);
        else
            throw new DecLispException("cannot apply '%s' to '%s'", head, body);
    }

    @Override
    public final String toString() {
        StringBuilder sb = new StringBuilder();
        if (cdr instanceof Cons cdr && car.equals(QUOTE)) // && cdr.cdr.equals(NIL))
            return sb.append("'").append(cdr.car).toString();
        sb.append("(").append(car.toString());
        Expr e;
        for (e = cdr(); e instanceof Cons c; e = c.cdr)
            sb.append(" ").append(c.car);
        if (!(e instanceof Nil))
            sb.append(" . ").append(e);
        return sb.append(")").toString();
    }
}
