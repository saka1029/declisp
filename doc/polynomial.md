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
power    = primary | '(' '^' primary digits ')'
primary  = variable | rational
variable = /* Character.isLetter */
rational = [ '+' | '-' ] digits [ '/' digits]
digits   = digit { digit }
digit    = '0' ... '9'
```

## start symbol
pol      : Character.isLetter, '+', '-', digit, "(^", "(*", "(+" 
term     : Character.isLetter, '+', '-', digit, "(^", "(*"
power    : Character.isLetter, '+', '-', digit, "(^"
primary  : Character.isLetter, '+', '-', digit
variable : Character.isLetter
rational : '+', '-', digit
digits   : digit