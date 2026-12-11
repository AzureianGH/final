import java.util.Set;

/**
 * Expr: the top of the expression half of the abstract syntax tree.
 * Supplied with the Final Project handout; do not change it. Every kind
 * of expression node (a number, a variable, an operator with two operands)
 * extends this class.
 */
public abstract class Expr {
   /**
    * The expression as Tiny text on one line, for example "r - 20". The tree
    * holds no parentheses, so an operator node puts them back around a right
    * operand that is itself an operator node: "x + ( dx * step )". (A drawing
    * command puts them back around an argument that is an operator node; that
    * is the command's job, in its own show( ).)
    */
   public abstract String show( );

   /** The subtree as indented text, one node per line, two spaces per level. */
   public abstract String tree( int depth );

   /** Adds every variable name in this expression to out, in order of appearance. */
   public abstract void collectVars( Set<String> out );

   /**
    * The value of this expression on a machine, a whole number. A variable's
    * value comes from machine.get( name ). Every kind of expression overrides
    * this in Milestone 2. Until a class does, asking stops the program with
    * this message.
    */
   public int value( Machine machine ) {
      throw new UnsupportedOperationException( "value( ) is not written yet in " + getClass( ).getName( ) );
   }

   /** Two spaces per level of depth. */
   protected static String indent( int depth ) {
      return "  ".repeat( depth );
   }
}
