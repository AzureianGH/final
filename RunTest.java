import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Scanner;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.Test;

/**
 * RunTest: Milestone 2, running and drawing. A test runs a Tiny program on
 * a Machine and checks what the program wrote, or reads pixels back from
 * the Bitmap the program drew on. Supplied with the Final Project handout.
 *
 * A pixel is checked well inside a shape or well outside it, never on an
 * edge, and a color may be off by 2 in each of red, green, and blue,
 * because computers round the last step of drawing differently.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class RunTest {
   @Test
   public void ownTestAStrokeAndFillCanBeUsedForRectangleAndLine() {
      WritableImage image = picture("size 100 100\nstroke 0 255 0 100\nline 10 10 90 90\n"
                  + "fill 255 0 255 100\nrectangle 30 30 40 40\n",
            "");
      assertColor(image, 50, 50, 255, 0, 255);
      assertTrue(image.getPixelReader().getArgb(10, 10) != image.getPixelReader().getArgb(95, 95));
   }

   @Test
   public void offCanvasAndEmptyShapesDoNotPreventDrawing() {
      WritableImage image = picture("size 40 40\nrectangle -10 -10 -5 0\ncircle -20 -20 5\n"
            + "fill 255 0 0 100\nrectangle 10 10 20 20\n", "");
      assertColor(image, 20, 20, 255, 0, 0);
   }

   // ---- helpers -----------------------------------------------------------
   /** Runs a program that draws nothing, with this input, and returns what it wrote. */
   private static String written(String source, String input) {
      Machine machine = new Machine(new Scanner(input), new Bitmap());
      Parser.parse(source).run(machine);
      return machine.output();
   }

   /** Runs a program with this input and returns the picture it drew. */
   private static WritableImage picture(String source, String input) {
      Bitmap bitmap = new Bitmap();
      Parser.parse(source).run(new Machine(new Scanner(input), bitmap));
      return bitmap.image();
   }

   /** Checks that the pixel at (x, y) has this red, green, and blue, within 2 each. */
   private static void assertColor(WritableImage image, int x, int y, int red, int green, int blue) {
      int argb = image.getPixelReader().getArgb(x, y);
      int r = (argb >> 16) & 255;
      int g = (argb >> 8) & 255;
      int b = argb & 255;
      assertTrue(Math.abs(r - red) <= 2 && Math.abs(g - green) <= 2 && Math.abs(b - blue) <= 2,
            "pixel (" + x + "," + y + ") is (" + r + "," + g + "," + b + "), expected (" + red + "," + green + ","
                  + blue + ")");
   }

   private static void assertWhite(WritableImage image, int x, int y) {
      assertColor(image, x, y, 255, 255, 255);
   }

   // ---- values -------------------------------------------------------------
   @Test
   public void letGivesAVariableAValueAndWriteWritesIt() {
      assertEquals("7\n", written("let a = 7\nwrite a\n", ""));
      assertEquals("7\n12\n", written("let a = 7\nwrite a\nlet a = a + 5\nwrite a\n", ""));
   }

   @Test
   public void arithmeticGroupsLeftToRight() {
      assertEquals("20\n", written("write 2 + 3 * 4\n", ""));
      assertEquals("14\n", written("write 2 + ( 3 * 4 )\n", ""));
      assertEquals("-4\n", written("write 10 - 7 - 7\n", ""));
   }

   @Test
   public void divisionDropsTheRemainder() {
      assertEquals("3\n", written("write 7 / 2\n", ""));
      assertEquals("-3\n", written("write -7 / 2\n", ""));
   }

   @Test
   public void aComparisonIsOneForTrueAndZeroForFalse() {
      assertEquals("1\n0\n1\n0\n", written("write 3 < 5\nwrite 3 > 5\nwrite 4 == 4\nwrite 4 == 5\n", ""));
   }

   @Test
   public void readTakesTheNumbersOfTheInputInOrder() {
      assertEquals("6\n", written("read a\nread b\nwrite a - b\n", "10 4"));
      assertEquals("-6\n", written("read a\nread b\nwrite a - b\n", "4\n10\n"));
   }

   @Test
   public void anIfRunsItsBodyOnlyWhenItsConditionIsNotZero() {
      String source = "read x\nif x > 9 then\n  write 1\nend\nwrite 2\n";
      assertEquals("1\n2\n", written(source, "10"));
      assertEquals("2\n", written(source, "9"));
      assertEquals("5\n", written("if 5 then\n  write 5\nend\n", ""));
   }

   @Test
   public void aWhileRepeatsItsBodyUntilItsConditionIsZero() {
      String source = "read n\nlet sum = 0\nlet i = 1\nwhile i < ( n + 1 ) do\n  let sum = sum + i\n  let i = i + "
                      + "1\nend\nwrite sum\n";
      assertEquals("15\n", written(source, "5"));
      assertEquals("0\n", written(source, "0"));
   }

   @Test
   public void aLoopInsideALoopRunsInFullEachTime() {
      String source = "let count = 0\nlet i = 0\nwhile i < 3 do\n  let j = 0\n  while j < 4 do\n"
            + "    let count = count + 1\n    let j = j + 1\n  end\n  let i = i + 1\nend\nwrite count\n";
      assertEquals("12\n", written(source, ""));
   }

   // ---- runtime errors -----------------------------------------------------
   @Test
   public void aVariableWithNoValueIsARuntimeError() {
      RunError e = assertThrows(RunError.class, () -> written("let a = 1\nwrite a + b\n", ""));
      assertTrue(e.getMessage().startsWith("runtime error: "), e.getMessage());
   }

   @Test
   public void dividingByZeroIsARuntimeError() {
      RunError e = assertThrows(RunError.class, () -> written("read a\nwrite 10 / a\n", "0"));
      assertTrue(e.getMessage().startsWith("runtime error: "), e.getMessage());
   }

   @Test
   public void drawingBeforeSizeAndASecondSizeAreRuntimeErrors() {
      assertThrows(RunError.class, () -> written("circle 50 50 20\n", ""));
      assertThrows(RunError.class, () -> written("size 100 100\nsize 100 100\n", ""));
   }

   // ---- drawing ------------------------------------------------------------
   @Test
   public void sizeMakesAWhiteCanvasOfThatSize() {
      WritableImage image = picture("read w\nsize w ( w / 2 )\n", "120");
      assertEquals(120, (int) image.getWidth());
      assertEquals(60, (int) image.getHeight());
      assertWhite(image, 0, 0);
      assertWhite(image, 119, 59);
   }

   @Test
   public void aCircleIsCenteredOnItsPointAndFilledWithTheFillColor() {
      WritableImage image = picture("size 100 100\nfill 255 0 0 100\ncircle 50 50 20\n", "");
      assertColor(image, 50, 50, 255, 0, 0); // the center
      assertColor(image, 36, 50, 255, 0, 0); // near the left edge, inside
      assertColor(image, 50, 64, 255, 0, 0); // near the bottom edge, inside
      assertWhite(image, 50, 76); // below the circle
      assertWhite(image, 76, 76); // where a circle drawn from its corner would be
   }

   @Test
   public void aRectangleStartsAtItsTopLeftCorner() {
      WritableImage image = picture("size 100 100\nfill 0 128 0 100\nrectangle 20 30 40 10\n", "");
      assertColor(image, 40, 35, 0, 128, 0);
      assertColor(image, 23, 33, 0, 128, 0);
      assertColor(image, 57, 37, 0, 128, 0);
      assertWhite(image, 40, 25);
      assertWhite(image, 40, 45);
      assertWhite(image, 65, 35);
   }

   @Test
   public void aPolygonIsFilledBetweenItsPoints() {
      WritableImage image = picture("size 100 100\nfill 255 200 0 100\npolygon 10 90 50 10 90 90\n", "");
      assertColor(image, 50, 60, 255, 200, 0);
      assertColor(image, 50, 85, 255, 200, 0);
      assertWhite(image, 15, 30);
      assertWhite(image, 85, 30);
   }

   @Test
   public void aLineIsDrawnInTheStrokeColorAndNowhereElse() {
      WritableImage image = picture("size 100 100\nstroke 0 0 255 100\nline 10 50 90 50\n", "");
      int argb = image.getPixelReader().getArgb(50, 50);
      int red = (argb >> 16) & 255;
      int blue = argb & 255;
      assertTrue(blue >= 253 && red <= 140, "pixel (50,50) should be blue, and is red " + red + ", blue " + blue);
      assertWhite(image, 50, 45);
      assertWhite(image, 50, 55);
      assertWhite(image, 95, 50);
   }

   @Test
   public void aColorStaysUntilItIsChanged() {
      WritableImage image = picture("size 120 40\nfill 255 0 0 100\ncircle 20 20 10\ncircle 60 20 10\n"
                  + "fill 0 0 255 100\ncircle 100 20 10\n",
            "");
      assertColor(image, 20, 20, 255, 0, 0);
      assertColor(image, 60, 20, 255, 0, 0);
      assertColor(image, 100, 20, 0, 0, 255);
   }

   @Test
   public void opacityIsAPercentage() {
      WritableImage image = picture("size 100 100\nfill 0 0 255 50\nrectangle 10 10 80 80\n"
                  + "fill 0 0 255 0\nstroke 0 0 0 0\nrectangle 0 0 5 5\n",
            "");
      assertColor(image, 50, 50, 128, 128, 255); // half blue over white
      assertWhite(image, 2, 2); // opacity 0 is invisible
   }

   @Test
   public void aColorNumberOutOfRangeIsPulledBackIntoRange() {
      WritableImage image = picture("size 100 100\nfill 300 -20 0 250\nrectangle 10 10 80 80\n", "");
      assertColor(image, 50, 50, 255, 0, 0);
   }

   @Test
   public void theWordsOfATextAreWrittenNotLookedUp() {
      WritableImage image = picture("size 200 100\nlet x = 20\ntext x 50 y is not a variable\n", "");
      assertWhite(image, 100, 90); // the program ran; the text is above this pixel
   }

   @Test
   public void theHandoutsRingsProgramWithFiveRings() {
      WritableImage image = picture(Programs.RINGS, "5");
      assertEquals(300, (int) image.getWidth());
      assertEquals(300, (int) image.getHeight());
      assertColor(image, 150, 150, 160, 160, 255); // the smallest ring, drawn last
      assertColor(image, 150, 120, 120, 120, 255);
      assertColor(image, 150, 100, 80, 80, 255);
      assertColor(image, 150, 80, 40, 40, 255);
      assertColor(image, 150, 60, 0, 0, 255); // the largest ring, drawn first
      assertWhite(image, 150, 40);
      assertWhite(image, 10, 10);
   }

   @Test
   public void theHandoutsUntidyProgramDrawsTheSameBarsAsItsPrettyPrint() {
      for (String source : new String[] {Programs.UNTIDY, Parser.parse(Programs.UNTIDY).prettyPrint()}) {
         WritableImage image = picture(source, "200");
         assertEquals(200, (int) image.getWidth());
         assertColor(image, 115, 130, 255, 0, 0); // the first red bar, at x = 110
         assertColor(image, 175, 100, 255, 0, 0); // the last bar, at x = 170
         assertWhite(image, 95, 150); // a bar left of 100 is filled white
         assertWhite(image, 105, 150); // between two bars
         assertWhite(image, 185, 100); // no bar at x = 190
      }
   }
}
