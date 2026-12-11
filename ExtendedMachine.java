import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Extension state for pointers, arrays, and string output.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ExtendedMachine extends Machine {
   private final Map<String, Integer> addresses = new LinkedHashMap<>();
   private final Map<Integer, String> addressNames = new LinkedHashMap<>();
   private final List<int[]> arrays = new ArrayList<>();
   private final StringBuilder output = new StringBuilder();

   public ExtendedMachine(Scanner input, Bitmap bitmap) {
      super(input, bitmap);
   }

   public static ExtendedMachine require(Machine machine) {
      if (machine instanceof ExtendedMachine extended)
         return extended;
      throw new RunError("this feature requires an ExtendedMachine");
   }

   @Override
   public void write(int value) {
      output.append(value).append("\n");
   }

   public void write(String value) {
      output.append(value).append("\n");
   }

   @Override
   public String output() {
      return output.toString();
   }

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
}
