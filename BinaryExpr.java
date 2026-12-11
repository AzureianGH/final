import java.util.Set;

/**
 * BinaryExpr: an operator and its two operands, each one a tree.
 * Lab 13, Step 3.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class BinaryExpr extends Expr {
   private final Expr left;
   private final String operator;
   private final Expr right;

   public BinaryExpr(Expr left, String operator, Expr right) {
      this.left = left;
      this.operator = operator;
      this.right = right;
   }

   /** The left operand, the operator, and the right operand, as Tiny text. */
   @Override
   public String show() {
      String rightText = right.show();
      if (right instanceof BinaryExpr)
         rightText = "( %s )".formatted(rightText);

      return "%s %s %s".formatted(left.show(), operator, rightText);
   }

   /** The operator's line, then each operand's lines, one level deeper. */
   @Override
   public String tree(int depth) {
      return indent(depth) + "binary " + operator + "\n" + left.tree(depth + 1) + right.tree(depth + 1);
   }

   /** The variables of the left operand, then those of the right. */
   @Override
   public void collectVars(Set<String> out) {
      left.collectVars(out);
      right.collectVars(out);
   }

   @Override
   public int value(Machine machine) {
      int a = left.value(machine);

      if (operator.equals("&&") && a == 0)
         return 0;
      if (operator.equals("||") && a != 0)
         return 1;
      if (operator.equals("??") && a != 0)
         return a;

      int b = right.value(machine);
      return switch (operator) {
         case "+" -> a + b;
         case "-" -> a - b;
         case "*" -> a * b;
         case "/" -> {
            if (b == 0)
               throw new RunError("division by zero");

            yield a / b;
         }
         case "<" -> a < b ? 1 : 0;
         case ">" -> a > b ? 1 : 0;
         case "==" -> a == b ? 1 : 0;
         case "!=" -> a != b ? 1 : 0;
         case "<=" -> a <= b ? 1 : 0;
         case ">=" -> a >= b ? 1 : 0;
         case "&&", "||" -> b != 0 ? 1 : 0;
         case "??" -> b;
         case "%" -> {
            if (b == 0)
               throw new RunError("remainder by zero");

            yield a % b;
         }
         case "^" -> a ^ b;
         case "|" -> a | b;
         case "&" -> a & b;
         case "<<" -> a << b;
         case ">>" -> a >> b;
         case ">>>" -> a >>> b;
         case "**" -> power(a, b);
         case "@" -> ExtendedMachine.require(machine).arrayGet(a, b);
         default -> throw new IllegalStateException("unknown operator: %s".formatted(operator));
      };
   }

   private static int power(int base, int exponent) {
      if (exponent < 0)
         throw new RunError("negative exponent");

      int result = 1;
      while (exponent > 0) {
         if ((exponent & 1) != 0)
            result *= base;
         base *= base;
         exponent >>>= 1;
      }
      return result;
   }
}
