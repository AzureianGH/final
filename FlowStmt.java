/** A break or continue targeting the nearest enclosing while.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class FlowStmt extends Stmt {
   private final boolean isBreak;

   public FlowStmt(boolean isBreak) {
      this.isBreak = isBreak;
   }

   @Override
   public String show() {
      return isBreak ? "break" : "continue";
   }

   @Override
   public String tree(int depth) {
      return "%s%s\n".formatted(indent(depth), show());
   }

   @Override
   public String def() {
      return null;
   }

   @Override
   public void run(Machine machine) {
      throw new LoopControl(isBreak);
   }
}
