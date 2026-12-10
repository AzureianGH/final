import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parser: turns Tiny text into a tree. Lab 13 writes the part that parses
 * one expression; Milestone 1 of the Final Project adds the statements.
 * Names: Izzy Meyers, Nathan Hornby, Noah Merlin, Carter Johnston
 */
public class Parser {
   private static final List<String> KEYWORDS = List.of(
      "let", "read", "write", "if", "then",
      "while", "do", "end", "size", "fill",
      "stroke", "line", "circle", "rectangle",
      "polygon", "text"
   );

   private static final List<String> OPERATORS = List.of(
      "+", "-", "*", "/",
      "<", ">", "=="
   );

   private static int globalCurrentLine = 1;

   private Tokenizer tokens; // the tokens of the line being parsed
   private int lineNumber = 0; // for error messages; parse( ) will set it

   /** Parses one expression, given as text such as "2 + ( 3 * 4 )". */
   public static Expr parseExpression(String text) {
      Parser parser = new Parser();
      parser.tokens = new Tokenizer(text);
      parser.lineNumber = globalCurrentLine;

      Expr tree = parser.expression();

      if (parser.tokens.hasNext()) {
         throw new SyntaxError(parser.lineNumber, "unexpected token '" + parser.tokens.next() + "'");
      }

      return tree;
   }

   public static Stmt parseStmt(String text) {
      if (text == null || text.isBlank())
         throw new SyntaxError(globalCurrentLine, "null or empty statement passed to parseStmt()");

      if (text.startsWith("let "))
         return parseLetStmt(text);
      else if(text.startsWith("read "))
         return parseReadStmt(text);
      else if(text.startsWith("write "))
         return parseWriteStmt(text);
      else if(text.startsWith("if "))
         return parseIfStmt(text);
      else if(text.startsWith("while "))
         return parseWhileStmt(text);
      
      throw new UnsupportedOperationException("not done with parseStmt");
   }

   private static LetStmt parseLetStmt(String original) {
      // Example: let var = 3
      Tokenizer toks = new Tokenizer(original); 

      toks.next(); // Clear `let` from the stream

      // Any exceptions thrown will unwind to `parse()`

      String lValue = toks.next();
      expect(lValue, ExpectType.IDENTIFIER); // var

      expect(toks.next(), ExpectType.ASSIGNMENT); // =

      Expr rValue = parseExpression(original.substring(original.indexOf('=') + 1).trim());

      if (toks.hasNext())
         throw new SyntaxError(globalCurrentLine, "expected end of statement; got stray tokens");

      return new LetStmt(lValue, rValue);
   }

   //Izzy's working on this
   private static ReadStmt parseReadStmt(String original) {
      Tokenizer toks = new Tokenizer(original);

      toks.next(); //moves past "read "

      String rValue = toks.next(); //checks for leftover tokens
      expect(rValue, ExpectType.IDENTIFIER);

      if (toks.hasNext())
         throw new SyntaxError(globalCurrentLine, "expected end of statement; got stray tokens");
      
      return new ReadStmt(rValue);
   }

   //Izzy's working on this
   private static WriteStmt parseWriteStmt(String original) {
      Tokenizer toks = new Tokenizer(original);
      
      toks.next(); //moves past "write "

      Expr rValue = parseExpression(original.substring(6).trim()); //use substring 6 to get rid of "write "

      if (toks.hasNext()) //checks for leftover tokens
         throw new SyntaxError(globalCurrentLine, "expected end of statement; got stray tokens");

      return new WriteStmt(rValue);      
   }
   
   //Izzy worked on this --> NOT DONE
   private static IfStmt parseIfStmt(String original) {
      Tokenizer toks = new Tokenizer(original);

      toks.next(); //moves past "if "

      if (original.endsWith("do"))
         Expr val = parseExpression(original.substring(3, original.length() - 2).trim());
      else
         throw new SyntaxError(globalCurrentLine, "expected do at end of statement; was not there");
      
      throw new UnsupportedOperationException("not done with parseIfStmt");
   }

