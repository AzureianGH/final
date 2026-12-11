import java.util.Set;

/** A prefix operator and its operand.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class UnaryExpr extends Expr {
   private final String operator;
   private final Expr operand;

   public UnaryExpr(String operator, Expr operand) {
      this.operator = operator;
      this.operand = operand;
   }

   @Override
   public String show() {
      String shown = operand.show();
      if (operand instanceof BinaryExpr)
         shown = "( %s )".formatted(shown);

      return "%s %s".formatted(operator, shown);
   }

   @Override
   public String tree(int depth) {
      return "%sunary %s\n%s".formatted(indent(depth), operator, operand.tree(depth + 1));
   }

   @Override
   public void collectVars(Set<String> out) {
      operand.collectVars(out);
   }

   @Override
   public int value(Machine machine) {
      int value = operand.value(machine);
      return switch (operator) {
         case "*" -> ExtendedMachine.require(machine).load(value);
         case "not", "!" -> value == 0 ? 1 : 0;
         case "~" -> ~value;
         case "-" -> -value;
         case "#" -> ExtendedMachine.require(machine).arrayLength(value);
         case "@" -> ExtendedMachine.require(machine).newArray(value);
         default -> throw new IllegalStateException("unknown unary operator: %s".formatted(operator));
      };
   }
}
