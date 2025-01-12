package pepse.world;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Vector2;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.ArrayList;

/**
 * The Avatar class represents the player's character in the game.
 */
public class Avatar extends GameObject {
    /**
     * The tag name for the avatar.
     */
    public static final String AVATAR_NAME = "avatar";
    /**
     * File paths for the idle animation images:
     * first image:
     */
    public static final String IDLE_IMAGE_0_PATH = "assets/idle_0.png";
    /**
     * second image:
     */
    public static final String IDLE_IMAGE_1_PATH = "assets/idle_1.png";
    /**
     * third image:
     */
    public static final String IDLE_IMAGE_2_PATH = "assets/idle_2.png";
    /**
     * fourth image:
     */
    public static final String IDLE_IMAGE_3_PATH = "assets/idle_3.png";
    /**
     * File paths for the run animation images.
     * first image:
     */
    public static final String RUN_IMAGE_0_PATH = "assets/run_0.png";
    /**
     * second image:
     */
    public static final String RUN_IMAGE_1_PATH = "assets/run_1.png";
    /**
     * third image:
     */
    public static final String RUN_IMAGE_2_PATH = "assets/run_2.png";
    /**
     * fourth image:
     */
    public static final String RUN_IMAGE_3_PATH = "assets/run_3.png";
    /**
     * fifth image:
     */
    public static final String RUN_IMAGE_4_PATH = "assets/run_4.png";
    /**
     * sixth image:
     */
    public static final String RUN_IMAGE_5_PATH = "assets/run_5.png";
    /**
     * File paths for the jump animation images.
     * first image:
     */
    public static final String JUMP_IMAGE_0_PATH = "assets/jump_0.png";
    /**
     * second image:
     */
    public static final String JUMP_IMAGE_1_PATH = "assets/jump_1.png";
    /**
     * third image:
     */
    public static final String JUMP_IMAGE_2_PATH = "assets/jump_2.png";
    /**
     * fourth image:
     */
    public static final String JUMP_IMAGE_3_PATH = "assets/jump_3.png";
    /**
     * Horizontal velocity of the avatar.
     */
    public static final float VELOCITY_X = 300;
    /**
     * Vertical velocity of the avatar.
     */
    public static final float VELOCITY_Y = -650;
    /**
     * Used to reset the velocity to 0 or check if equal zero.
     */
    public static final float ZERO_VELOCITY = 0;
    /**
     * The acceleration of gravity.
     */
    public static final float GRAVITY = 600;
    /**
     * The maximum energy of the avatar.
     */
    public static final float MAX_ENERGY = 100;
    /**
     * The minimum energy of the avatar.
     */
    public static final float MIN_ENERGY = 0;
    /**
     * Energy gained when the avatar is idle
     */
    public static final float ENERGY_INCREMENT = 1;
    /**
     * Energy cost when moving left or right
     */
    public static final float ENERGY_DECREMENT_LEFT_RIGHT = 0.5f;
    /**
     * Energy cost when jumping
     */
    public static final float ENERGY_DECREMENT_JUMP = 10;
    /**
     * Time between animation clips
     */
    public static final double TIME_BETWEEN_CLIPS = 0.1;
    /**
     * Factor to calculate the avatar's dimensions
     */
    public static final float AVATAR_DIMENSIONS_FACTOR = 50f;


    private final UserInputListener inputListener;
    private float energy;
    private final AnimationRenderable idleAnimation;
    private final AnimationRenderable runAnimation;
    private final AnimationRenderable jumpAnimation;
    private boolean isFacingRight = true;
    private final List<AvatarObserver> observers = new ArrayList<>();

