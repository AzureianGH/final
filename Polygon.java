import javafx.scene.canvas.GraphicsContext;

/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Polygon extends Shape {
    private Position[] vertices;

    public Polygon(Position[] vertices, Style style) {
        super(firstVertex(vertices), style);
        this.vertices = vertices;
    }

    private static Position firstVertex(Position[] vertices) {
        if (vertices == null || vertices.length < 3)
            throw new IllegalArgumentException("Polygon needs at least 3 vertices");
        return vertices[0];
    }

    @Override
    public double area() {
        int n = vertices.length;
        double sum = 0.0;

        for (int i = 0; i < n; i++) {
            Position curr = vertices[i];
            Position next = vertices[(i + 1) % n];

            sum += (curr.x * next.y) - (next.x * curr.y);
        }

        return Math.abs(sum) / 2;
    }

    // polygon with n points from (x1,y1) fill C stroke C
    @Override
    public String toString() {
        return "polygon with %d points from %s %s".formatted(vertices.length, vertices[0], style);
    }

    @Override
    public boolean fitsIn(Size canvasSize) {
        for (Position pos : vertices)
            if (pos.x < 0 || pos.y < 0 || pos.x > canvasSize.width || pos.y > canvasSize.height)
                return false;

        return true;
    }

    @Override
    public boolean isEmpty() {
        return area() == 0.0;
    }

    @Override
    public void draw() {
        System.out.println(this);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(style.stroke.toColor());
        gc.setFill(style.fill.toColor());

        double[] xValues = new double[vertices.length];
        double[] yValues = new double[vertices.length];

        for (int i = 0; i < vertices.length; i++) {
            xValues[i] = vertices[i].x;
            yValues[i] = vertices[i].y;
        }

        gc.fillPolygon(xValues, yValues, vertices.length);
        gc.strokePolygon(xValues, yValues, vertices.length);
    }
}