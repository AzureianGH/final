import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Machine: everything a Tiny program has while it runs.
 *
 * A machine holds the variables and their values, the input the program
 * reads from, the output it has written, the current fill and stroke
 * colors, the bitmap it draws on, and addresses of variables. Every statement
 * is run with the same machine, so what one statement changes, the next sees.
 */
public class Machine {
   private final Map<String, Integer> variables = new LinkedHashMap<>();
   private final Map<String, Integer> addresses = new LinkedHashMap<>();
   private final Map<Integer, String> addressNames = new LinkedHashMap<>();
   private final List<int[]> arrays = new ArrayList<>();
   private final Scanner input;
   private final StringBuilder output = new StringBuilder();
   private final Bitmap bitmap;
   private int[] fill = {255, 255, 255, 100}; // red, green, blue, opacity: white
   private int[] stroke = {0, 0, 0, 100}; // black

   /** A machine that reads from input and draws on bitmap. */
   public Machine(Scanner input, Bitmap bitmap) {
      this.input = input;
      this.bitmap = bitmap;
   }

   /** The value of a variable. A variable that was never given a value is a runtime error. */
   public int get(String name) {
      if (!variables.containsKey(name))
         throw new RunError(name + " has no value");

      return variables.get(name);
   }

   /** Gives a variable a value, replacing the value it had. */
   public void set(String name, int value) {
      variables.put(name, value);
   }

   /** Returns a stable, nonzero address, even for an as-yet uninitialized variable. */
   public int addressOf(String name) {
      Integer address = addresses.get(name);
      if (address != null)
         return address;

      if (addresses.size() == Integer.MAX_VALUE)
         throw new RunError("out of addresses");

      int next = addresses.size() + 1;
      addresses.put(name, next);
      addressNames.put(next, name);
      return next;
   }

   private String addressName(int address) {
      String name = addressNames.get(address);
      if (name == null)
         throw new RunError("invalid address %d".formatted(address));

      return name;
   }

   public int load(int address) {
      return get(addressName(address));
   }

   public void store(int address, int value) {
      set(addressName(address), value);
   }

   public int newArray(int[] elements) {
      if (arrays.size() == Integer.MAX_VALUE)
         throw new RunError("out of array references");

      arrays.add(elements.clone());
      return -arrays.size();
   }

   public int newArray(int length) {
      if (length < 0)
         throw new RunError("negative array length");
      return newArray(new int[length]);
   }

   private int[] array(int reference) {
      int index = ~reference;
      if (reference >= 0 || index >= arrays.size())
         throw new RunError("invalid array reference %d".formatted(reference));
      return arrays.get(index);
   }

   private int[] arrayElement(int reference, int index) {
      int[] values = array(reference);
      if (index < 0 || index >= values.length)
         throw new RunError("array index %d out of bounds for length %d".formatted(index, values.length));
      return values;
   }

   public int arrayLength(int reference) {
      return array(reference).length;
   }

   public int arrayGet(int reference, int index) {
      return arrayElement(reference, index)[index];
   }

   public void arraySet(int reference, int index, int value) {
      arrayElement(reference, index)[index] = value;
   }

   /** The next whole number of the input. No number left is a runtime error. */
   public int read() {
      if (!input.hasNextInt())
         throw new RunError("read found no number in the input");

      return input.nextInt();
   }

   /** Writes a value on a line of its own. */
   public void write(int value) {
      output.append(value).append("\n");
   }

   public void write(String value) {
      output.append(value).append("\n");
   }

   /** Everything written so far. */
   public String output() {
      return output.toString();
   }

   /** The bitmap this program draws on. */
   public Bitmap bitmap() {
      return bitmap;
   }

   /** The fill color: red, green, blue (0 to 255) and opacity (0 to 100). */
   public int[] getFill() {
      return fill.clone();
   }

   /** The stroke color: red, green, blue (0 to 255) and opacity (0 to 100). */
   public int[] getStroke() {
      return stroke.clone();
   }

   /** Sets the fill color. A number out of range is pulled back to the nearest end of its range. */
   public void setFill(int red, int green, int blue, int opacity) {
      fill = color(red, green, blue, opacity);
   }

   /** Sets the stroke color. A number out of range is pulled back to the nearest end of its range. */
   public void setStroke(int red, int green, int blue, int opacity) {
      stroke = color(red, green, blue, opacity);
   }

   private static int[] color(int red, int green, int blue, int opacity) {
      return new int[] {clamp(red, 255), clamp(green, 255), clamp(blue, 255), clamp(opacity, 100)};
   }

   private static int clamp(int value, int most) {
      return Math.max(0, Math.min(most, value));
   }
}
