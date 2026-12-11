import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class IfStmt extends Stmt {
   private final Expr condition;
   private final List<Stmt> body;
   private final List<Stmt> otherwise;

   public IfStmt(Expr condition, List<Stmt> body) {
      this(condition, body, null);
   }

   public IfStmt(Expr condition, List<Stmt> body, List<Stmt> otherwise) {
      this.condition = condition;
      this.body = List.copyOf(body);
      this.otherwise = otherwise == null ? null : List.copyOf(otherwise);
   }

   @Override
   public String show() {
      return "if " + condition.show();
   }

   @Override
   public String tree(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + "if\n");

      out.append(condition.tree(depth + 1));
      out.append(indent(depth)).append("then\n");

      for (Stmt statement : body) {
         out.append(statement.tree(depth + 1));
      }

      if (otherwise != null) {
         out.append(indent(depth)).append("else\n");
         for (Stmt statement : otherwise) {
            out.append(statement.tree(depth + 1));
         }
      }

      return out.toString();
   }

   @Override
   public String prettyPrint(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + show() + " then\n");

      for (Stmt statement : body) {
         out.append(statement.prettyPrint(depth + 1));
      }

      if (otherwise != null) {
         out.append(indent(depth)).append("else\n");
         for (Stmt statement : otherwise) {
            out.append(statement.prettyPrint(depth + 1));
         }
      }

      out.append(indent(depth)).append("end\n");

      return out.toString();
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
   public void number(List<Stmt> order, Stmt enclosing) {
      super.number(order, enclosing);
      for (Stmt statement : body) {
         statement.number(order, this);
      }
      if (otherwise != null) {
         for (Stmt statement : otherwise) {
            statement.number(order, this);
         }
      }
   }

   @Override
   public void run(Machine machine) {
      List<Stmt> selected = condition.value(machine) != 0 ? body : otherwise;
      if (selected != null) {
         for (Stmt statement : selected) {
            statement.run(machine);
         }
      }
   }
}
