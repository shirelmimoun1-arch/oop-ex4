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
    public static final float FALL_VELOCITY = 200f;
    public static final String DROP_RAIN_TAG = "rainDrop";
    private static final String DROP_IMAGE_PATH = "assets/waterdrop.png";
    private static final int DROP_DIMENSION = 50;
    private static final Float DROP_PLACE = 40f;


    /**
     * Constructor for RainDrop object.
     * @param topLeftCorner - position of the rain drop.
     * @param imageReader - image reader for the rain drop.
     * @param cloudVelocity - velocity of the cloud the rainDrop falling from.
     */
    public RainDrop(Vector2 topLeftCorner, ImageReader imageReader,Vector2 cloudVelocity) {
        super(topLeftCorner, Vector2.ONES.mult(DROP_DIMENSION), imageReader.readImage(DROP_IMAGE_PATH,
                true));
        float randomXVelocity = cloudVelocity.x() + (new Random()).nextFloat() * DROP_PLACE -  DROP_PLACE /2;
        setVelocity(new Vector2(randomXVelocity, FALL_VELOCITY));
        transform().setVelocityY(FALL_VELOCITY);
        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        //physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(10f);
        this.setTag(DROP_RAIN_TAG);
    }


}
