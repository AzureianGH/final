import java.util.Set;

/**
 * NumberExpr: a leaf of the tree that holds one number, such as 2 or -7.
 * Lab 13, Step 3.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class NumberExpr extends Expr {
   private final String text; // the number as it was written: "2"

   public NumberExpr(String text) {
      this.text = text;
   }

   /** The number as Tiny text. */
   @Override
   public String show() {
      return text;
   }

   /** One line: the indentation for this depth, the word number, the number. */
   @Override
   public String tree(int depth) {
      return indent(depth) + "number " + text + "\n";
   }

   /** A number holds no variable, so there is nothing to add. */
   @Override
   public void collectVars(Set<String> out) {}

   @Override
   public int value(Machine machine) {
      return Integer.parseInt(text);
   }
}
