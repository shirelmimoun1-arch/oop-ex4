package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.util.Vector2;
import java.util.Random;


public class RainDrop extends GameObject {
    public static final float FALL_VELOCITY = 200f;
    public static final String DROP_RAIN_TAG = "rainDrop";
    private static final String DROP_IMAGE_PATH = "assets/waterdrop.png";


    public RainDrop(Vector2 topLeftCorner, ImageReader imageReader,Vector2 cloudVelocity) {
        super(topLeftCorner, Vector2.ONES.mult(50), imageReader.readImage(DROP_IMAGE_PATH,
                true));
        float randomXVelocity = cloudVelocity.x() + (new Random()).nextFloat() * 50 - 25;
        setVelocity(new Vector2(randomXVelocity, FALL_VELOCITY));
        transform().setVelocityY(FALL_VELOCITY);
        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        //physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(10f);
        this.setTag(DROP_RAIN_TAG);
    }


}
