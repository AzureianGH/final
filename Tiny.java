import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Tiny: the driver of the Final Project, as far as Lab 13 takes it.
 * java Tiny --expr "2 + ( 3 * 4 )" parses one expression and prints its
 * tree. The other options are Milestone 1 and Milestone 2 of the project.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Tiny {
   public static void main(String[] args) {
      if (args.length > 0 && args[0].equals("--extended"))
         args = Arrays.copyOfRange(args, 1, args.length);

      if (args.length == 2 && args[0].equals("--expr")) {
         try {
            Expr tree = Parser.parseExpression(args[1]);
            System.out.print(tree.tree(0));
         } catch (SyntaxError e) {
            System.out.println(e.getMessage());
         }
      } else if (args.length == 2 && args[0].equals("--ast"))
         runFileOption(args[1], "ast");
      else if (args.length == 2 && args[0].equals("--pretty"))
         runFileOption(args[1], "pretty");
      else if (args.length == 2 && args[0].equals("--defuse"))
         runFileOption(args[1], "defuse");
      else if (args.length >= 2 && args[0].equals("--run"))
         runProgram(args);
      else
         System.out.println("usage: java Tiny --expr \"expression\" | --ast file | --pretty file | --defuse file | "
                            + "--run file [png]");
   }

   private static void runFileOption(String filename, String option) {
      try {
         String source = Files.readString(Path.of(filename));
         Program program = Parser.parse(source);
         if (option.equals("ast"))
            System.out.print(program.tree());
         else if (option.equals("pretty"))
            System.out.print(program.prettyPrint());
         else
            System.out.print(defUseTable(program.statements()));

      } catch (IOException e) {
         System.out.println("cannot read " + filename + ": " + e.getMessage());
      } catch (SyntaxError e) {
         System.out.println(e.getMessage());
      }
   }

   private static void runProgram(String[] args) {
      Bitmap bitmap = new Bitmap();
      Machine machine = new ExtendedMachine(new Scanner(System.in), bitmap);
      try {
         String source = Files.readString(Path.of(args[1]));
         Program program = Parser.parse(source);
         program.run(machine);
         System.out.print(machine.output());
         if (bitmap.isOpen()) {
            if (args.length >= 3)
               bitmap.save(args[2]);

            bitmap.show("Tiny");
         } else
            Bitmap.close();

      } catch (RunError e) {
         System.out.print(machine.output());
         System.out.println(e.getMessage());
         Bitmap.close();
      } catch (SyntaxError e) {
         System.out.print(machine.output());
         System.out.println(e.getMessage());
         Bitmap.close();
      } catch (IOException e) {
         System.out.println("cannot read " + args[1] + ": " + e.getMessage());
         Bitmap.close();
      }
   }

   /** Milestone 2 of the project. It is here so that DefUseTest compiles. */
   public static String defUseTable(List<Stmt> statements) {
      int numberWidth = 4;
      int statementWidth = 26;
      int defWidth = 8;
      for (Stmt statement : statements) {
         numberWidth = Math.max(numberWidth, Integer.toString(statement.getNumber()).length() + 2);
         statementWidth = Math.max(statementWidth, statement.show().length() + 2);
         if (statement.def() != null)
            defWidth = Math.max(defWidth, statement.def().length() + 2);
      }

      String headerFormat = "%%-%ds%%-%ds%%-%ds%%s\n".formatted(numberWidth, statementWidth, defWidth);
      String rowFormat = "%%-%dd%%-%ds%%-%ds%%s\n".formatted(numberWidth, statementWidth, defWidth);
      StringBuilder out = new StringBuilder();
      out.append(headerFormat.formatted("#", "statement", "def", "use"));
      for (Stmt statement : statements) {
         String def = statement.def();
         if (def == null)
            def = "-";
         String use = statement.use().isEmpty() ? "-" : String.join(" ", statement.use());
         out.append(rowFormat.formatted(statement.getNumber(), statement.show(), def, use));
      }
      return out.toString();
   }
}
