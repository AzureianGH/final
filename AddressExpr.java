import java.util.Set;

/** The stable address of a Tiny variable.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class AddressExpr extends Expr {
   private final String name;

   public AddressExpr(String name) {
      this.name = name;
   }

   @Override
   public String show() {
      return "& %s".formatted(name);
   }

   @Override
   public String tree(int depth) {
      return "%saddress %s\n".formatted(indent(depth), name);
   }

   @Override
   public void collectVars(Set<String> out) {
      // Taking an address does not read the variable's value.
   }

   @Override
   public int value(Machine machine) {
      return ExtendedMachine.require(machine).addressOf(name);
   }
}
