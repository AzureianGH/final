import javafx.scene.canvas.GraphicsContext;

/**
 * Anything that can draw itself, from Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public interface IDrawable {
    void draw();

    void draw( GraphicsContext gc);

    boolean fitsIn(Size canvasSize);

    boolean isEmpty();
}