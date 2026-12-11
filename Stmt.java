import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Stmt: the top of the statement half of the abstract syntax tree.
 * Supplied with the Final Project handout; do not change it. Every kind
 * of statement (let, read, write, if, while, and the drawing commands)
 * extends this class.
 *
 * Milestone 1 uses show( ), tree( ), and prettyPrint( ). Milestone 2 numbers the statements
 * with number( ) and asks each one for def( ) and use( ); getParent( )
 * reports the if or while that encloses a statement. Milestone 2 also
 * runs the program: every kind of statement overrides run( ).
 */
public abstract class Stmt {
   private int number = 0;        // 1, 2, 3, ... in order of appearance; 0 until numbered
   private Stmt parent = null;    // the if or while whose body holds this statement, or null

   /** The statement's number, once number( ) has run. */
   public int getNumber( ) {
      return number;
   }

   /** The if or while that encloses this statement, or null at the top level. */
   public Stmt getParent( ) {
      return parent;
   }

   /** The statement as Tiny text on one line, without its body: "while r > 0". */
   public abstract String show( );

   /** The subtree as indented text, one node per line, two spaces per level. */
   public abstract String tree( int depth );

   /**
    * The statement as tidy Tiny source text: indented two spaces per level
    * of depth, every line ending in a newline. This version is right for a
    * statement that fits on one line. An if or while overrides it to list
    * its header, then its body one level deeper, then its end line.
    */
   public String prettyPrint( int depth ) {
      return indent( depth ) + show( ) + "\n";
   }

   /** The variable this statement defines, or null if it defines none. */
   public abstract String def( );

   /** The variables this statement uses, in order of appearance; empty by default. */
   public Set<String> use( ) {
      return new LinkedHashSet<>( );
   }

   /**
    * Gives this statement the next number and records what encloses it.
    * An if or while overrides this to number its body after itself.
    */
   public void number( List<Stmt> order, Stmt enclosing ) {
      parent = enclosing;
      order.add( this );
      number = order.size( );
   }

   /**
    * Carries this statement out on a machine: the statement reads and
    * changes the machine's variables, input, output, colors, and bitmap.
    * Every kind of statement overrides this in Milestone 2. Until a class
    * does, running it stops the program with this message.
    */
   public void run( Machine machine ) {
      throw new UnsupportedOperationException( "run( ) is not written yet in " + getClass( ).getName( ) );
   }

   /** Two spaces per level of depth. */
   protected static String indent( int depth ) {
      return "  ".repeat( depth );
   }
}
