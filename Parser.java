import java.util.ArrayList;
import java.util.List;

/**
 * Parser: turns Tiny text into a tree. Lab 13 writes the part that parses
 * one expression; Milestone 1 of the Final Project adds the statements.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Parser {
   private static final List<String> KEYWORDS = List.of("let", "read", "write", "if", "then", "while", "do", "end",
         "size", "fill", "stroke", "line", "circle", "rectangle", "polygon", "text");
   private static final List<String> COURSE_OPERATORS = List.of("+", "-", "*", "/", "<", ">", "==");
   private static final List<String> OPERATORS = List.of("+", "-", "*", "/", "%", "<", ">", "==", "!=", "<=", ">=",
         "&&", "||", "^", "|", "&", "<<", ">>", ">>>", "**", "??", "@");

   private static int globalCurrentLine = 1;

   private Tokenizer tokens; // the tokens of the line being parsed
   private int lineNumber = 0; // for error messages; parse( ) will set it
   private List<String> lines = List.of();
   private int lineIndex = 0;
   private int loopDepth = 0;
   private String currentLine;
   private final boolean extended;
   private boolean preferDrawingNames;

   private Parser(boolean extended) {
      this.extended = extended;
   }

   private Tokenizer tokenizer(String text) {
      return extended ? new ExtendedTokenizer(text) : new Tokenizer(text);
   }

   private record Body(List<Stmt> statements, String ending) {}

   /** Parses one expression, given as text such as "2 + ( 3 * 4 )". */
   public static Expr parseExpression(String text) {
      return parseExpression(text, true);
   }

   public static Expr parseExtendedExpression(String text) {
      return parseExpression(text);
   }

   private static Expr parseExpression(String text, boolean extended) {
      Parser parser = new Parser(extended);
      parser.tokens = parser.tokenizer(text);
      parser.lineNumber = globalCurrentLine;

      Expr tree = parser.expression();

      if (parser.tokens.hasNext())
         throw new SyntaxError(parser.lineNumber, "unexpected token '%s'".formatted(parser.tokens.next()));

      return tree;
   }

   public static Stmt parseStmt(String text) {
      return parseStmt(text, true);
   }

   public static Stmt parseExtendedStmt(String text) {
      return parseStmt(text);
   }

   private static Stmt parseStmt(String text, boolean extended) {
      return parseStmt(text, extended, false);
   }

   private static Stmt parseStmt(String text, boolean extended, boolean preferDrawingNames) {
      if (text == null || text.isBlank())
         throw new SyntaxError(globalCurrentLine, "null or empty statement passed to parseStmt()");
      Parser parser = new Parser(extended);
      parser.preferDrawingNames = preferDrawingNames;
      parser.lineNumber = globalCurrentLine;
      parser.tokens = parser.tokenizer(text);
      parser.currentLine = text;

      Stmt statement = parser.statementOnLine();

      if (parser.tokens.hasNext())
         throw new SyntaxError(parser.lineNumber, "unexpected token '%s'".formatted(parser.tokens.next()));

      return statement;
   }

   /** Parses a whole Tiny program. Milestone 1 of the Final Project. */
   public static Program parse(String source) {
      return parse(source, true);
   }

   public static Program parseExtended(String source) {
      return parse(source);
   }

   private static Program parse(String source, boolean extended) {
      Parser parser = new Parser(extended);
      parser.lines = source.lines().toList();
      parser.lineIndex = 0;
      List<Stmt> body = new ArrayList<>();

      while (parser.lineIndex < parser.lines.size()) {
         String line = parser.lines.get(parser.lineIndex);
         parser.lineIndex++;

         if (line.isBlank() || line.trim().startsWith("#"))
            continue;

         parser.lineNumber = parser.lineIndex;
         parser.currentLine = line;
         parser.tokens = parser.tokenizer(line);
         Stmt statement = parser.statementOnLine();

         if (parser.tokens.hasNext())
            throw new SyntaxError(parser.lineNumber, "unexpected token '%s'".formatted(parser.tokens.next()));

         body.add(statement);
      }

      return new Program(body);
   }

   private Stmt statementOnLine() {
      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected a statement");

      String command = tokens.next();

      if (!extended && List.of("store", "set", "print", "assert", "break", "continue").contains(command))
         throw new SyntaxError(lineNumber, "unknown statement '%s'".formatted(command));

      if (extended && !preferDrawingNames && DrawingStmt.DRAWING_OPERANDS.containsKey(command)) {
         Stmt preferred = preferredDrawingStatement();
         if (preferred != null) {
            tokens = tokenizer("");
            return preferred;
         }
      }

      return switch (command) {
         case "let" -> parseLet();
         case "read" -> parseRead();
         case "write" -> parseWrite();
         case "if" -> parseIf();
         case "while" -> parseWhile();
         case "store" -> parseStore();
         case "set" -> parseArraySet();
         case "print" -> parsePrint();
         case "assert" -> new AssertStmt(expression());
         case "break", "continue" -> parseFlow(command);
         case "size", "fill", "stroke", "line", "circle", "rectangle", "polygon" -> parseDrawStmt(command);
         case "text" -> parseText();
         default -> throw new SyntaxError(lineNumber, "unknown statement '%s'".formatted(command));
      };
   }

   private Stmt preferredDrawingStatement() {
      // Separate drawing operands can make a variable named "not" look unary.
      try {
         return parseStmt(currentLine, false);
      } catch (SyntaxError e) {
         try {
            return parseStmt(currentLine, true, true);
         } catch (SyntaxError ignored) {
            return null;
         }
      }
   }

   private LetStmt parseLet() {
      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected a variable name");

      String name = tokens.next();

      if (!isName(name))
         throw new SyntaxError(lineNumber, "expected a variable name");

      if (!tokens.hasNext() || !tokens.next().equals("="))
         throw new SyntaxError(lineNumber, "expected '='");

      Expr value = expression();

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "unexpected token '%s'".formatted(tokens.next()));

      return new LetStmt(name, value);
   }

   private ReadStmt parseRead() {
      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected a variable name");

      String name = tokens.next();

      if (!isName(name))
         throw new SyntaxError(lineNumber, "expected a variable name");

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected end of statement");

      return new ReadStmt(name);
   }

   private WriteStmt parseWrite() {
      Expr value = expression();

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "unexpected token '%s'".formatted(tokens.next()));

      return new WriteStmt(value);
   }

   private IfStmt parseIf() {
      Expr condition = expression();

      if (!tokens.hasNext() || !tokens.next().equals("then"))
         throw new SyntaxError(lineNumber, "expected 'then'");

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected end of statement");

      Body body = parseBody(extended);
      List<Stmt> otherwise = body.ending().equals("else") ? parseBody(false).statements() : null;
      return new IfStmt(condition, body.statements(), otherwise);
   }

   private WhileStmt parseWhile() {
      Expr condition = expression();

      if (!tokens.hasNext() || !tokens.next().equals("do"))
         throw new SyntaxError(lineNumber, "expected 'do'");

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "expected end of statement");

      loopDepth++;
      try {
         return new WhileStmt(condition, parseBody(false).statements());
      } finally {
         loopDepth--;
      }
   }

   private FlowStmt parseFlow(String command) {
      if (loopDepth == 0)
         throw new SyntaxError(lineNumber, "'%s' requires an enclosing while".formatted(command));

      return new FlowStmt(command.equals("break"));
   }

   private Body parseBody(boolean allowElse) {
      List<Stmt> body = new ArrayList<>();

      while (lineIndex < lines.size()) {
         String line = lines.get(lineIndex++);

         if (line.isBlank() || line.trim().startsWith("#"))
            continue;

         lineNumber = lineIndex;
         currentLine = line;
         tokens = tokenizer(line);

         if (tokens.hasNext() && (tokens.peek().equals("end") || allowElse && tokens.peek().equals("else"))) {
            String closing = tokens.next();

            if (tokens.hasNext())
               throw new SyntaxError(lineNumber, "'%s' must be the only token on the line".formatted(closing));

            return new Body(body, closing);
         }

         Stmt statement = statementOnLine();

         if (tokens.hasNext())
            throw new SyntaxError(lineNumber, "unexpected token '%s'".formatted(tokens.next()));

         body.add(statement);
      }

      throw new SyntaxError(lineNumber, "expected 'end'");
   }

   private StoreStmt parseStore() {
      Expr address = operand();
      if (!tokens.hasNext() || !tokens.next().equals("="))
         throw new SyntaxError(lineNumber, "expected '='");

      return new StoreStmt(address, expression());
   }

   private ArraySetStmt parseArraySet() {
      Expr array = operand();
      Expr index = operand();
      if (!tokens.hasNext() || !tokens.next().equals("="))
         throw new SyntaxError(lineNumber, "expected '='");

      return new ArraySetStmt(array, index, expression());
   }

   private PrintStmt parsePrint() {
      String rest = currentLine.stripLeading().substring("print".length()).stripLeading();
      if (rest.isEmpty() || rest.charAt(0) != '"')
         throw new SyntaxError(lineNumber, "expected a quoted string");

      StringBuilder value = new StringBuilder();
      for (int i = 1; i < rest.length(); i++) {
         char c = rest.charAt(i);
         if (c == '"') {
            if (!rest.substring(i + 1).isBlank())
               throw new SyntaxError(lineNumber, "unexpected text after string");

            tokens = tokenizer("");
            return new PrintStmt(rest.substring(0, i + 1), value.toString());
         }
         if (c == '\\') {
            if (++i == rest.length())
               throw new SyntaxError(lineNumber, "unterminated string escape");

            char escaped = rest.charAt(i);
            switch (escaped) {
               case 'n' -> value.append('\n');
               case 't' -> value.append('\t');
               case 'r' -> value.append('\r');
               case '"' -> value.append('"');
               case '\\' -> value.append('\\');
               default -> throw new SyntaxError(lineNumber, "unknown string escape '\\%s'".formatted(escaped));
            }
         } else
            value.append(c);
      }

      throw new SyntaxError(lineNumber, "unterminated string");
   }

   private TextStmt parseText() {
      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "text needs two operands and words");

      Expr x = drawingOperand();

      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "text needs a y operand and words");

      Expr y = drawingOperand();

      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "text needs at least one word");

      List<String> words = new ArrayList<>();

      while (tokens.hasNext()) {
         words.add(tokens instanceof ExtendedTokenizer extendedTokens ? extendedTokens.nextWord() : tokens.next());
      }

      return new TextStmt(x, y, String.join(" ", words));
   }

   private DrawingStmt parseDrawStmt(String command) {
      int count = DrawingStmt.DRAWING_OPERANDS.get(command);

      if (count == DrawingStmt.OPERAND_INFINITE) {
         if (!command.equals("polygon"))
            throw new IllegalStateException("text has its own parser");

         List<Expr> arguments = new ArrayList<>();

         while (tokens.hasNext()) {
            arguments.add(drawingOperand());
         }

         if (arguments.size() < 6)
            throw new SyntaxError(lineNumber, "polygon needs three or more points");

         if (arguments.size() % 2 != 0)
            throw new SyntaxError(lineNumber, "polygon has a half point");

         return new DrawingStmt(command, arguments);
      }

      List<Expr> arguments = new ArrayList<>();

      for (int i = 0; i < count; i++) {
         if (!tokens.hasNext())
            throw new SyntaxError(lineNumber, "expected %d arguments for '%s'".formatted(count, command));

         arguments.add(drawingOperand());
      }

      if (tokens.hasNext())
         throw new SyntaxError(lineNumber, "too many arguments for '%s'".formatted(command));

      return new DrawingStmt(command, arguments);
   }

   private Expr drawingOperand() {
      if (preferDrawingNames && tokens.hasNext() && tokens.peek().equals("not"))
         return new VarExpr(tokens.next());
      return operand();
   }

   // ---- given: what kind of token is this? --------------------------------

   /** True for the seven operators of Tiny. */
   private boolean isOperator(String token) {
      return (extended ? OPERATORS : COURSE_OPERATORS).contains(token);
   }

   /** True for the words that Tiny keeps for itself. */
   private boolean isKeyword(String token) {
      return KEYWORDS.contains(token);
   }

   /**
    * True for a variable name: a letter, then letters, digits, or underscores; not
    * a keyword.
    */
   private boolean isName(String token) {
      if (token.isEmpty() || isKeyword(token) || !Character.isLetter(token.charAt(0)))
         return false;

      for (int i = 0; i < token.length(); i++) {
         char c = token.charAt(i);
         if (!Character.isLetterOrDigit(c) && c != '_')
            return false;
      }
      return true;
   }

   // ---- Steps 4 and 6: operand ::= NUMBER | IDENT | "(" expression ")" ---

   private Expr operand() {
      if (!tokens.hasNext())
         throw new SyntaxError(lineNumber, "the expression ends too soon");

      String token = tokens.next();

      if (extended && token.equals("&")) {
         if (!tokens.hasNext())
            throw new SyntaxError(lineNumber, "expected a variable name after '&'");

         String name = tokens.next();
         if (!isName(name))
            throw new SyntaxError(lineNumber, "expected a variable name after '&'");

         return new AddressExpr(name);
      } else if (extended && (token.equals("*") || token.equals("not") && isNotOperator()
            || token.equals("~") || token.equals("!")
            || token.equals("-") || token.equals("#") || token.equals("@")))
         return new UnaryExpr(token, operand());
      else if (extended && token.equals("[")) {
         List<Expr> elements = new ArrayList<>();
         while (tokens.hasNext() && !tokens.peek().equals("]"))
            elements.add(operand());

         if (!tokens.hasNext())
            throw new SyntaxError(lineNumber, "expected ']'");
         tokens.next();
         return new ArrayExpr(elements);
      }
      else if (token.equals("(")) {
         Expr inner = expression();

         if (!tokens.hasNext() || !tokens.next().equals(")"))
            throw new SyntaxError(lineNumber, "expected ')'");

         return inner;
      } else if (Tokenizer.isNumber(token))
         return new NumberExpr(token);
      else if (isName(token))
         return new VarExpr(token);

      throw new SyntaxError(lineNumber, "'%s' is not a number, a name, or '('".formatted(token));
   }

   private boolean isNotOperator() {
      if (!tokens.hasNext())
         return false;
      String next = tokens.peek();
      return !OPERATORS.contains(next) && !List.of("then", "do", ")", "]").contains(next);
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
