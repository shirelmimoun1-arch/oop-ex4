package pepse.world.trees;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.components.ScheduledTask;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.PepseGameManager;
import pepse.world.Avatar;

import java.util.function.Consumer;

/**
 * Represents a fruit in the game.
 */
public class Fruit extends GameObject {
    /**
     * The amount of energy the avatar gains when it collects a fruit.
     */
    public static final float ENERGY_INCREMENT_FRUIT = 10;
    /**
     * Tag for fruit objects.
     */
    public static final String FRUIT_NAME = "fruit";

    private final Renderable renderable;
    private final Consumer<Float> increaseAvatarsEnergy;

    /**
     * Constructor for the fruit.
     * @param topLeftCorner - top left corner of the fruit.
     * @param Dimensions - dimensions of the fruit.
     * @param renderable - renderable of the fruit.
     * @param increaseAvatarsEnergy - function to increase the energy of the avatar.
     */
    public Fruit(Vector2 topLeftCorner, Vector2 Dimensions, Renderable renderable,
                 Consumer<Float> increaseAvatarsEnergy) {
        super(topLeftCorner, Dimensions, renderable);
        this.renderable = renderable;
        this.increaseAvatarsEnergy = increaseAvatarsEnergy;
        this.setTag(FRUIT_NAME);
    }

    /**
     * Method to determine if the fruit should collide with another object.
     * @param other The other GameObject.
     * @return true if the other object is the avatar, false otherwise.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return renderer().getRenderable() != null && other.getTag().equals(Avatar.AVATAR_NAME);
    }

    /**
     * Method to handle collision with another object - the avatar.
     * @param other The GameObject with which a collision occurred.
     * @param collision Information regarding this collision.
     *                  A reasonable elastic behavior can be achieved with:
     *                  setVelocity(getVelocity().flipped(collision.getNormal()));
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        renderer().setRenderable(null);
        this.increaseAvatarsEnergy.accept(ENERGY_INCREMENT_FRUIT);
        new ScheduledTask(this,
                PepseGameManager.DAY_CYCLE,
                false,
                () -> renderer().setRenderable(renderable));
    }
}
