# polynomial

## syntax
```
polynomial   = [ '+' | '-' ] term { term }
term         = primary { [ '*' ] primary }
primary      = ( variable | number ) [ power ]
number       = rational [ '^' digits ]
rational     = digits [ '/' digits]
power        = '^' digits
digits       = '0' ... '9'
```