/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Size {
    public double width;
    public double height;

    public Size() {
        this.width = 0.0;
        this.height = 0.0;
    }

    public Size(double width, double height) {
        this.width = width;
        this.height = height;

    }

    public String toString() {
        return "%sx%s".formatted(width, height);
    }
}