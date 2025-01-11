package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.world.Terrain;

import java.awt.*;

/**
 * Represents the sun - moves across the sky and changes its position.
 */
public class Sun {
    /**
     *  Full rotation angle for the sun's circular movement.
     */
    public static final Float MIDNIGHT_OPACITY = 360f;
    /**
     * tag for the sun.
     */
    public static final String SUN_TAG = "sun";
    /**
     *  Factor determining the sun's size relative to the window width.
     */
    public static final Float RADIUS_FACTOR = 0.1f;
    /**
     * Vertical position factor for the sun's orbit center
     */
    public static final Float SUN_CENTER_FACTOR = 1/3f;

    /**
     * Creates the sun game object.
     * @param windowDimensions - the dimensions of the screen.
     * @param cycleLength - how long does it take the sun to go around the screen.
     * @return the sun game object.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        Renderable sunRenderable = new OvalRenderable(ColorSupplier.approximateColor(Color.YELLOW));
        float sunRadius = windowDimensions.x()*RADIUS_FACTOR;
        Vector2 sunDimensions = new Vector2( sunRadius, sunRadius);
        GameObject sun = new GameObject(Vector2.ZERO, sunDimensions,sunRenderable);
        Vector2 initialSunCenter = new Vector2(windowDimensions.x()/2,
                windowDimensions.y() * Terrain.HORIZONTAL_FACTOR);
        sun.setCenter(initialSunCenter);
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        Vector2 cycleCenter = new Vector2(windowDimensions.x()/2,windowDimensions.y()*SUN_CENTER_FACTOR);
        sun.setTag(SUN_TAG);
        new Transition<>(sun,(Float angle) -> sun.setCenter(initialSunCenter.subtract(cycleCenter)
                .rotated(angle).add(cycleCenter)), 0f, // initial transition value
                MIDNIGHT_OPACITY,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength, // transition fully over half a day
                Transition.TransitionType.TRANSITION_LOOP, null);
        return sun;
    }
}