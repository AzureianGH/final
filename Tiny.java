import java.util.List;

/**
 * Tiny: the driver of the Final Project, as far as Lab 13 takes it.
 * java Tiny --expr "2 + ( 3 * 4 )" parses one expression and prints its
 * tree. The other options are Milestone 1 and Milestone 2 of the project.
 * Nathan hornby, Izzy Meyers, Noah Merlin, Carter Johnston
 */
public class Tiny {
   public static void main( String[] args ) {
      // if ( args.length == 2 && args[ 0 ].equals( "--expr" ) ) {
      //    try {
      //       Expr tree = Parser.parseExpression( args[ 1 ] );
      //       if ( tree == null ) {
      //          System.out.println( "no tree yet: operand( ) returned null" );
      //       } else {
      //          System.out.print( tree.tree( 0 ) );
      //       }
      //    } catch ( SyntaxError e ) {
      //       System.out.println( e.getMessage( ) );
      //    }
      // } else {
      //    System.out.println( "usage: java Tiny --expr \"2 + ( 3 * 4 )\"" );
      // }

      Stmt let = Parser.parseStmt("let varTest = (3 + 2)");

      System.out.println(let.show());
   }

   /** Milestone 2 of the project. It is here so that DefUseTest compiles. */
   public static String defUseTable( List<Stmt> statements ) {
      return "";
   }
}
