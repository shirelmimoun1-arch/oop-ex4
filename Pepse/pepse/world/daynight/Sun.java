package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.PepseGameManager;
import pepse.util.ColorSupplier;

import java.awt.*;

public class Sun {
    private static final Float MIDNIGHT_OPACITY = 360f;
    private static final String SUN_TAG = "sun";
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        Renderable sunRenderable = new OvalRenderable(ColorSupplier.approximateColor(Color.YELLOW));
        float sunRadius= windowDimensions.x()*0.1f;
        Vector2 sunDimensions = new Vector2( sunRadius, sunRadius);
        GameObject sun = new GameObject(Vector2.ZERO, sunDimensions,sunRenderable);
        Vector2 initialSunCenter = windowDimensions.mult(0.5f);
        sun.setCenter(initialSunCenter);
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        Vector2 cycleCenter = new Vector2(windowDimensions.y()/2, 0);
        sun.setTag(SUN_TAG);
        new Transition<>(sun,(Float angle) -> sun.setCenter(initialSunCenter.subtract(cycleCenter).rotated(angle).add(cycleCenter)), 0f, // initial transition value
                MIDNIGHT_OPACITY,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength, // transition fully over half a day
                Transition.TransitionType.TRANSITION_LOOP, null);
        return sun;
    }
}
