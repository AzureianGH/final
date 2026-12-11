/**
 * SyntaxError: thrown by the parser when a line of Tiny is not a statement.
 * Supplied with the Final Project handout; do not change it. The message
 * begins "line N: syntax error"; the parser may add what it expected.
 */
public class SyntaxError extends RuntimeException {
   public SyntaxError( int line, String detail ) {
      super( "line " + line + ": syntax error" + ( detail == null ? "" : " (" + detail + ")" ) );
   }
}
