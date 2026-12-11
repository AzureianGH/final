import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Scanner;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests for Tiny's extended expressions, pointers, strings, and control flow.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ExtensionsTest {
   private static String written(String source) {
      Machine machine = new ExtendedMachine(new Scanner(""), new Bitmap());
      Parser.parse(source).run(machine);
      return machine.output();
   }

   @Test
   public void courseNamesWorkAlongsideExtensions() {
      Machine machine = new Machine(new Scanner(""), new Bitmap());
      Parser.parse("let print = 3\nlet not = 4\nlet else = print + not\nwrite else\n").run(machine);
      assertEquals("7\n", machine.output());
      assertEquals("5\n3\n0\nok\n", written("""
            let not = 4
            let print = not + 1
            write print
            write not - 1
            write not & 3
            print "ok"
            """));
      assertEquals("line not 1 2 3\n", Parser.parse("line not 1 2 3\nprint \"ok\"\n").statements().get(0).show() + "\n");
      assertEquals("0\n1\n", written("let not = 0\nif not then\nwrite 5\nend\nwrite not\nwrite ! not\n"));
      assertEquals("text 1 2 hello(world)\n", Parser.parse("text 1 2 hello(world)\n").prettyPrint());
      assertEquals("text 1 2 hello(world)\n", Parser.parseExtended("text 1 2 hello(world)\n").prettyPrint());
   }

   @Test
   public void extensionsAreAvailableThroughDefaultParserEntryPoints() {
      assertEquals("unary not\n  number 0\n", Parser.parseExpression("not 0").tree(0));
      assertEquals("print \"hello\"", Parser.parseStmt("print \"hello\"").show());
   }

   @Test
   public void drawingNamesAndUnaryNotWorkWithExtensionsAndRoundTrip() {
      String source = """
            line not ( ! x ) 2 3
            text not ( ! x ) hello(world)
            text ( not x ) 1 hello
            circle not x 2 3
            """;
      Program program = Parser.parse(source);
      assertEquals(Set.of("not", "x"), program.statements().get(0).use());
      assertEquals(Set.of("not", "x"), program.statements().get(1).use());
      assertEquals(Set.of("x"), program.statements().get(2).use());
      assertEquals(Set.of("x"), program.statements().get(3).use());
      assertEquals(program.tree(), Parser.parse(program.prettyPrint()).tree());
   }

   @Test
   public void extensionStateIsPerMachineAndOutputKeepsItsOrder() {
      String source = "let p = & x\nstore p = 9\nwrite x\nprint \"hello\"\nwrite * p\n";
      Machine first = new ExtendedMachine(new Scanner(""), new Bitmap());
      Machine second = new ExtendedMachine(new Scanner(""), new Bitmap());
      Parser.parseExtended(source).run(first);
      assertEquals("9\nhello\n9\n", first.output());
      assertThrows(RunError.class, () -> Parser.parseExtended("write * 1\n").run(second));
      assertThrows(RunError.class, () -> Parser.parseExtended("print \"hello\"\n")
            .run(new Machine(new Scanner(""), new Bitmap())));
   }

   @Test
   public void pointersAliasVariablesAndCanBeChained() {
      String source = """
            let p = & x
            let q = & x
            write p == q
            store p = 41
            write x
            let pp = & p
            store * pp = * q + 1
            write * p
            let x = 7
            write * q
            """;
      assertEquals("1\n41\n42\n7\n", written(source));
   }

   @Test
   public void invalidAndUninitializedAddressesAreRuntimeErrors() {
      assertTrue(assertThrows(RunError.class, () -> written("write * 0\n"))
            .getMessage().contains("invalid address"));
      assertThrows(RunError.class, () -> written("store 123 = 4\n"));
      assertTrue(assertThrows(RunError.class, () -> written("let p = & x\nwrite * p\n"))
            .getMessage().contains("x has no value"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("let p = & 4\n"));
   }

   @Test
   public void pointerAndUnaryOperandsRoundTripAndReportUses() {
      String source = """
            let p = & target
            let q = & p
            store ( * q + 0 ) = not ( x == 0 )
            write ~ * p
            """;
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      List<Stmt> statements = program.statements();
      assertEquals(Set.of(), statements.get(0).use());
      assertNull(statements.get(2).def());
      assertEquals(List.of("q", "x"), List.copyOf(statements.get(2).use()));
   }

   @Test
   public void printKeepsWhitespaceParenthesesEscapesAndEmptyStrings() {
      String source = "print \"Hello  (world)!\\t\\\"yes\\\"\\\\done\"\nprint \"\"\nprint \"a\\nb\"\n";
      assertEquals("Hello  (world)!\t\"yes\"\\done\n\na\nb\n", written(source));
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      assertEquals("hello\n", written("if 1 then\n  print \"hello\"\nend\n"));
   }

   @Test
   public void malformedStringsAreSyntaxErrorsOnTheirOwnLine() {
      for (String line : List.of("print hello", "print \"unterminated", "print \"bad\\q\"",
            "print \"valid\" extra", "print \"end\\")) {
         SyntaxError error = assertThrows(SyntaxError.class, () -> Parser.parseExtended("write 1\n" + line + "\n"));
         assertTrue(error.getMessage().startsWith("line 2: syntax error"), error.getMessage());
      }
   }

   @Test
   public void moreOperatorsAreLeftAssociativeAndShortCircuit() {
      String source = """
            write 9 % 4
            write 2 != 3
            write 3 <= 3
            write 4 >= 5
            write not 0
            write ~ 0
            write 5 ^ 3
            write 4 | 1
            write 1 << 3
            write -8 >> 2
            write 0 && missing
            write 4 || ( 1 / 0 )
            write 1 && 5
            write 0 || 0
            write 2 + 3 << 1
            """;
      assertEquals("1\n1\n1\n0\n1\n-1\n6\n5\n8\n-2\n0\n1\n1\n0\n10\n", written(source));
      assertThrows(RunError.class, () -> written("write 9 % 0\n"));
      assertThrows(RunError.class, () -> written("write 1 && missing\n"));
   }

   @Test
   public void modernOperatorsComposeAndCoalesceLazily() {
      String source = """
            let x = 6
            write x & 3
            write -8 >>> 1
            write 2 ** 3 ** 2
            write 0 ** 0
            write 2 ** 31
            write ! 0
            write - ( x + 1 )
            write 42 ?? missing
            write 0 ?? 9
            write 0 ?? ( 0 ?? 8 )
            """;
      assertEquals("2\n2147483644\n64\n1\n-2147483648\n1\n-7\n42\n9\n8\n", written(source));
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      assertThrows(RunError.class, () -> written("write 2 ** -1\n"));
      assertThrows(RunError.class, () -> written("write 0 ?? missing\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("write 2 **\n"));
      assertEquals(List.of("a", "b"), List.copyOf(Parser.parseExtendedStmt("write a ?? b").use()));
   }

   @Test
   public void drawingArgumentsSupportModernExpressionsAndStillValidateArity() {
      String source = """
            size 40 40
            fill 255 0 0 100
            let radius = 0
            circle 20 20 ( radius ?? ( 2 ** 3 ) )
            polygon 0 0 ( 1 << 2 ) 0 0 ( ! 0 )
            """;
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      assertEquals(Set.of("radius"), program.statements().get(3).use());
      Bitmap bitmap = new Bitmap();
      program.run(new ExtendedMachine(new Scanner(""), bitmap));
      assertEquals(0xffff0000, bitmap.image().getPixelReader().getArgb(20, 20));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("circle 20 20 ( 0 ?? )\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("polygon 0 0 ( 2 ** 3 ) 0 0\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("size 40 40 40\n"));
   }

   @Test
   public void arraysSupportAliasingLoopsAndNestedReferences() {
      String source = """
            let set = 7
            let a = [ set ( 2 + 3 ) 0 ]
            let alias = a
            let i = 0
            while i < # a do
              set alias i = ( a @ i ) + 1
              let i = i + 1
            end
            write a @ 0
            write a @ 1
            write a @ 2
            let matrix = [ a [ 9 10 ] ]
            set ( matrix @ 1 ) 0 = matrix @ 0 @ 1
            write matrix @ 1 @ 0
            let zeros = @ 2
            write zeros @ 1
            write # [ ]
            """;
      assertEquals("8\n6\n1\n6\n0\n0\n", written(source));
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      assertEquals(List.of("alias", "i", "a"), List.copyOf(program.statements().get(5).use()));
      assertNull(program.statements().get(5).def());
   }

   @Test
   public void arraysRejectBadReferencesIndicesAndSyntax() {
      for (String source : List.of("write # 0\n", "write -1 @ 0\n", "let x = 1\nwrite ( & x ) @ 0\n",
            "write [ ] @ 0\n", "write [ 1 ] @ -1\n", "set [ 1 ] 1 = 2\n", "let a = @ -1\n")) {
         assertThrows(RunError.class, () -> written(source), source);
      }
      for (String source : List.of("let a = [ 1 2\n", "let a = [ 1 + 2 ]\n",
            "set a 0 2\n", "set a 0 =\n")) {
         assertThrows(SyntaxError.class, () -> Parser.parseExtended(source), source);
      }
   }

   @Test
   public void arrayValuesWorkWithPointersAndDrawing() {
      String source = """
            size 40 40
            fill 255 0 0 100
            let radii = [ 8 ]
            let p = & radii
            circle 20 20 ( * p @ 0 )
            """;
      Bitmap bitmap = new Bitmap();
      Program program = Parser.parseExtended(source);
      program.run(new ExtendedMachine(new Scanner(""), bitmap));
      assertEquals(0xffff0000, bitmap.image().getPixelReader().getArgb(20, 20));
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
   }

   @Test
   public void elseChoosesOneBranchAndNumbersBoth() {
      String source = """
            let x = 0
            if x then
              write 1
            else
              if 1 then
                write 2
              else
                write 3
              end
            end
            if 1 then
              write 4
            else
              write 5
            end
            """;
      assertEquals("2\n4\n", written(source));
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      List<Stmt> statements = program.statements();
      assertSame(statements.get(1), statements.get(3).getParent());
      assertSame(statements.get(3), statements.get(5).getParent());
      assertEquals("if 0 then\nelse\nend\n", Parser.parseExtended("if 0 then\nelse\nend\n").prettyPrint());
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("while 1 do\nelse\nend\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("if 1 then\nelse\nelse\nend\n"));
   }

   @Test
   public void assertChecksConditionsAndReportsUses() {
      assertEquals("4\n", written("let x = 4\nassert x >= 4\nwrite x\n"));
      assertTrue(assertThrows(RunError.class, () -> written("assert 0\n")).getMessage().contains("assertion failed"));
      Stmt statement = Parser.parseExtended("assert a + b\n").statements().get(0);
      assertEquals(List.of("a", "b"), List.copyOf(statement.use()));
      assertNull(statement.def());
   }

   @Test
   public void longStringStatementsKeepDefUseColumnsAligned() {
      String table = Tiny.defUseTable(Parser.parseExtended("print \"this is a rather long message\"\nwrite x\n").statements());
      String[] rows = table.split("\n");
      int defColumn = rows[0].indexOf("def");
      assertEquals(defColumn, rows[1].indexOf("-"));
      assertEquals(defColumn, rows[2].indexOf("-"));
   }

   @Test
   public void pointersCanDriveDrawingArguments() {
      Bitmap bitmap = new Bitmap();
      String source = """
            size 40 40
            fill 255 0 0 100
            let radius = 10
            let p = & radius
            circle 20 20 * p
            """;
      Parser.parseExtended(source).run(new ExtendedMachine(new Scanner(""), bitmap));
      assertEquals(0xffff0000, bitmap.image().getPixelReader().getArgb(20, 20));
   }

   @Test
   public void breakAndContinueTargetTheNearestLoop() {
      String source = """
            let i = 0
            while i < 4 do
              let i = i + 1
              if i == 2 then
                continue
              end
              let j = 0
              while 1 do
                let j = j + 1
                if j == 2 then
                  break
                end
                write i * 10 + j
              end
            end
            """;
      assertEquals("11\n31\n41\n", written(source));
      Program program = Parser.parseExtended(source);
      assertEquals(program.tree(), Parser.parseExtended(program.prettyPrint()).tree());
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("break\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("if 1 then\ncontinue\nend\n"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtended("while 1 do\nbreak extra\nend\n"));
   }
}
