import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * ParserTest: Milestone 1. Expressions, statements, drawing commands, the
 * printed tree, pretty printing, and syntax errors. Supplied with the Final
 * Project handout.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ParserTest {
   @Test
   public void ownTestKeywordCannotBeAVariableName() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse("let end = 1\n"));
      assertTrue(e.getMessage().startsWith("line 1: syntax error"), e.getMessage());
   }

   // ---- expressions -------------------------------------------------------
   @Test
   public void aNumberIsALeaf() {
      Expr e = Parser.parseExpression("0");
      assertEquals("0", e.show());
      assertEquals("number 0\n", e.tree(0));
   }

   @Test
   public void aNameIsALeaf() {
      Expr e = Parser.parseExpression("shade");
      assertEquals("shade", e.show());
      assertEquals("var shade\n", e.tree(0));
   }

   @Test
   public void anOperatorHasTwoChildren() {
      Expr e = Parser.parseExpression("r - 20");
      assertEquals("r - 20", e.show());
      assertEquals("binary -\n  var r\n  number 20\n", e.tree(0));
   }

   @Test
   public void operatorsGroupLeftToRightWithNoPrecedence() {
      Expr e = Parser.parseExpression("2 + 3 * 4");
      assertEquals("binary *\n  binary +\n    number 2\n    number 3\n  number 4\n", e.tree(0));
   }

   @Test
   public void parenthesesGroupFirst() {
      Expr e = Parser.parseExpression("2 + ( 3 * 4 )");
      assertEquals("binary +\n  number 2\n  binary *\n    number 3\n    number 4\n", e.tree(0));
   }

   @Test
   public void parenthesesCanTouchOperandsAndOtherParentheses() {
      Expr e = Parser.parseExtendedExpression("2 + ((3 * -4))");
      assertEquals("binary +\n  number 2\n  binary *\n    number 3\n    number -4\n", e.tree(0));
      assertEquals("let x =\n  number 3\n", Parser.parseExtendedStmt("let x = (3)").tree(0));
   }

   @Test
   public void unmatchedParenthesesAreStillErrors() {
      assertThrows(SyntaxError.class, () -> Parser.parseExtendedExpression("(3"));
      assertThrows(SyntaxError.class, () -> Parser.parseExtendedExpression("3)"));
   }

   @Test
   public void collectsVariablesInOrderWithoutRepeats() {
      Set<String> vars = new LinkedHashSet<>();
      Parser.parseExpression("x + step - x").collectVars(vars);
      assertEquals(List.of("x", "step"), List.copyOf(vars));
   }

   // ---- statements and the tree ------------------------------------------
   @Test
   public void oneStatementPerLine() {
      Program p = Parser.parse("read n\nlet total = 0\nwrite total\n");
      assertEquals("program\n  read n\n  let total =\n    number 0\n  write\n    var total\n", p.tree());
   }

   @Test
   public void blankLinesAndCommentsAreSkipped() {
      Program p = Parser.parse("# a comment\n\nread n\n\n# another\n");
      assertEquals("program\n  read n\n", p.tree());
   }

   @Test
   public void aWhileHoldsItsBody() {
      Program p = Parser.parse("while i < n do\n  let i = i + 1\nend\n");
      assertEquals("program\n  while\n    binary <\n      var i\n      var n\n  do\n"
                  + "    let i =\n      binary +\n        var i\n        number 1\n",
            p.tree());
   }

   @Test
   public void anIfInsideAWhile() {
      Program p = Parser.parse(Programs.NESTED);
      assertEquals("program\n  read n\n  let i =\n    number 0\n  while\n    binary <\n      var i\n      var n\n  do\n"
                  + "    read x\n    if\n      binary >\n        var x\n        number 9\n    then\n"
                  + "      circle\n        var x\n        number 50\n        number 5\n"
                  + "    let i =\n      binary +\n        var i\n        number 1\n  write\n    var i\n",
            p.tree());
   }

   // ---- drawing commands ---------------------------------------------------
   @Test
   public void aDrawingCommandHoldsItsArguments() {
      Program p = Parser.parse("size 300 200\ncircle 150 100 r\n");
      assertEquals("program\n  size\n    number 300\n    number 200\n"
                  + "  circle\n    number 150\n    number 100\n    var r\n",
            p.tree());
   }

   @Test
   public void anArgumentInParenthesesIsASubtree() {
      Program p = Parser.parse("line 0 0 ( x + 10 ) y\n");
      assertEquals("program\n  line\n    number 0\n    number 0\n"
                  + "    binary +\n      var x\n      number 10\n    var y\n",
            p.tree());
      assertEquals("line 0 0 ( x + 10 ) y", p.statements().get(0).show());
   }

   @Test
   public void aPolygonTakesThreeOrMorePoints() {
      Program p = Parser.parse("polygon 0 0 40 0 20 30\npolygon 0 0 w 0 w h 0 h\n");
      List<Stmt> s = p.statements();
      assertEquals("polygon 0 0 40 0 20 30", s.get(0).show());
      assertEquals("polygon 0 0 w 0 w h 0 h", s.get(1).show());
      assertTrue(p.tree().endsWith("  polygon\n    number 0\n    number 0\n    var w\n    number 0\n"
            + "    var w\n    var h\n    number 0\n    var h\n"));
   }

   @Test
   public void aTextKeepsItsWordsWithOneSpaceBetweenThem() {
      Program p = Parser.parse("text 120   290   n    rings\n");
      assertEquals("program\n  text \"n rings\"\n    number 120\n    number 290\n", p.tree());
      assertEquals("text 120 290 n rings", p.statements().get(0).show());
   }

   @Test
   public void theHandoutsRingsProgram() {
      String expected = "program\n"
            + "  size\n    number 300\n    number 300\n"
            + "  read n\n"
            + "  let r =\n    binary *\n      var n\n      number 20\n"
            + "  let shade =\n    number 0\n"
            + "  while\n    binary >\n      var r\n      number 0\n  do\n"
            + "    fill\n      var shade\n      var shade\n      number 255\n      number 100\n"
            + "    circle\n      number 150\n      number 150\n      var r\n"
            + "    let r =\n      binary -\n        var r\n        number 20\n"
            + "    let shade =\n      binary +\n        var shade\n        number 40\n"
            + "  stroke\n    number 200\n    number 0\n    number 0\n    number 100\n"
            + "  text \"n rings\"\n    number 120\n    number 290\n";
      assertEquals(expected, Parser.parse(Programs.RINGS).tree());
   }

   @Test
   public void showGivesTheStatementBackAsText() {
      List<Stmt> s = Parser.parse(Programs.RINGS).statements();
      assertEquals("size 300 300", s.get(0).show());
      assertEquals("read n", s.get(1).show());
      assertEquals("let r = n * 20", s.get(2).show());
      assertEquals("while r > 0", s.get(4).show());
      assertEquals("fill shade shade 255 100", s.get(5).show());
   }

   // ---- pretty printing ----------------------------------------------------
   @Test
   public void prettyPrintListsTheProgramInTidyForm() {
      String expected = "read width\n"
            + "size width 200\n"
            + "let x = 10\n"
            + "while x < ( width - 10 ) do\n"
            + "  if x > 100 then\n"
            + "    fill 255 0 0 100\n"
            + "  end\n"
            + "  rectangle x ( 190 - x ) 10 x\n"
            + "  let x = x + 20\n"
            + "end\n"
            + "text 10 20 a bar chart\n";
      assertEquals(expected, Parser.parse(Programs.UNTIDY).prettyPrint());
   }

   @Test
   public void thePrettyPrintedProgramParsesToTheSameTree() {
      for (String source : List.of(Programs.RINGS, Programs.UNTIDY, Programs.NESTED)) {
         Program first = Parser.parse(source);
         Program second = Parser.parse(first.prettyPrint());
         assertEquals(first.tree(), second.tree());
         assertEquals(first.prettyPrint(), second.prettyPrint());
      }
   }

   // ---- syntax errors ------------------------------------------------------
   @Test
   public void aMissingDoIsReportedOnItsLine() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse(Programs.BROKEN));
      assertTrue(e.getMessage().startsWith("line 6: syntax error"), e.getMessage());
   }

   @Test
   public void aLineThatIsNotAStatementIsAnError() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse("read n\nprint n\n"));
      assertTrue(e.getMessage().startsWith("line 2: syntax error"), e.getMessage());
   }

   @Test
   public void aLetNeedsAnEqualsSign() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse("let sum 0\n"));
      assertTrue(e.getMessage().startsWith("line 1: syntax error"), e.getMessage());
   }

   @Test
   public void anEndWithoutABlockIsAnError() {
      assertThrows(SyntaxError.class, () -> Parser.parse("read n\nend\n"));
   }

   @Test
   public void aBlockThatNeverEndsIsAnError() {
      assertThrows(SyntaxError.class, () -> Parser.parse("while i < n do\n  read x\n"));
   }

   @Test
   public void aDrawingCommandNeedsTheRightNumberOfArguments() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse("size 300 300\ncircle 150 150\n"));
      assertTrue(e.getMessage().startsWith("line 2: syntax error"), e.getMessage());
      assertThrows(SyntaxError.class, () -> Parser.parse("size 300 300 300\n"));
      assertThrows(SyntaxError.class, () -> Parser.parse("polygon 0 0 40 0\n")); // two points
      assertThrows(SyntaxError.class, () -> Parser.parse("polygon 0 0 40 0 20 30 7\n")); // half a point
      assertThrows(SyntaxError.class, () -> Parser.parse("text 120 290\n")); // no words
   }

   @Test
   public void anArgumentWithAnOperatorNeedsParentheses() {
      SyntaxError e = assertThrows(SyntaxError.class, () -> Parser.parse("read x\nread y\nline 0 0 x + 10 y\n"));
      assertTrue(e.getMessage().startsWith("line 3: syntax error"), e.getMessage());
   }
}
