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