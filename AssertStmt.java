import java.util.LinkedHashSet;
import java.util.Set;

/** Stops execution if its condition is zero.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class AssertStmt extends Stmt {
   private final Expr condition;

   public AssertStmt(Expr condition) {
      this.condition = condition;
   }

   @Override
   public String show() {
      return "assert %s".formatted(condition.show());
   }

   @Override
   public String tree(int depth) {
      return "%sassert\n%s".formatted(indent(depth), condition.tree(depth + 1));
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      condition.collectVars(names);
      return names;
   }

   @Override
   public void run(Machine machine) {
      if (condition.value(machine) == 0)
         throw new RunError("assertion failed");
   }
}
