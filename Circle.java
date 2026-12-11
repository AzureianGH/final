import javafx.scene.canvas.GraphicsContext;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Circle extends Shape {
    private double radius;

    public Circle(Position position, double radius, Style style) {
        super(position, style);
        this.radius = radius;
    }

    public double area() {
        return Math.PI * (radius * radius); // pi * r^2
    }

    // circle radius r at (x,y) fill C stroke C
    @Override
    public String toString() {
        return "circle radius %s at %s %s".formatted(radius, position, style);
    }

    @Override
    public boolean fitsIn(Size canvasSize) {
        return position.x - radius >= 0
                && position.y - radius >= 0
                && position.x + radius <= canvasSize.width
                && position.y + radius <= canvasSize.height;
    }

    @Override
    public boolean isEmpty() {
        return radius <= 0;
    }

    @Override
    public void draw() {
        System.out.println(this);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(style.stroke.toColor());
        gc.setFill(style.fill.toColor());
        gc.fillOval(position.x - radius, position.y - radius, radius * 2, radius * 2);
        gc.strokeOval(position.x - radius, position.y - radius, radius * 2, radius * 2);
    }
}