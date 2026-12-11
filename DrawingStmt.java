import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class DrawingStmt extends Stmt {
   public static final int OPERAND_INFINITE = -1;
   public static final Map<String, Integer> DRAWING_OPERANDS = Map.of("size", 2, "fill", 4, "stroke", 4, "line", 4,
         "circle", 3, "rectangle", 4, "polygon", OPERAND_INFINITE, "text", OPERAND_INFINITE);

   private final String command;
   private final List<Expr> arguments;

   public DrawingStmt(String command, List<Expr> arguments) {
      this.command = command;
      this.arguments = List.copyOf(arguments);
   }

   public DrawingStmt(String command, Expr... arguments) {
      this(command, List.of(arguments));
   }

   @Override
   public String show() {
      List<String> shown = new ArrayList<>();

      for (Expr argument : arguments) {
         String text = argument.show();
         shown.add(argument instanceof BinaryExpr ? "( " + text + " )" : text);
      }

      return command + (shown.isEmpty() ? "" : " " + String.join(" ", shown));
   }

   @Override
   public String tree(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + command + "\n");

      for (Expr argument : arguments) {
         out.append(argument.tree(depth + 1));
      }

      return out.toString();
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public Set<String> use() {
      Set<String> names = new LinkedHashSet<>();
      for (Expr argument : arguments) {
         argument.collectVars(names);
      }
      return names;
   }

   @Override
   public void run(Machine machine) {
      int[] values = new int[arguments.size()];

      for (int i = 0; i < arguments.size(); i++) {
         values[i] = arguments.get(i).value(machine);
      }

      switch (command) {
         case "size" -> machine.bitmap().open(values[0], values[1]);
         case "fill" -> machine.setFill(values[0], values[1], values[2], values[3]);
         case "stroke" -> machine.setStroke(values[0], values[1], values[2], values[3]);
         case "line", "circle", "rectangle", "polygon" -> shape(machine, values).draw(machine.bitmap().gc());
         default -> throw new IllegalStateException("unknown drawing command: " + command);
      }
   }

   private Shape shape(Machine machine, int[] v) {
      RGBA stroke = color(machine.getStroke());
      Style style = new Style(stroke, color(machine.getFill()));
      return switch (command) {
         case "line" -> new Line(new Position(v[0], v[1]), new Position(v[2], v[3]), stroke);
         case "circle" -> new Circle(new Position(v[0], v[1]), v[2], style);
         case "rectangle" -> new Rect(new Position(v[0], v[1]), new Size(v[2], v[3]), style);
         case "polygon" -> {
            Position[] points = new Position[v.length / 2];
            for (int i = 0; i < points.length; i++)
               points[i] = new Position(v[2 * i], v[2 * i + 1]);
            yield new Polygon(points, style);
         }
         default -> throw new IllegalStateException("unknown shape: %s".formatted(command));
      };
   }

   static RGBA color(int[] rgba) {
      return new RGBA(rgba[0], rgba[1], rgba[2], rgba[3] / 100.0f);
   }
}
