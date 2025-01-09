package pepse.world;

import danogl.GameObject;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import java.awt.*;
import java.util.function.Supplier;

public class EnergyUi extends GameObject {
    private final TextRenderable renderable;
    private final Supplier<Float> energySupplier;
    public static final String ENERGY_FORMAT = "Energy: ";

    public EnergyUi(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                    Supplier<Float> energySupplier){
        super(topLeftCorner, dimensions, renderable);
        this.renderable = (TextRenderable) renderable;
        this.energySupplier = energySupplier;

    }
    public void renderEnergyUi(){
        float energy = energySupplier.get();
        String newName = ENERGY_FORMAT + (int)energy;
        this.renderable.setString(newName);
        renderable.setColor(Color.BLACK);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        renderEnergyUi();
    }
}
