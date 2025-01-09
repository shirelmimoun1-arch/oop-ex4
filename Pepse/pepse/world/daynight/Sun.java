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

public class Sun {
    private static final Float MIDNIGHT_OPACITY = 360f;
    private static final String SUN_TAG = "sun";
    private static final Float RADIUS_FACTOR = 0.1f;
    private static final Float SUN_CENTER_FACTOR = 1/3f;


    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        Renderable sunRenderable = new OvalRenderable(ColorSupplier.approximateColor(Color.YELLOW));
        float sunRadius = windowDimensions.x()*RADIUS_FACTOR;
        Vector2 sunDimensions = new Vector2( sunRadius, sunRadius);
        GameObject sun = new GameObject(Vector2.ZERO, sunDimensions,sunRenderable);
        Vector2 initialSunCenter = new Vector2(windowDimensions.x()/2,
                windowDimensions.y() * Terrain.HORIZONTAL_FACTOR);
        sun.setCenter(initialSunCenter);
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        Vector2 cycleCenter = new Vector2(windowDimensions.x()/2,windowDimensions.y()*SUN_CENTER_FACTOR );
//        Vector2 cycleCenter = new Vector2(windowDimensions.y()/2, 0);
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