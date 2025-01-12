package pepse.world;

import danogl.GameObject;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import java.awt.*;
import java.util.function.Supplier;

/**
 * Represents the energy UI in the game.
 */
public class EnergyUi extends GameObject {
    /**
     * The prefix string used for displaying energy in the UI.
     */
    public static final String ENERGY_FORMAT = "Energy: ";

    private final TextRenderable renderable;
    private final Supplier<Float> energySupplier;

    /**
     * Constructor for EnergyUi object.
     * @param topLeftCorner - top left corner of the energy ui.
     * @param dimensions - dimensions of the energy ui.
     * @param renderable - renderable of the energy ui.
     * @param energySupplier - supplier for get the current energy.
     */

    public EnergyUi(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                    Supplier<Float> energySupplier){
        super(topLeftCorner, dimensions, renderable);
        this.renderable = (TextRenderable) renderable;
        this.energySupplier = energySupplier;

    }
    /**
     * Render the energy ui.
     */
    public void renderEnergyUi(){
        float energy = energySupplier.get();
        String newName = ENERGY_FORMAT + (int)energy;
        this.renderable.setString(newName);
        renderable.setColor(Color.BLACK);
    }

    /**
     * Update the energy ui.
     * @param deltaTime The time elapsed, in seconds, since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        renderEnergyUi();
    }
}
