package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the sun halo - changes its size according to the sun.
 */
public class SunHalo{
    /**
     * ag for the sun halo object.
     */
    public static final String SUN_HALO_TAG = "sunHalo";
    /**
     * he color of the sun halo.
     */
    public static final Color HALO_COLOR = new Color(255, 255, 0, 20);
    /**
     * Factor that determines the size of the sun halo relative to the sun's size.
     */
    public static final Float FACTOR_SUN_HALO = 2f;

    /**
     * Creates the sun halo game object.
     * @param sun - the sun game object.
     * @return the sun halo game object.
     */
    public static GameObject create(GameObject sun){
        GameObject sunHalo = new GameObject(
                Vector2.ZERO, sun.getDimensions().mult(FACTOR_SUN_HALO),
                new OvalRenderable(HALO_COLOR));
        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sunHalo.setCenter(sun.getCenter());
        sunHalo.setTag(SUN_HALO_TAG);
        sunHalo.addComponent(deltaTime -> sunHalo.setCenter(sun.getCenter()));

        return sunHalo;
    }
}