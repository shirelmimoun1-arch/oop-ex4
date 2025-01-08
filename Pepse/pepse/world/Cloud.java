package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.ImageReader;
import danogl.gui.WindowController;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;


public class Cloud extends GameObject implements AvatarObserver {
    private static final Color BASE_CLOUD_COLOR = new Color(255, 255, 255);
    private static final float CLOUD_SPEED = 100f;
    private static final String CLOUD_TAG = "cloud";
    private static final String CLOUD_PATH = "assets/cloud.jpeg";
    private final ImageReader imageReader;
    public List<GameObject> rainDrops;
    private BiConsumer<GameObject, Integer> removeRainDrop;
    private BiConsumer<GameObject, Integer> addRainDrop;
    private static final int WATER_DROP_LAYER = -10;
    private GameObject cloud;


    public Cloud(ImageReader imageReader, BiConsumer<GameObject, Integer> removeRainDrop,
                 BiConsumer<GameObject, Integer> addRainDrop,Vector2 position) {
        super(position, new Vector2(Block.SIZE * 6, Block.SIZE * 6),
                imageReader.readImage(CLOUD_PATH, true));
        this.imageReader = imageReader;
        this.removeRainDrop = removeRainDrop;
        this.addRainDrop = addRainDrop;
        this.rainDrops = new ArrayList<>();
//        this.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
//        this.setTag(CLOUD_TAG);
        createCloud(position);
    }


    public void createCloud(Vector2 position) {
        Renderable cloudImage = imageReader.readImage(CLOUD_PATH, true);
        this.cloud = new GameObject(position, new Vector2(Block.SIZE * 6, Block.SIZE * 6), cloudImage);
        this.cloud.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        cloud.setTag(CLOUD_TAG);
    }



    public void moveCloud(GameObject cloud, WindowController windowController) {
        float screenWidth = windowController.getWindowDimensions().x();
        float startX = -cloud.getDimensions().x();
        float endX = screenWidth + cloud.getDimensions().x();
        new Transition<>(
                cloud,
                (Float x) -> cloud.setTopLeftCorner(new Vector2(x, cloud.getTopLeftCorner().y())),
                startX,
                endX,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                (endX - startX) / CLOUD_SPEED,
                Transition.TransitionType.TRANSITION_ONCE,
                null
        );
    }

    private void createRain(Vector2 cloudPlace, ImageReader imageReader, int numDrops,
                            BiConsumer<GameObject, Integer> removeRainDrop) {
        Vector2 cloudPosition = this.getCenter(); // תמיד קבל את המיקום הנוכחי של הענן
        for (int i = 0; i < numDrops; i++) {
            Random random = new Random();
            float randomOffset = random.nextFloat() * 30 - Block.SIZE;
            Vector2 dropPosition = new Vector2(cloudPosition.x() + randomOffset,
                    cloudPosition.y() + randomOffset);
            RainDrop rainDrop = new RainDrop(dropPosition, imageReader);
            this.rainDrops.add(rainDrop);
            addRainDrop.accept(rainDrop, WATER_DROP_LAYER);
            new Transition<>(
                    rainDrop,
                    rainDrop.renderer()::setOpaqueness,
                    1f,
                    0f,
                    Transition.LINEAR_INTERPOLATOR_FLOAT,
                    2f,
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
        Vector2 cloudPosition = this.cloud.getTopLeftCorner();
        Random random = new Random();
        int randomNumberForRain = random.nextInt(3, 6);
        createRain(cloudPosition, this.imageReader, randomNumberForRain, this.removeRainDrop);
        System.out.println("The avatar jumped!");
    }
}
