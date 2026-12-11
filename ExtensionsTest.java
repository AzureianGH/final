import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Scanner;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests for Tiny's extended expressions, pointers, strings, and control flow. */
public class ExtensionsTest {
   private static String written(String source) {
      Machine machine = new Machine(new Scanner(""), new Bitmap());
      Parser.parse(source).run(machine);
      return machine.output();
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
      assertThrows(SyntaxError.class, () -> Parser.parse("let p = & 4\n"));
   }

   @Test
   public void pointerAndUnaryOperandsRoundTripAndReportUses() {
      String source = """
            let p = & target
            let q = & p
            store ( * q + 0 ) = not ( x == 0 )
            write ~ * p
            """;
      Program program = Parser.parse(source);
      assertEquals(program.tree(), Parser.parse(program.prettyPrint()).tree());
      List<Stmt> statements = program.statements();
      assertEquals(Set.of(), statements.get(0).use());
      assertNull(statements.get(2).def());
      assertEquals(List.of("q", "x"), List.copyOf(statements.get(2).use()));
   }

   @Test
   public void printKeepsWhitespaceParenthesesEscapesAndEmptyStrings() {
      String source = "print \"Hello  (world)!\\t\\\"yes\\\"\\\\done\"\nprint \"\"\nprint \"a\\nb\"\n";
      assertEquals("Hello  (world)!\t\"yes\"\\done\n\na\nb\n", written(source));
      Program program = Parser.parse(source);
      assertEquals(program.tree(), Parser.parse(program.prettyPrint()).tree());
      assertEquals("hello\n", written("if 1 then\n  print \"hello\"\nend\n"));
   }

   @Test
   public void malformedStringsAreSyntaxErrorsOnTheirOwnLine() {
      for (String line : List.of("print hello", "print \"unterminated", "print \"bad\\q\"",
            "print \"valid\" extra", "print \"end\\")) {
         SyntaxError error = assertThrows(SyntaxError.class, () -> Parser.parse("write 1\n" + line + "\n"));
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
      Program program = Parser.parse(source);
      assertEquals(program.tree(), Parser.parse(program.prettyPrint()).tree());
      List<Stmt> statements = program.statements();
      assertSame(statements.get(1), statements.get(3).getParent());
      assertSame(statements.get(3), statements.get(5).getParent());
      assertEquals("if 0 then\nelse\nend\n", Parser.parse("if 0 then\nelse\nend\n").prettyPrint());
      assertThrows(SyntaxError.class, () -> Parser.parse("while 1 do\nelse\nend\n"));
      assertThrows(SyntaxError.class, () -> Parser.parse("if 1 then\nelse\nelse\nend\n"));
   }

   @Test
   public void assertChecksConditionsAndReportsUses() {
      assertEquals("4\n", written("let x = 4\nassert x >= 4\nwrite x\n"));
      assertTrue(assertThrows(RunError.class, () -> written("assert 0\n")).getMessage().contains("assertion failed"));
      Stmt statement = Parser.parse("assert a + b\n").statements().get(0);
      assertEquals(List.of("a", "b"), List.copyOf(statement.use()));
      assertNull(statement.def());
   }

   @Test
   public void longStringStatementsKeepDefUseColumnsAligned() {
      String table = Tiny.defUseTable(Parser.parse("print \"this is a rather long message\"\nwrite x\n").statements());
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
      Parser.parse(source).run(new Machine(new Scanner(""), bitmap));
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
      Program program = Parser.parse(source);
      assertEquals(program.tree(), Parser.parse(program.prettyPrint()).tree());
      assertThrows(SyntaxError.class, () -> Parser.parse("break\n"));
      assertThrows(SyntaxError.class, () -> Parser.parse("if 1 then\ncontinue\nend\n"));
      assertThrows(SyntaxError.class, () -> Parser.parse("while 1 do\nbreak extra\nend\n"));
   }
}
