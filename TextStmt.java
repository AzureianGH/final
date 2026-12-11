import java.util.LinkedHashSet;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class TextStmt extends Stmt {
   private final Expr x;
   private final Expr y;
   private final String text;

   public TextStmt(Expr x, Expr y, String text) {
      this.x = x;
      this.y = y;
      this.text = text;
   }

   @Override
   public String show() {
      String shownX = x.show();
      String shownY = y.show();
      if (x instanceof BinaryExpr || x instanceof UnaryExpr)
         shownX = "( " + shownX + " )";

      if (y instanceof BinaryExpr || y instanceof UnaryExpr)
         shownY = "( " + shownY + " )";

      return "text %s %s %s".formatted(shownX, shownY, text);
   }

   @Override
   public String tree(int depth) {
      return indent(depth) + "text \"" + text + "\"\n" + x.tree(depth + 1) + y.tree(depth + 1);
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();

      x.collectVars(names);
      y.collectVars(names);

      return names;
   }

   @Override
   public void run(Machine machine) {
      int xValue = x.value(machine);
      int yValue = y.value(machine);

      new Text(new Position(xValue, yValue), text, DrawingStmt.color(machine.getStroke()))
            .draw(machine.bitmap().gc());
   }
}
