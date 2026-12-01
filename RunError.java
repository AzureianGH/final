/**
 * RunError: thrown when a Tiny program that parsed correctly cannot go on
 * running: a variable with no value, a division by zero, a read with no
 * input left, a drawing command before size. Supplied with the Final
 * Project handout; do not change it. The message begins "runtime error: ".
 */
public class RunError extends RuntimeException {
   public RunError( String detail ) {
      super( "runtime error: " + detail );
   }
}
