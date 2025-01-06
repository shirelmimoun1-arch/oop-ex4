package pepse.world;

import danogl.GameObject;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

import java.awt.*;

public class EnergyUi extends GameObject {
    private final TextRenderable renderable;

    public EnergyUi(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable, Vector2 topLeftCorner1){
        super(topLeftCorner, dimensions, renderable);
        this.renderable = (TextRenderable) renderable;

    }
    public void UpdateEnergyUi(int energy){
        String newName = "Energy: " + energy;
        this.renderable.setString(newName);
        renderable.setColor(Color.red);
    }
}
