import java.util.Set;

/**
 * VarExpr: a leaf of the tree that holds one variable name, such as shade.
 * Lab 13, Step 3.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class VarExpr extends Expr {
   private final String name; // the variable's name: "shade"

   public VarExpr(String name) {
      this.name = name;
   }

   /** The name as Tiny text. */
   @Override
   public String show() {
      return name;
   }

   /** One line: the indentation for this depth, the word var, the name. */
   @Override
   public String tree(int depth) {
      return indent(depth) + "var " + name + "\n";
   }

   /** A VarExpr is one variable: it adds its own name to the set. */
   @Override
   public void collectVars(Set<String> out) {
      out.add(name);
   }

   @Override
   public int value(Machine machine) {
      return machine.get(name);
   }
}
