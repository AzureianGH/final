import javafx.scene.canvas.GraphicsContext;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Text extends Shape {
    private String text = "";

    public Text(Position position, String text, RGBA stroke) {
        super(position, new Style(stroke, null));
        this.text = text;
    }

    public double area() {
        return 0.0;
    }

    // text "string" at (x,y) stroke C
    @Override
    public String toString() {
        return "text \"%s\" at %s %s".formatted(text, position, style);
    }

    @Override
    public boolean fitsIn(Size canvasSize) {
        return position.x >= 0 && position.x <= canvasSize.width
            && position.y >= 0
                && position.y <= canvasSize.height;
    }

    @Override
    public boolean isEmpty() {
        return text == null || text.isEmpty();
    }

    @Override
    public void draw() {
        System.out.println(this);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setFill(style.stroke.toColor());
        gc.fillText(text, position.x, position.y);
    }
}