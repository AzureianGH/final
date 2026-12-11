/** Internal control transfer caught by the nearest enclosing while.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
class LoopControl extends RuntimeException {
   final boolean isBreak;

   LoopControl(boolean isBreak) {
      super(null, null, false, false);
      this.isBreak = isBreak;
   }
}
