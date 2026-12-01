import java.util.Set;

/**
 * BinaryExpr: an operator and its two operands, each one a tree.
 * Lab 13, Step 3. Add the name of every member of your team here.
 */
public class BinaryExpr extends Expr {
   private final Expr left;
   private final String operator;
   private final Expr right;

   public BinaryExpr( Expr left, String operator, Expr right ) {
      this.left = left;
      this.operator = operator;
      this.right = right;
   }

   /** The left operand, the operator, and the right operand, as Tiny text. */
   @Override
   public String show( ) {
      return left.show( ) + " " + operator + " " + right.show( );
   }

   /** The operator's line, then each operand's lines, one level deeper. */
   @Override
   public String tree( int depth ) {
      return indent( depth ) + "binary " + operator + "\n"
           + left.tree( depth + 1 )
           + right.tree( depth + 1 );
   }

   /** The variables of the left operand, then those of the right. */
   @Override
   public void collectVars( Set<String> out ) {
      left.collectVars( out );
      right.collectVars( out );
   }
}
