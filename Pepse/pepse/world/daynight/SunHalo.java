package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.*;

public class SunHalo{
    private static final String SUN_HALO_TAG = "sunHalo";
    private static final Color HALO_COLOR = new Color(255, 255, 0, 20);

    public static GameObject create(GameObject sun){
        GameObject sunHalo = new GameObject(
                Vector2.ZERO, sun.getDimensions().mult(2f),
                new OvalRenderable(HALO_COLOR));
        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sunHalo.setCenter(sun.getCenter());
        sunHalo.setTag(SUN_HALO_TAG);
        sunHalo.addComponent(deltaTime -> sunHalo.setCenter(sun.getCenter()));

        return sunHalo;
    }
}
