package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;

import java.awt.*;

/**
 * Represents the night - changes its opacity.
 */
public class Night {
    /**
     * The opacity value representing the full night
     */
    public static final Float MIDNIGHT_OPACITY = 0.5f;
    /**
     * The opacity value representing the day
     */
    public static final Float DAYLIGHT_OPACITY = 0f;
    /**
     *  Factor used to calculate half of the day/night cycle duration for the transition.
     */
    public static final Float FACTOR_OF_HALF = 0.5f;
    /**
     * tag for the night object.
     */
    public static final String NIGHT_TAG = "night";

    /**
     * Creates the night game object.
     * @param windowDimensions - the dimensions of the screen.
     * @param cycleLength - how long does the night take.
     * @return the night game object.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        Renderable nightRenderable = new RectangleRenderable(ColorSupplier.approximateColor(Color.BLACK));
        GameObject night = new GameObject(Vector2.ZERO, windowDimensions, nightRenderable);
        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag(NIGHT_TAG);
        new Transition<>(night, night.renderer()::setOpaqueness, DAYLIGHT_OPACITY,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength*FACTOR_OF_HALF, // transition fully over half a day
        Transition.TransitionType.TRANSITION_BACK_AND_FORTH, null);
        return night;
    }
}
