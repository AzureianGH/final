import javafx.scene.canvas.GraphicsContext;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Rect extends Shape {
    private Size size;

    public Rect(Position position, Size size, Style style) {
        super(position, style);
        this.size = size;
    }

    public double area() {
        return size.width * size.height;
    }

    // rectangle wxh at (x,y) fill C stroke C
    @Override
    public String toString() {
        return "rectangle %s at %s %s".formatted(size, position, style);
    }

    @Override
    public boolean fitsIn(Size canvasSize) {
        return position.x >= 0
            && position.y >= 0
            && position.x + size.width <= canvasSize.width
                && position.y + size.height <= canvasSize.height;
    }

    @Override
    public boolean isEmpty() {
        return size.width == 0 || size.height == 0;
    }

    @Override
    public void draw() {
        System.out.println(this);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(style.stroke.toColor());
        gc.setFill(style.fill.toColor());
        gc.fillRect(position.x, position.y, size.width, size.height);
        gc.strokeRect(position.x, position.y, size.width, size.height);
    }
}