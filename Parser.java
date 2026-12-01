import java.util.List;

/**
 * Parser: turns Tiny text into a tree. Lab 13 writes the part that parses
 * one expression; Milestone 1 of the Final Project adds the statements.
 * Add the name of every member of your team here.
 */
public class Parser {
   private Tokenizer tokens;       // the tokens of the line being parsed
   private int lineNumber = 0;     // for error messages; parse( ) will set it

   /** Parses one expression, given as text such as "2 + ( 3 * 4 )". */
   public static Expr parseExpression( String text ) {
      Parser parser = new Parser( );
      parser.tokens = new Tokenizer( text );
      Expr tree = parser.expression( );
      // Step 7: a token may be left over
      return tree;
   }

   /** Parses a whole Tiny program. Milestone 1 of the Final Project. */
   public static Program parse( String source ) {
      throw new UnsupportedOperationException( "Parser.parse is not written yet" );
   }

   // ---- Steps 4 and 6: operand ::= NUMBER | IDENT | "(" expression ")" ---

   private Expr operand( ) {
      if ( !tokens.hasNext( ) ) {
         throw new SyntaxError( lineNumber, "the expression ends too soon" );
      }
      String token = tokens.next( );
      // YOUR CODE HERE (Step 6): the token is "("
      if ( Tokenizer.isNumber( token ) ) {
         return new NumberExpr( token );
      }
      if ( isName( token ) ) {
         return new VarExpr( token );
      }
      throw new SyntaxError( lineNumber,
            "'" + token + "' is not a number, a name, or '('" );
   }

   // ---- Step 5: expression ::= operand ( operator operand )* -------------

   private Expr expression( ) {
      return operand( );      // Step 5 replaces this line with the loop
   }

   // ---- given: what kind of token is this? --------------------------------

   /** True for the seven operators of Tiny. */
   private static boolean isOperator( String token ) {
      return token.equals( "+" ) || token.equals( "-" ) || token.equals( "*" )
          || token.equals( "/" ) || token.equals( "<" ) || token.equals( ">" )
          || token.equals( "==" );
   }

   /** True for the words that Tiny keeps for itself. */
   private static boolean isKeyword( String token ) {
      return List.of( "let", "read", "write", "if", "then", "while", "do", "end",
                      "size", "fill", "stroke", "line", "circle", "rectangle",
                      "polygon", "text" ).contains( token );
   }

   /** True for a variable name: a letter, then letters, digits, or underscores; not a keyword. */
   private static boolean isName( String token ) {
      if ( token.isEmpty( ) || isKeyword( token ) || !Character.isLetter( token.charAt( 0 ) ) ) {
         return false;
      }
      for ( int i = 0; i < token.length( ); i++ ) {
         char c = token.charAt( i );
         if ( !Character.isLetterOrDigit( c ) && c != '_' ) {
            return false;
         }
      }
      return true;
   }
}
