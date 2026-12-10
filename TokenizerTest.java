import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * TokenizerTest: the Tokenizer class the handout describes, as the parser needs it.
 * Supplied with the Final Project handout. Run before writing the parser.
 * The Tokenizer itself is given with Lab 13.
 */
public class TokenizerTest {
   @Test
   public void splitsAStatementIntoItsWords( ) {
      Tokenizer t = new Tokenizer( "while r > 0 do" );
      assertEquals( "while", t.peek( ) );          // looking does not take
      assertEquals( "while", t.peek( ) );
      assertEquals( "while", t.next( ) );
      assertEquals( "r", t.peek( ) );
      assertEquals( "r", t.next( ) );
      assertEquals( ">", t.next( ) );
      assertEquals( "0", t.next( ) );
      assertEquals( "do", t.next( ) );
      assertFalse( t.hasNext( ) );
   }

   @Test
   public void ignoresRepeatedAndLeadingSpaces( ) {
      Tokenizer t = new Tokenizer( "   line   0 0  ( x + 10 ) y " );
      String[] expected = { "line", "0", "0", "(", "x", "+", "10", ")", "y" };
      for ( String word : expected ) {
         assertTrue( t.hasNext( ) );
         assertEquals( word, t.next( ) );
      }
      assertFalse( t.hasNext( ) );
   }

   @Test
   public void separatesAttachedParentheses( ) {
      Tokenizer t = new Tokenizer( "((3 + -4))x" );
      String[] expected = { "(", "(", "3", "+", "-4", ")", ")", "x" };
      for ( String token : expected ) {
         assertEquals( token, t.peek( ) );
         assertEquals( token, t.next( ) );
      }
      assertFalse( t.hasNext( ) );
   }

   @Test
   public void anEmptyLineHasNoTokens( ) {
      assertFalse( new Tokenizer( "" ).hasNext( ) );
      assertFalse( new Tokenizer( "      " ).hasNext( ) );
      assertThrows( NoSuchElementException.class, ( ) -> new Tokenizer( "   " ).peek( ) );
      assertThrows( NoSuchElementException.class, ( ) -> new Tokenizer( "" ).next( ) );
      Tokenizer t = new Tokenizer( "end" );
      t.next( );
      assertThrows( NoSuchElementException.class, ( ) -> t.next( ) );    // the one token is gone
   }

   @Test
   public void knowsANumberFromAName( ) {
      assertTrue( Tokenizer.isNumber( "0" ) );
      assertTrue( Tokenizer.isNumber( "42" ) );
      assertTrue( Tokenizer.isNumber( "-7" ) );
      assertFalse( Tokenizer.isNumber( "count" ) );
      assertFalse( Tokenizer.isNumber( "==" ) );
      assertFalse( Tokenizer.isNumber( "-" ) );
   }
}
