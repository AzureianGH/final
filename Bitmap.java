import java.io.File;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

/**
 * Bitmap: the surface a Tiny program draws on. Supplied with the Final
 * Project handout; do not change it.
 *
 * A bitmap starts with no canvas. open( ) makes a white canvas of a given
 * size, which is the work of Tiny's size statement. gc( ) is the
 * GraphicsContext of that canvas, the same kind of object your Midterm
 * shapes drew on. image( ) gives the picture back so that its pixels can be
 * read; the supplied tests use it. save( ) writes the picture as a PNG
 * file, and show( ) puts it in a window.
 *
 * You do not write an Application class and you do not call launch: the
 * bitmap starts JavaFX itself the first time it is opened.
 */
public class Bitmap {
   private static boolean started = false;
   private Canvas canvas = null;

   /** Makes the white canvas. Opening a bitmap twice is a runtime error. */
   public void open( int width, int height ) {
      if ( canvas != null ) {
         throw new RunError( "the canvas already has a size" );
      }
      if ( width < 1 || height < 1 ) {
         throw new RunError( "a canvas of " + width + " by " + height + " has no pixels" );
      }
      startJavaFX( );
      canvas = new Canvas( width, height );
      GraphicsContext gc = canvas.getGraphicsContext2D( );
      gc.setFill( Color.WHITE );
      gc.fillRect( 0, 0, width, height );
   }

   /** True once open( ) has been called. */
   public boolean isOpen( ) {
      return canvas != null;
   }

   /** The object to draw on. Asking before open( ) is a runtime error. */
   public GraphicsContext gc( ) {
      return opened( ).getGraphicsContext2D( );
   }

   /** The width of the canvas, in pixels. */
   public int width( ) {
      return (int) opened( ).getWidth( );
   }

   /** The height of the canvas, in pixels. */
   public int height( ) {
      return (int) opened( ).getHeight( );
   }

   /** The picture drawn so far, as an image whose pixels can be read. */
   public WritableImage image( ) {
      Canvas c = opened( );
      WritableImage[] picture = new WritableImage[ 1 ];
      onJavaFX( ( ) -> picture[ 0 ] = c.snapshot( null, null ) );
      return picture[ 0 ];
   }

   /** Saves the picture drawn so far as a PNG file. */
   public void save( String filename ) throws IOException {
      ImageIO.write( SwingFXUtils.fromFXImage( image( ), null ), "png", new File( filename ) );
   }

   /** Shows the picture in a window with this title. The program ends when the window is closed. */
   public void show( String title ) {
      Canvas c = opened( );
      onJavaFX( ( ) -> {
         Stage stage = new Stage( );
         stage.setTitle( title );
         stage.setScene( new Scene( new Pane( c ) ) );
         stage.show( );
         Platform.setImplicitExit( true );
      } );
   }

   /** Ends JavaFX, so that a program which showed no window can end. */
   public static void close( ) {
      if ( started ) {
         Platform.exit( );
      }
   }

   private Canvas opened( ) {
      if ( canvas == null ) {
         throw new RunError( "the canvas has no size yet (size comes before any drawing)" );
      }
      return canvas;
   }

   private static synchronized void startJavaFX( ) {
      if ( !started ) {
         Platform.setImplicitExit( false );
         Platform.startup( ( ) -> { } );
         started = true;
      }
   }

   /** Runs a piece of work on the JavaFX thread and waits for it to finish. */
   private static void onJavaFX( Runnable work ) {
      if ( Platform.isFxApplicationThread( ) ) {
         work.run( );
         return;
      }
      CountDownLatch done = new CountDownLatch( 1 );
      Throwable[] problem = new Throwable[ 1 ];
      Platform.runLater( ( ) -> {
         try {
            work.run( );
         } catch ( Throwable t ) {
            problem[ 0 ] = t;
         } finally {
            done.countDown( );
         }
      } );
      try {
         done.await( );
      } catch ( InterruptedException e ) {
         throw new IllegalStateException( e );
      }
      if ( problem[ 0 ] != null ) {
         throw new IllegalStateException( problem[ 0 ] );
      }
   }
}
