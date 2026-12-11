import java.util.ArrayList;
import java.util.List;

/**
 * Program: the root of the abstract syntax tree, a list of statements.
 * Supplied with the Final Project handout; do not change it.
 */
public class Program {
   private final List<Stmt> body;

   public Program( List<Stmt> body ) {
      this.body = body;
   }

   /** The whole tree as text: the --ast output. */
   public String tree( ) {
      StringBuilder out = new StringBuilder( "program\n" );
      for ( Stmt s : body ) {
         out.append( s.tree( 1 ) );
      }
      return out.toString( );
   }

   /** The whole program as tidy Tiny source text: the --pretty output. */
   public String prettyPrint( ) {
      StringBuilder out = new StringBuilder( );
      for ( Stmt s : body ) {
         out.append( s.prettyPrint( 0 ) );
      }
      return out.toString( );
   }

   /** Runs the program on a machine: every top-level statement, in order. */
   public void run( Machine machine ) {
      for ( Stmt s : body ) {
         s.run( machine );
      }
   }

   /** Every statement in order of appearance, numbered 1, 2, 3, ... (bodies included). */
   public List<Stmt> statements( ) {
      List<Stmt> order = new ArrayList<>( );
      for ( Stmt s : body ) {
         s.number( order, null );
      }
      return order;
   }
}
