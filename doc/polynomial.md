# polynomial

## syntax
```
polynomial   = [ '+' | '-' ] term { ( '+' | '-' ) term }
term         = primary { [ '*' ] primary }
primary      = ( variable | rational ) [ power ]
variable     = /* Character.isLetter */
rational     = digits [ '/' digits]
power        = '^' digits
digits       = digit { digit }
digit        = '0' ... '9'
```

## lisp syntax
```
pol      = trem | '(' '+' term { term } ')'
term     = power | '(' '*' power { power } ')'
power    = primary | '(' '^' primary ')'
primary  = variable | rational
variable = /* Character.isLetter */
rational = [ '+' | '-' ] digits [ '/' digits]
digits   = digit { digit }
digit    = '0' ... '9'
```