package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.ImageReader;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.util.Vector2;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;


public class Cloud extends GameObject implements AvatarObserver {
    private static final Color BASE_CLOUD_COLOR = new Color(255, 255, 255);
    private static final float CLOUD_SPEED = 100f;
    private static final int SIZE_CLOUD_IN_BLOCK = 6;
    private static final String CLOUD_TAG = "cloud";
    private static final String CLOUD_PATH = "assets/cloud.png";
    private final ImageReader imageReader;
    public List<GameObject> rainDrops;
    private final BiConsumer<GameObject, Integer> removeRainDrop;
    private final BiConsumer<GameObject, Integer> addRainDrop;
    private static final int WATER_DROP_LAYER = -10;
    private static final int MIN_NUM_DROPS = 3;
    private static final int MAX_NUM_DROPS = 6;
    private static final Float TIME_OF_RAIN = 2f;


    public Cloud(ImageReader imageReader, BiConsumer<GameObject, Integer> removeRainDrop,
                 BiConsumer<GameObject, Integer> addRainDrop,Vector2 position) {
        super(position, new Vector2(Block.SIZE * SIZE_CLOUD_IN_BLOCK, Block.SIZE * SIZE_CLOUD_IN_BLOCK),
                imageReader.readImage(CLOUD_PATH, true));
        this.imageReader = imageReader;
        this.removeRainDrop = removeRainDrop;
        this.addRainDrop = addRainDrop;
        this.rainDrops = new ArrayList<>();
        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        this.setTag(CLOUD_TAG);

    }


    public void moveCloud(WindowController windowController, Camera camera) {
        float screenWidth = windowController.getWindowDimensions().x();
        float startX = camera.getTopLeftCorner().x();
        float endX = screenWidth + camera.getTopLeftCorner().x();
        new Transition<>(
                this,
                (Float x) -> this.setTopLeftCorner(new Vector2(x, this.getTopLeftCorner().y())),
                startX,
                endX,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                (endX - startX) / CLOUD_SPEED,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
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
            this.rainDrops.add(rainDrop);
            addRainDrop.accept(rainDrop, WATER_DROP_LAYER);
            new Transition<>(
                    rainDrop,
                    rainDrop.renderer()::setOpaqueness,
                    1f,
                    0f,
                    Transition.LINEAR_INTERPOLATOR_FLOAT,
                    TIME_OF_RAIN,
                    Transition.TransitionType.TRANSITION_ONCE,
                    () -> {
                        rainDrops.remove(rainDrop);
                        removeRainDrop.accept(rainDrop, WATER_DROP_LAYER);
                    }
            );
        }
    }


    @Override
    public void onAvatarJump() {
        Random random = new Random();
        int randomNumberForRain = random.nextInt(MIN_NUM_DROPS, MAX_NUM_DROPS);
        createRain(this.imageReader, randomNumberForRain, this.removeRainDrop);
        System.out.println("The avatar jumped!");
    }


}


