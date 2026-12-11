/** Internal control transfer caught by the nearest enclosing while. */
class LoopControl extends RuntimeException {
   final boolean isBreak;

   LoopControl(boolean isBreak) {
      super(null, null, false, false);
      this.isBreak = isBreak;
   }
}
