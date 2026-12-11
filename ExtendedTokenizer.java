/** Adds attached-parenthesis support without changing the course tokenizer.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class ExtendedTokenizer extends Tokenizer {
   private final Tokenizer source;
   private String remaining = "";

   public ExtendedTokenizer(String line) {
      super("");
      source = new Tokenizer(line);
   }

   @Override
   public boolean hasNext() {
      return !remaining.isEmpty() || source.hasNext();
   }

   @Override
   public String peek() {
      return firstPart(remaining.isEmpty() ? source.peek() : remaining);
   }

   @Override
   public String next() {
      if (remaining.isEmpty())
         remaining = source.next();
      String token = firstPart(remaining);
      remaining = remaining.substring(token.length());
      return token;
   }

   private static String firstPart(String word) {
      int end = 0;
      if (word.charAt(0) == '(' || word.charAt(0) == ')')
         return word.substring(0, 1);
      while (end < word.length() && word.charAt(end) != '(' && word.charAt(end) != ')')
         end++;
      return word.substring(0, end);
   }

   public String nextWord() {
      if (remaining.isEmpty())
         return source.next();
      String word = remaining;
      remaining = "";
      return word;
   }
}
