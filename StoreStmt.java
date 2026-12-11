import java.util.LinkedHashSet;
import java.util.Set;

/** Writes a value through an address. Its target cannot be determined statically.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class StoreStmt extends Stmt {
   private final Expr address;
   private final Expr value;

   public StoreStmt(Expr address, Expr value) {
      this.address = address;
      this.value = value;
   }

   @Override
   public String show() {
      String shown = address.show();
      if (address instanceof BinaryExpr)
         shown = "( %s )".formatted(shown);

      return "store %s = %s".formatted(shown, value.show());
   }

   @Override
   public String tree(int depth) {
      return "%sstore\n%s%s".formatted(indent(depth), address.tree(depth + 1), value.tree(depth + 1));
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      address.collectVars(names);
      value.collectVars(names);
      return names;
   }

   @Override
   public void run(Machine machine) {
      int target = address.value(machine);
      int result = value.value(machine);
      ExtendedMachine.require(machine).store(target, result);
   }
}
