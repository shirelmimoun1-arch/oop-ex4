package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the sky.
 */
public class Sky {
    /**
     * The color of the sky.
     */
    public static final Color BASIC_SKY_COLOR = Color.decode("#80C6E5");
    /**
     * Tag for the sky object.
     */
    public static final String SKY_TAG = "sky";

    /**
     * This function creates a sky object.
     * @param windowDimensions - The dimensions of the window.
     * @return - The sky object.
     */
    public static GameObject create(Vector2 windowDimensions){
        GameObject sky = new GameObject(
                Vector2.ZERO, windowDimensions,
                new RectangleRenderable(BASIC_SKY_COLOR));
        sky.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sky.setTag(SKY_TAG);
        return sky;
    }
}
