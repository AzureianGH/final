import javafx.scene.paint.Color;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class RGBA {
    public static final RGBA TRANSPARENT = new RGBA(0, 0, 0, 0.0f);
    public static final RGBA WHITE = new RGBA(255, 255, 255, 1.0f);
    public static final RGBA BLACK = new RGBA(0, 0, 0, 1.0f);
    public static final RGBA RED = new RGBA(255, 0, 0, 1.0f);
    public static final RGBA GREEN = new RGBA(0, 255, 0, 1.0f);
    public static final RGBA BLUE = new RGBA(0, 0, 255, 1.0f);

    public int R;
    public int G;
    public int B;
    public float A;

    private static void validate(int value, String channel) {
        if (value > 255 || value < 0)
            throw new InvalidChannelException(value, channel);
    }

    private static void validate(float alpha) {
        if (alpha > 1.0 || alpha < 0.0)
            throw new InvalidChannelException(alpha);
    }

    public RGBA(int R, int G, int B, float A) {

        validate(R, "Red");
        validate(G, "Green");
        validate(B, "Blue");
        validate(A);

        this.R = R;
        this.G = G;
        this.B = B;
        this.A = A;
    }

    public RGBA() {
        this.R = 0;
        this.G = 0;
        this.B = 0;
        this.A = 1.0f;
    }

    public Color toColor()
    {
        return Color.rgb(R, G, B, A);
    }

    public String toString() {
        return "(%d,%d,%d,%s)".formatted(R, G, B, A);
    }
}
