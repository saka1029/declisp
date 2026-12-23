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

## lisp

### 表記法

変数は1文字(Character.idLetter)で表記する。
係数はRationalで表記する。
べき乗は自然数乗のみとする。
演算子は+, *, ^のみが使える。（マイナスは使えない）

### syntax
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

### start symbol
pol      : Character.isLetter, '+', '-', digit, "(^", "(*", "(+" 
term     : Character.isLetter, '+', '-', digit, "(^", "(*"
power    : Character.isLetter, '+', '-', digit, "(^"
primary  : Character.isLetter, '+', '-', digit
variable : Character.isLetter
rational : '+', '-', digit
digits   : digit