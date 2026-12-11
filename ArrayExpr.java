import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** An array literal whose elements are evaluated in order.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ArrayExpr extends Expr {
   private final List<Expr> elements;

   public ArrayExpr(List<Expr> elements) {
      this.elements = List.copyOf(elements);
   }

   @Override
   public String show() {
      List<String> shown = new ArrayList<>();
      for (Expr element : elements) {
         String text = element.show();
         shown.add(element instanceof BinaryExpr ? "( " + text + " )" : text);
      }
      return shown.isEmpty() ? "[ ]" : "[ " + String.join(" ", shown) + " ]";
   }

   @Override
   public String tree(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + "array\n");
      for (Expr element : elements)
         out.append(element.tree(depth + 1));
      return out.toString();
   }

   @Override
   public void collectVars(Set<String> out) {
      for (Expr element : elements)
         element.collectVars(out);
   }

   @Override
   public int value(Machine machine) {
      int[] values = new int[elements.size()];
      for (int i = 0; i < elements.size(); i++)
         values[i] = elements.get(i).value(machine);
      return ExtendedMachine.require(machine).newArray(values);
   }
}
