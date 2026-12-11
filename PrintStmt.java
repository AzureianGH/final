/** Prints a quoted string on a line of its own.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class PrintStmt extends Stmt {
   private final String literal;
   private final String value;

   public PrintStmt(String literal, String value) {
      this.literal = literal;
      this.value = value;
   }

   @Override
   public String show() {
      return "print %s".formatted(literal);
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
      ExtendedMachine.require(machine).write(value);
   }
}
