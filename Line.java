import javafx.scene.canvas.GraphicsContext;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Line extends Shape {
    private Position secondPosition;

    public Line(Position position, Position secondPosition, RGBA stroke) {
        super(position, new Style(stroke, null));
        this.secondPosition = secondPosition;
    }

    public double area() {
        return 0.0;
    }

    // line from (x1,y1) to (x2,y2) stroke C
    @Override
    public String toString() {
        return "line from %s to %s %s".formatted(position, secondPosition, style);
    }

    @Override
    public boolean fitsIn(Size canvasSize) {
        return position.x >= 0 && position.x <= canvasSize.width
            && position.y >= 0 && position.y <= canvasSize.height
            && secondPosition.x >= 0 && secondPosition.x <= canvasSize.width
            && secondPosition.y >= 0 && secondPosition.y <= canvasSize.height;
    }

    @Override
    public boolean isEmpty() {
        return position.x == secondPosition.x
                && position.y == secondPosition.y;
    }

    @Override
    public void draw() {
        System.out.println(this);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(style.stroke.toColor());
        gc.strokeLine(position.x, position.y, secondPosition.x, secondPosition.y);
    }
}