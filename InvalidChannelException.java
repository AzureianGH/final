/** From Nathan Hornby's Midterm.
 * Team: Nathan Hornby, Izzy Meyers, Noah Merlin, Carter Johnston, Cameron Myhra
 */
public class InvalidChannelException extends RuntimeException {
    public final int value;
    public final float fvalue;
    public final String channel;

    public InvalidChannelException(int value, String channel) {
        super("%d is not a valid number for the %s channel.".formatted(value, channel));
        this.value = value;
        this.fvalue = Float.NaN;
        this.channel = channel;
    }

    public InvalidChannelException(float fvalue) {
        super("%f is not a valid number for the Alpha channel.".formatted(fvalue));
        this.fvalue = fvalue;
        this.value = Integer.MIN_VALUE;
        this.channel = "Alpha";
    }
}