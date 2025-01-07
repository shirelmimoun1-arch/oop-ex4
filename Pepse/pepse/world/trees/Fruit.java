package pepse.world.trees;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.components.ScheduledTask;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.PepseGameManager;

import java.util.function.Consumer;

public class Fruit extends GameObject {
    private final Renderable renderable;
    private final Consumer<Float> increaseAvatarsEnergy;
    private static final float ENERGY_INCREMENT_FRUIT = 10;
    private boolean isFruitDissapear;

    public Fruit(Vector2 topLeftCorner, Vector2 Dimensions, Renderable renderable,
                 Consumer<Float> increaseAvatarsEnergy) {
        super(topLeftCorner, Dimensions, renderable);
        this.renderable = renderable;
        this.increaseAvatarsEnergy = increaseAvatarsEnergy;
        this.isFruitDissapear = false;
    }

    @Override
    public boolean shouldCollideWith(GameObject other) {
        return renderer().getRenderable() != null && other.getTag().equals(PepseGameManager.AVATAR_NAME);
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        renderer().setRenderable(null);
        this.increaseAvatarsEnergy.accept(ENERGY_INCREMENT_FRUIT);
        new ScheduledTask(this,
                PepseGameManager.DAY_CIRCLE,
                false,
                () -> renderer().setRenderable(renderable));
    }
}
