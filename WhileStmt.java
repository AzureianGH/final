import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra */
public class WhileStmt extends Stmt {
   private final Expr condition;
   private final List<Stmt> body;

   public WhileStmt(Expr condition, List<Stmt> body) {
      this.condition = condition;
      this.body = List.copyOf(body);
   }

   @Override
   public String show() {
      return "while " + condition.show();
   }

   @Override
   public String tree(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + "while\n");
      out.append(condition.tree(depth + 1));
      out.append(indent(depth)).append("do\n");
      for (Stmt statement : body) {
         out.append(statement.tree(depth + 1));
      }
      return out.toString();
   }

   @Override
   public String prettyPrint(int depth) {
      StringBuilder out = new StringBuilder(indent(depth) + show() + " do\n");
      for (Stmt statement : body) {
         out.append(statement.prettyPrint(depth + 1));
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
   }

   @Override
   public void run(Machine machine) {
      while (condition.value(machine) != 0) {
         try {
            for (Stmt statement : body) {
               statement.run(machine);
            }
         } catch (LoopControl control) {
            if (control.isBreak)
               break;
         }
      }
   }
}
