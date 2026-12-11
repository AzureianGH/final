/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Position {
    public double x;
    public double y;

    public Position() {
        this.x = 0.0;
        this.y = 0.0;
    }

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public String toString() {
        return "(%s,%s)".formatted(x, y);
    }
}