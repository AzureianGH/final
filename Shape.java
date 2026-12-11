/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public abstract class Shape implements IDrawable {
    protected Position position;
    protected Style style;

    public Shape(Position position, Style style) {
        this.position = position;
        this.style = new Style(style.stroke, style.fill);
    }

    public abstract String toString();

    public abstract double area();
}