import java.util.LinkedHashSet;
import java.util.Set;

/** Assigns an element of an array.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ArraySetStmt extends Stmt {
   private final Expr array;
   private final Expr index;
   private final Expr value;

   public ArraySetStmt(Expr array, Expr index, Expr value) {
      this.array = array;
      this.index = index;
      this.value = value;
   }

   private static String showOperand(Expr expr) {
      return expr instanceof BinaryExpr ? "( " + expr.show() + " )" : expr.show();
   }

   @Override
   public String show() {
      return "set " + showOperand(array) + " " + showOperand(index) + " = " + value.show();
   }

   @Override
   public String tree(int depth) {
      return indent(depth) + "set\n" + array.tree(depth + 1) + index.tree(depth + 1) + value.tree(depth + 1);
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      array.collectVars(names);
      index.collectVars(names);
      value.collectVars(names);
      return names;
   }

   @Override
   public void run(Machine machine) {
      int reference = array.value(machine);
      int offset = index.value(machine);
      int result = value.value(machine);
      ExtendedMachine.require(machine).arraySet(reference, offset, result);
   }
}