   private static DrawingStmt parseDrawStmt(String original) {
      Tokenizer toks = new Tokenizer(original);

      String command = toks.next();
      expect(command, ExpectType.KEYWORD);

      int operandCount = DrawingStmt.DRAWING_OPERANDS.get(command);

      if (operandCount == DrawingStmt.OPERAND_INFINITE)
      {
         if (command == "polygon")
         {
            int count = 0;
            for (; toks.hasNext(); count++)
            {
               
            }

            if (count < 6) // 3p * 2xy
               throw new SyntaxError(globalCurrentLine, "polygon needs a minimum of three points");
            if (count % 2 != 0)
               throw new SyntaxError(globalCurrentLine, "polygon x is missing a y");
         }
      }
   }

   /** Parses a whole Tiny program. Milestone 1 of the Final Project. */
   public static Program parse(String source) {
      List<Stmt> body = new ArrayList<>();
      Program p = new Program(body);

      List<String> lines = source.lines().toList();

      for (int i = 0; i < lines.size(); i++) {
         String line = lines.get(i);

         if (line.isBlank() || line.startsWith("#"))
            continue;

         globalCurrentLine = i + 1;
         body.add(parseStmt(line));
      }

      return p;
   }

   // ---- given: what kind of token is this? --------------------------------

   /** True for the seven operators of Tiny. */
   private static boolean isOperator(String token) {
      return OPERATORS.contains(token);
   }

   /** True for the words that Tiny keeps for itself. */
   private static boolean isKeyword(String token) {
      return KEYWORDS.contains(token);
   }

   /** True for the words that are truly integers. */
   private static boolean isNumber(String token) {
      return token != null && token.matches("-?\\d+"); // regex is relatively slow, but this language isn't performance critical
   }

   /**
    * True for a variable name: a letter, then letters, digits, or underscores; not
    * a keyword.
    */
   private static boolean isName(String token) {
      if (token.isEmpty() || isKeyword(token) || !Character.isLetter(token.charAt(0))) {
         return false;
      }

      for (int i = 0; i < token.length(); i++) {
         char c = token.charAt(i);
         if (!Character.isLetterOrDigit(c) && c != '_') {
            return false;
         }
      }
      return true;
   }

   private static void expect(String value, ExpectType type)
   {
      boolean isValid = switch (type)
      {
         case IDENTIFIER -> isName(value);
         case KEYWORD -> isKeyword(value);
         case OPERATOR -> isOperator(value);
         case NUMBER -> isNumber(value);
         case ASSIGNMENT -> value.equals("=");
      };

      if (!isValid)
         throw new SyntaxError(globalCurrentLine, "expected typeof \"%s\" but got \"%s\"".formatted(type.name(), value));
   }

   private static void assertSyntax(boolean operation, String failureReason)
   {
      if (!operation)
         throw new SyntaxError(globalCurrentLine, failureReason);
   }

   // ---- Steps 4 and 6: operand ::= NUMBER | IDENT | "(" expression ")" ---

   private Expr operand() {
      if (!tokens.hasNext()) {
         throw new SyntaxError(lineNumber, "the expression ends too soon");
      }

      String token = tokens.next();

      if (token.equals("(")) {
         Expr inner = expression();

         if (!tokens.hasNext() || !tokens.next().equals(")")) {
            throw new SyntaxError(lineNumber, "expected ')'");
         }

         return inner;
      } else if (Tokenizer.isNumber(token)) {
         return new NumberExpr(token);
      } else if (isName(token)) {
         return new VarExpr(token);
      }

      throw new SyntaxError(lineNumber,
            "'" + token + "' is not a number, a name, or '('");
   }

   // ---- Step 5: expression ::= operand ( operator operand )* -------------

   private Expr expression() {
      Expr left = operand();

      while (tokens.hasNext() && isOperator(tokens.peek())) {
         String operator = tokens.next();
         Expr right = operand();
         left = new BinaryExpr(left, operator, right);
      }

      return left;
   }
}