    /**
     * This function creates an avatar
     *
     * @param topLeftCorner - top left corner of the avatar
     * @param inputListener - input listener for the avatar
     * @param imageReader   - image reader for the avatar
     */
    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader) {
        super(topLeftCorner, Vector2.ONES.mult(AVATAR_DIMENSIONS_FACTOR),
                imageReader.readImage(IDLE_IMAGE_0_PATH, true));
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.energy = MAX_ENERGY;
        this.idleAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage(IDLE_IMAGE_0_PATH, true),
                imageReader.readImage(IDLE_IMAGE_1_PATH, true),
                imageReader.readImage(IDLE_IMAGE_2_PATH, true),
                imageReader.readImage(IDLE_IMAGE_3_PATH, true),
        }, TIME_BETWEEN_CLIPS);
        this.runAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage(RUN_IMAGE_0_PATH, true),
                imageReader.readImage(RUN_IMAGE_1_PATH, true),
                imageReader.readImage(RUN_IMAGE_2_PATH, true),
                imageReader.readImage(RUN_IMAGE_3_PATH, true),
                imageReader.readImage(RUN_IMAGE_4_PATH, true),
                imageReader.readImage(RUN_IMAGE_5_PATH, true)
        }, TIME_BETWEEN_CLIPS);

        this.jumpAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage(JUMP_IMAGE_0_PATH, true),
                imageReader.readImage(JUMP_IMAGE_1_PATH, true),
                imageReader.readImage(JUMP_IMAGE_2_PATH, true),
                imageReader.readImage(JUMP_IMAGE_3_PATH, true)
        }, TIME_BETWEEN_CLIPS);
        this.setTag(AVATAR_NAME);
    }

    /**
     * Getter for the energy of the avatar.
     *
     * @return the energy of the avatar.
     */
    public float getEnergy() {
        return this.energy;
    }

    /**
     * Add an observer to the avatar.
     *
     * @param observer - observer to add to the avatar
     */
    public void addObserver(AvatarObserver observer) {
        this.observers.add(observer);
    }

    private void notifyObserversJump() {
        for (AvatarObserver observer : this.observers) {
            observer.onAvatarJump();
        }
    }

    /**
     * Override to update the avatar according to the input.
     * @param deltaTime The time elapsed, in seconds, since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        float xVel = ZERO_VELOCITY;
        if (this.energy > MIN_ENERGY) {
            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                    && getVelocity().y() == ZERO_VELOCITY
                    && this.energy >= MIN_ENERGY + ENERGY_DECREMENT_JUMP) {
                transform().setVelocityY(VELOCITY_Y);
                decreaseEnergy(ENERGY_DECREMENT_JUMP);
                renderer().setRenderable(jumpAnimation);
                notifyObserversJump();
            }
            if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) &&
                    inputListener.isKeyPressed(KeyEvent.VK_RIGHT) &&
                    getVelocity().y() == ZERO_VELOCITY) {
                increaseEnergy(ENERGY_INCREMENT);
                renderer().setRenderable(idleAnimation);
            }
            if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) && this.energy >=
                    MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel = -VELOCITY_X;
                manageRight();
            }
            if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT) && this.energy >=
                    MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel += VELOCITY_X;
                manageLeft();
            }
            transform().setVelocityX(xVel);
        }
        if ((getVelocity().y() == ZERO_VELOCITY && getVelocity().x() == ZERO_VELOCITY)) {
            increaseEnergy(ENERGY_INCREMENT);
            renderer().setRenderable(idleAnimation);
        }
    }

    private void manageLeft() {
        if (getVelocity().y() == ZERO_VELOCITY) {
            decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);
        }
        renderer().setRenderable(runAnimation);
        if (!isFacingRight) {
            renderer().setIsFlippedHorizontally(false);
            isFacingRight = true;
        }
    }

    private void manageRight() {
        if (getVelocity().y() == ZERO_VELOCITY) {
            decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);
        }
        renderer().setRenderable(runAnimation);
        if (isFacingRight) {
            renderer().setIsFlippedHorizontally(true);
            isFacingRight = false;
        }
    }

    /**
     * Increase the energy of the avatar.
     *
     * @param increment - the amount to increase the energy by
     */
    public void increaseEnergy(float increment) {
        this.energy += increment;
        if (this.energy > MAX_ENERGY) {
            this.energy = MAX_ENERGY;
        }
    }

    private void decreaseEnergy(float decrement) {
        this.energy -= decrement;
        if (this.energy < MIN_ENERGY) {
            this.energy = MIN_ENERGY;
        }
    }

    /**
     * Override to handle collision with other game objects.
     *
     * @param other     The GameObject with which a collision occurred.
     * @param collision Information regarding this collision.
     *                  A reasonable elastic behavior can be achieved with:
     *                  setVelocity(getVelocity().flipped(collision.getNormal()));
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (other.getTag().equals(Terrain.SURFACE_TAG)) {
            this.transform().setVelocityY(ZERO_VELOCITY);
        }
    }

}
