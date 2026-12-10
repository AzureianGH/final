import java.util.NoSuchElementException;

/**
 * Tokenizer: hands back the tokens of one line of text, one at a time,
 * from left to right.
 * Given complete with Lab 13. It has the constructor and the four methods
 * that the Final Project handout describes.
 */
public class Tokenizer {
   private String source;   // the line being split
   private int pos;         // the index of the next character not yet read

   /** Makes a tokenizer for one line of text. Nothing has been read yet. */
   public Tokenizer( String line ) {
      source = line;
      pos = 0;
   }

   /** True if at least one token of the line has not been returned yet. */
   public boolean hasNext( ) {
      while ( pos < source.length( )
              && Character.isWhitespace( source.charAt( pos ) ) ) {
         pos++;
      }
      return pos < source.length( );
   }

   /**
    * Returns the next token without moving past it: the same token is
    * still the next one afterward. Throws NoSuchElementException if no
    * token remains.
    */
   public String peek( ) {
      if ( !hasNext( ) ) {
         throw new NoSuchElementException( "no token remains" );
      }
      if ( source.charAt( pos ) == '(' || source.charAt( pos ) == ')' ) {
         return source.substring( pos, pos + 1 );
      }
      int end = pos;
      while ( end < source.length( )
              && !Character.isWhitespace( source.charAt( end ) )
              && source.charAt( end ) != '(' && source.charAt( end ) != ')' ) {
         end++;
      }
      return source.substring( pos, end );
   }

   /**
    * Returns the next token and moves past it. Throws
    * NoSuchElementException if no token remains.
    */
   public String next( ) {
      String token = peek( );
      pos = pos + token.length( );
      return token;
   }

   /** True if the token is an integer, such as 42 or -7. */
   public static boolean isNumber( String token ) {
      int i = 0;
      if ( token.startsWith( "-" ) ) {
         i = 1;
      }
      if ( i >= token.length( ) ) {
         return false;          // "" and "-" are not numbers
      }
      for ( ; i < token.length( ); i++ ) {
         if ( !Character.isDigit( token.charAt( i ) ) ) {
            return false;
         }
      }
      return true;
   }
}
