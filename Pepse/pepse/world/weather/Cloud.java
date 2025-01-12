package pepse.world.weather;

import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.ImageReader;
import danogl.gui.rendering.Camera;
import danogl.util.Vector2;
import pepse.world.AvatarObserver;
import pepse.world.Block;

import java.util.Random;
import java.util.function.BiConsumer;

/**
 * Represents a cloud in the game.
 */
public class Cloud extends GameObject implements AvatarObserver {
    /**
     * Cloud movement speed.
     */
    public static final float CLOUD_SPEED = 100f;
    /**
     * Cloud size in blocks.
     */
    public static final int SIZE_CLOUD_IN_BLOCK = 6;
    /**
     *  tag for the cloud.
     */
    public static final String CLOUD_TAG = "cloud";
    /**
     *  Cloud image path.
     */
    public static final String CLOUD_PATH = "assets/cloud.png";
    /**
     *Minimum raindrops per rain event.
     */
    public static final int MIN_NUM_DROPS = 3;
    /**
     * Maximum raindrops per rain event.
     */
    public static final int MAX_NUM_DROPS = 6;
    /**
     * Raindrop lifetime in seconds.
     */
    public static final Float TIME_OF_RAIN = 2f;
    /**
     * Initial brightness of the rainDrop.
     */
    public static final float INITIAL_BRIGHTNESS = 1f;
    /**
     * Final brightness of the rainDrop.
     */
    public static final float FINAL_BRIGHTNESS = 0f;



    private final ImageReader imageReader;
    private final BiConsumer<GameObject, Integer> removeRainDrop;
    private final BiConsumer<GameObject, Integer> addRainDrop;

    /**
     * Constructor for Cloud object.
     * @param imageReader - image reader for the cloud.
     * @param removeRainDrop - Callback to remove rain drop from the game with specific layer.
     * @param addRainDrop - Callback to add rain drop to the game with specific layer.
     * @param position - position of the cloud.
     */
    public Cloud(ImageReader imageReader, BiConsumer<GameObject, Integer> removeRainDrop,
                 BiConsumer<GameObject, Integer> addRainDrop,Vector2 position) {
        super(position, new Vector2(Block.SIZE * SIZE_CLOUD_IN_BLOCK,
                        Block.SIZE * SIZE_CLOUD_IN_BLOCK), imageReader.readImage(CLOUD_PATH, true));
        this.imageReader = imageReader;
        this.removeRainDrop = removeRainDrop;
        this.addRainDrop = addRainDrop;
        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        this.setTag(CLOUD_TAG);

    }


    /**
     * Move the cloud in the game.
     * @param windowDimensions - window dimensions.
     * @param camera -The camera of the game.
     */
    public void moveCloud(Vector2 windowDimensions, Camera camera) {
        float screenWidth = windowDimensions.x();
        float startX = camera.getTopLeftCorner().x();
        float endX = screenWidth + camera.getTopLeftCorner().x();
        new Transition<>(
                this,
                (Float x) -> this.setTopLeftCorner(new Vector2(x, this.getTopLeftCorner().y())),
                startX,
                endX,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                (endX - startX) / CLOUD_SPEED,
                Transition.TransitionType.TRANSITION_LOOP,
                null
        );
    }

    private void createRain(ImageReader imageReader, int numDrops,
                            BiConsumer<GameObject, Integer> removeRainDrop) {
        Vector2 cloudPosition = this.getCenter();
        Vector2 cloudVelocity = this.getVelocity();
        for (int i = 0; i < numDrops; i++) {
            Random random = new Random();
            float randomOffset = random.nextFloat() * Block.SIZE - Block.SIZE;
            Vector2 dropPosition = new Vector2(
                    cloudPosition.x() + randomOffset,
                    cloudPosition.y() + randomOffset);
            RainDrop rainDrop = new RainDrop(dropPosition, imageReader,cloudVelocity);
            addRainDrop.accept(rainDrop, Layer.BACKGROUND);
            new Transition<>(
                    rainDrop,
                    rainDrop.renderer()::setOpaqueness,
                    INITIAL_BRIGHTNESS,
                    FINAL_BRIGHTNESS,
                    Transition.LINEAR_INTERPOLATOR_FLOAT,
                    TIME_OF_RAIN,
                    Transition.TransitionType.TRANSITION_ONCE,
                    () -> removeRainDrop.accept(rainDrop, Layer.BACKGROUND)
            );
        }
    }

    /**
     * Called when the avatar jumps.
     */
    @Override
    public void onAvatarJump() {
        Random random = new Random();
        int randomNumberForRain = random.nextInt(MIN_NUM_DROPS, MAX_NUM_DROPS);
        createRain(this.imageReader, randomNumberForRain, this.removeRainDrop);
    }


}


