# Tiny

Tiny parses, prints, analyzes, and runs line-oriented programs. Tokens are separated
by whitespace; parentheses may touch other tokens. Expressions group left to right
without operator precedence. Parentheses override grouping.

## Running

With JUnit and the JavaFX modules in `lib/`, compile and test with:

```sh
mkdir -p obj
javac --module-path lib --add-modules javafx.controls,javafx.swing \
  -cp 'lib/*' -d obj *.java
java --module-path lib --add-modules javafx.controls,javafx.swing \
  --enable-native-access=javafx.graphics --sun-misc-unsafe-memory-access=allow \
  -jar lib/junit-platform-console-standalone.jar execute --class-path obj --scan-class-path
```

The Java runtime flags above are for recent Java versions. Run programs with the
same module and runtime flags, followed by `-cp obj Tiny --run program.tiny`
and optionally a PNG filename. Other options are `--expr`, `--ast`, `--pretty`,
and `--defuse`.

## Extensions

- `& name` returns the stable, nonzero address of a variable. `* operand`
  reads through an address, and `store operand = expression` writes through it.
  Addresses are integer values local to one run, not native pointers or a heap.
  Taking an address does not initialize its variable; reading an uninitialized
  variable or using an address that was not allocated is a runtime error. Zero
  is never a valid address. Addresses may themselves be stored in variables.
- `print "some text"` prints a string followed by a newline. Inside the quotes,
  `\\`, `\"`, `\n`, `\r`, and `\t` are supported; other escapes are errors.
  Strings are literals for `print`, not variable values. The existing drawing
  command `text` still treats its remaining tokens as drawing words.
- `if expression then` can have an `else` line before its matching `end`.
  `break` and `continue` act on the nearest enclosing `while`; using either
  outside a loop is a syntax error.
- `assert expression` stops with a runtime error when its value is zero.
- Binary operators include `%`, `!=`, `<=`, `>=`, `&&`, `||`, `^`, `|`, `<<`,
  and `>>`, in addition to the original operators. `%` is integer remainder;
  division or remainder by zero is a runtime error. `&&` and `||` short-circuit
  and return 0 or 1. `^` and `|` are integer bitwise operators; shifts follow
  Java `int` rules. Prefix `not` returns 1 for zero and 0 otherwise, and `~` is
  bitwise complement. Prefix operators consume one operand.

New statement words and `else` and `not` are reserved, so they cannot be used as
variable names. The def/use table records variables used to compute an indirect
address, but cannot identify which variable a `store` will change; taking an
address alone is not a value use.

For example, `extensions.tiny` contains:

```text
print "Counting with a pointer:"
let counter = 0
let p = & counter
while * p < 5 do
  store p = * p + 1
  if * p == 3 then
    continue
  else
    write * p
  end
end
assert counter == 5
```
