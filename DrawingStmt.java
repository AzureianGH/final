import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class DrawingStmt extends Stmt {
   public static final int OPERAND_INFINITE = -1;
   public static final Map<String, Integer> DRAWING_OPERANDS = Map.of(
      "size",        2,
      "fill",        4,
      "stroke",      4,
      "line",        4,
      "circle",      3,
      "rectangle",   4,
      "polygon",     OPERAND_INFINITE,
      "text",        OPERAND_INFINITE
   );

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
         case "size"       -> machine.bitmap().open(values[0], values[1]);
         case "fill"       -> machine.setFill(values[0], values[1], values[2], values[3]);
         case "stroke"     -> machine.setStroke(values[0], values[1], values[2], values[3]);
         case "line"       -> drawLine(machine, values);
         case "circle"     -> drawCircle(machine, values);
         case "rectangle"  -> drawRectangle(machine, values);
         case "polygon"    -> drawPolygon(machine, values);
         default           -> throw new IllegalStateException("unknown drawing command: " + command);
      }
   }

   private static void drawLine(Machine machine, int[] v) {
      GraphicsContext gc = machine.bitmap().gc();

      gc.setStroke(color(machine.getStroke()));
      gc.strokeLine(v[0], v[1], v[2], v[3]);
   }

   private static void drawCircle(Machine machine, int[] v) {
      GraphicsContext gc = machine.bitmap().gc();

      double diameter = 2.0 * v[2];
      double x = v[0] - v[2];
      double y = v[1] - v[2];

      gc.setFill(color(machine.getFill()));
      gc.setStroke(color(machine.getStroke()));
      gc.fillOval(x, y, diameter, diameter);
      gc.strokeOval(x, y, diameter, diameter);
   }

   private static void drawRectangle(Machine machine, int[] v) {
      GraphicsContext gc = machine.bitmap().gc();

      gc.setFill(color(machine.getFill()));
      gc.setStroke(color(machine.getStroke()));
      gc.fillRect(v[0], v[1], v[2], v[3]);
      gc.strokeRect(v[0], v[1], v[2], v[3]);
   }

   private static void drawPolygon(Machine machine, int[] v) {
      int points = v.length / 2;

      double[] x = new double[points];
      double[] y = new double[points];
      for (int i = 0; i < points; i++) {
         x[i] = v[2 * i];
         y[i] = v[2 * i + 1];
      }

      GraphicsContext gc = machine.bitmap().gc();

      gc.setFill(color(machine.getFill()));
      gc.setStroke(color(machine.getStroke()));
      gc.fillPolygon(x, y, points);
      gc.strokePolygon(x, y, points);
   }

   static Color color(int[] rgba) {
      return Color.rgb(rgba[0], rgba[1], rgba[2], rgba[3] / 100.0);
   }
}
