/**
 * Programs: the Tiny programs the supplied tests use, as text.
 * Supplied with the Final Project handout; do not change it.
 * RINGS and UNTIDY are the programs printed in the handout.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Programs {
   public static final String RINGS = """
      # rings.tiny -- a target of n rings, the largest drawn first
      size 300 300
      read n
      let r = n * 20
      let shade = 0
      while r > 0 do
        fill shade shade 255 100
        circle 150 150 r
        let r = r - 20
        let shade = shade + 40
      end
      stroke 200 0 0 100
      text 120 290 n rings
      """;

   /** untidy.tiny: odd spacing, a comment, a blank line, parentheses, an if in a while. */
   public static final String UNTIDY = String.join("\n", "# untidy.tiny -- a correct program that is hard to read",
         "      read width", "size   width 200", "let x = 10", "while x < ( width - 10 ) do", "        if x > 100 then",
         "fill 255 0 0 100", "   end", "rectangle x ( 190 - x ) 10 x", "", "    let x = x + 20", "  end",
         "text   10 20   a   bar   chart", "");

   /** rings.tiny with the "do" left off line 6. */
   public static final String BROKEN = """
      # broken.tiny -- rings.tiny with the 'do' left off line 6
      size 300 300
      read n
      let r = n * 20
      let shade = 0
      while r > 0
        fill shade shade 255 100
        circle 150 150 r
        let r = r - 20
        let shade = shade + 40
      end
      stroke 200 0 0 100
      text 120 290 n rings
      """;

   /** An if inside a while: the body of the if is numbered after its header. */
   public static final String NESTED = """
      read n
      let i = 0
      while i < n do
        read x
        if x > 9 then
          circle x 50 5
        end
        let i = i + 1
      end
      write i
      """;
}
