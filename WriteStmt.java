import java.util.LinkedHashSet;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class WriteStmt extends Stmt {
   private final Expr out;

   public WriteStmt(Expr out) {
      this.out = out;
   }

   @Override
   public String show() {
      return "write " + out.show();
   }

   @Override
   public String tree(int depth) {
      return indent(depth) + "write\n" + out.tree(depth + 1);
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      out.collectVars(names);
      return names;
   }

   @Override
   public void run(Machine machine) {
      machine.write(out.value(machine));
   }
}
