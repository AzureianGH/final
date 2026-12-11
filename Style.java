/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class Style {
    public RGBA stroke;
    public RGBA fill;

    public Style(RGBA stroke, RGBA fill) {
        this.stroke = stroke;
        this.fill = fill;
    }

    public String toString() {
        if (stroke == null)
            return "fill " + fill;
        else if (fill == null)
            return "stroke " + stroke;
        else
            return "fill %s stroke %s".formatted(fill, stroke);
    }
}
