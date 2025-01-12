package pepse.world.weather;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.util.Vector2;

import java.util.Random;

/**
 * Represents one rain drop object in the game.
 */
public class RainDrop extends GameObject {
    /**
     * The speed at which the raindrop falls vertically.
     */
    public static final float FALL_VELOCITY = 200f;
    /**
     * The tag for rain drop object.
     */
    public static final String DROP_RAIN_TAG = "rainDrop";
    /**
     * The path to the image of the rain drop.
     */
    public static final String DROP_IMAGE_PATH = "assets/waterdrop.png";
    /**
     * The dimension of the rain drop.
     */
    public static final int DROP_DIMENSION = 50;
    /**
     * A constant used to calculate the horizontal velocity variation of the raindrop.
     */
    public static final float DROP_PLACE = 40f;
    /**
     * A constant used to calculate the horizontal velocity of the raindrop.
     */
    public static final float FACTOR_HALF = 0.5f;
    /**
     * The mass of the rain drop.
     */
    public static final float RAIN_DROP_MASS = 10f;


    /**
     * Constructor for RainDrop object.
     *
     * @param topLeftCorner - position of the rain drop.
     * @param imageReader   - image reader for the rain drop.
     * @param cloudVelocity - velocity of the cloud the rainDrop falling from.
     */
    public RainDrop(Vector2 topLeftCorner, ImageReader imageReader, Vector2 cloudVelocity) {
        super(topLeftCorner, Vector2.ONES.mult(DROP_DIMENSION), imageReader.readImage(DROP_IMAGE_PATH,
                true));
        float randomXVelocity = cloudVelocity.x() +
                (new Random()).nextFloat() * DROP_PLACE - DROP_PLACE * FACTOR_HALF;
        setVelocity(new Vector2(randomXVelocity, FALL_VELOCITY));
        transform().setVelocityY(FALL_VELOCITY);
        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        physics().setMass(RAIN_DROP_MASS);
        this.setTag(DROP_RAIN_TAG);
    }


}
