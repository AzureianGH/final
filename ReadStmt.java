import java.util.Set;

public class ReadStmt extends Stmt {
   private final String lValue;

   public ReadStmt( String lValue ) {
      this.lValue = lValue;
   }

   @Override
   public String show( ) {
      return "read " + lValue;
   }

   @Override
   public String tree( int depth ) {
      return indent( depth ) + show( ) + "\n";
   }

   @Override
   public String def( ) {
      return lValue;
   }

   @Override
   public Set<String> use( ) {
      return Set.of( );
   }

   @Override
   public void run( Machine machine ) {
      machine.set( lValue, machine.read( ) );
   }
}
