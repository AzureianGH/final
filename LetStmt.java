import java.util.LinkedHashSet;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class LetStmt extends Stmt {
   private final String lValue;
   private final Expr rValue;

   public LetStmt(String lValue, Expr rValue) {
      this.lValue = lValue;
      this.rValue = rValue;
   }

   @Override
   public String show() {
      return "let " + lValue + " = " + rValue.show();
   }

   @Override
   public String tree(int depth) {
      return indent(depth) + "let " + lValue + " =\n" + rValue.tree(depth + 1);
   }

   @Override
   public String def() {
      return lValue;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      rValue.collectVars(names);
      return names;
   }

   @Override
   public void run(Machine machine) {
      machine.set(lValue, rValue.value(machine));
   }
}
