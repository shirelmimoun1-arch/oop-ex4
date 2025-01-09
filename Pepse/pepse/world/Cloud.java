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
    private Vector2 cloudPosition;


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
        //Vector2 cloudPosition = this.getTopLeftCorner();
        Vector2 cloudVelocity = this.getVelocity();
        for (int i = 0; i < numDrops; i++) {
            Random random = new Random();
            float randomOffset = random.nextFloat() * 30 - Block.SIZE;
//            float randomOffset =0;
            Vector2 dropPosition = new Vector2(
                    this.cloudPosition.x() + randomOffset,
                    this.cloudPosition.y() + randomOffset);
            RainDrop rainDrop = new RainDrop(dropPosition, imageReader,cloudVelocity);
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
//        Vector2 cloudPosition = this.getCenter();
        Random random = new Random();
        int randomNumberForRain = random.nextInt(3, 6);
        createRain(this.imageReader, randomNumberForRain, this.removeRainDrop);
        System.out.println("The avatar jumped!");
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        this.cloudPosition = this.getCenter();
        //System.out.println(this.getCenter());

    }
}



//package pepse.world;
//
//import danogl.GameObject;
//import danogl.collisions.Layer;
//import danogl.components.CoordinateSpace;
//import danogl.components.Transition;
//import danogl.gui.ImageReader;
//import danogl.gui.WindowController;
//import danogl.gui.rendering.RectangleRenderable;
//import danogl.gui.rendering.Renderable;
//import danogl.util.Vector2;
//import pepse.util.ColorSupplier;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Random;
//import java.util.function.BiConsumer;
//import java.util.function.Consumer;
//
//
//public class Cloud implements AvatarObserver {
//    private static final Color BASE_CLOUD_COLOR = new Color(255, 255, 255);
//    private static final float CLOUD_SPEED = 100f;
//    private final ImageReader imageReader;
//    private List<Block> cloudBlocks;
//    public List<GameObject> rainDrops;
//    private BiConsumer<GameObject, Integer> removeRainDrop;
//    private BiConsumer<GameObject, Integer> addRainDrop;
//    private static final int WATER_DROP_LAYER = -10;
//
//
//    public Cloud(ImageReader imageReader, BiConsumer<GameObject, Integer> removeRainDrop, BiConsumer<GameObject, Integer> addRainDrop) {
//        this.imageReader = imageReader;
//        this.removeRainDrop = removeRainDrop;
//        this.addRainDrop = addRainDrop;
//        this.rainDrops = new ArrayList<>();
//
//
//    }
//
//    private List<Block> createCloud(Vector2 position) {
//        List<List<Integer>> cloudShape = List.of(
//                List.of(0, 1, 1, 0, 0, 0),
//                List.of(1, 1, 1, 0, 1, 0),
//                List.of(1, 1, 1, 1, 1, 1),
//                List.of(1, 1, 1, 1, 1, 1),
//                List.of(0, 1, 1, 1, 0, 0),
//                List.of(0, 0, 0, 0, 0, 0)
//        );
//
//        this.cloudBlocks = new ArrayList<>();
//
//        for (int i = 0; i < cloudShape.size(); i++) {
//            for (int j = 0; j < cloudShape.get(i).size(); j++) {
//                if (cloudShape.get(i).get(j) == 1) {
//                    Vector2 blockPosition = position.add(new Vector2(j, i).mult(Block.SIZE));
//                    Color color = ColorSupplier.approximateMonoColor(BASE_CLOUD_COLOR);
//                    Renderable renderable = new RectangleRenderable(color);
//                    Block cloudBlock = new Block(blockPosition, renderable);
//                    cloudBlock.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
//                    cloudBlock.setTag("cloud");
//                    cloudBlocks.add(cloudBlock);
//
//                }
//            }
//        }
//        return cloudBlocks;
//    }
//
//    public List<Block> createCloudOutsideLeft(Vector2 screenDimensions) {
//        Vector2 cloudPosition = new Vector2(Block.SIZE, screenDimensions.y() / 4);
//        System.out.println(Block.SIZE);
//        return createCloud(cloudPosition);
//    }
//
//    public void moveCloud(List<Block> cloudBlocks, WindowController windowController) {
//        float screenWidth = windowController.getWindowDimensions().x();
//        float startX = -cloudBlocks.size() * Block.SIZE;
//        float endX = screenWidth + cloudBlocks.size() * Block.SIZE;
//
//        for (Block block : cloudBlocks) {
//            Vector2 initialPos = block.getTopLeftCorner();
//            float relativeX = initialPos.x() - cloudBlocks.get(0).getTopLeftCorner().x();
//            new Transition<>(
//                    block,
//                    (Float x) -> block.setTopLeftCorner(new Vector2(x + relativeX, initialPos.y())),
//                    startX,
//                    endX,
//                    Transition.LINEAR_INTERPOLATOR_FLOAT,
//                    (endX - startX) / CLOUD_SPEED,
//                    Transition.TransitionType.TRANSITION_ONCE,
//                    null
//            );
//        }
//    }
//
//    private void createRain(Vector2 cloudPlace, ImageReader imageReader, int numDrops, BiConsumer<GameObject, Integer> removeRainDrop) {
//        for (int i = 0; i < numDrops; i++) {
//            Random random = new Random();
//            float randomOffset = random.nextFloat() * 30 - Block.SIZE;
//            Vector2 dropPosition = new Vector2(cloudPlace.x() + randomOffset, cloudPlace.y() + randomOffset);
//            RainDrop rainDrop = new RainDrop(dropPosition, imageReader,new Vector2(CLOUD_SPEED,0) );
//            this.rainDrops.add(rainDrop);
//            addRainDrop.accept(rainDrop, WATER_DROP_LAYER);
//            new Transition<>(
//                    rainDrop,
//                    rainDrop.renderer()::setOpaqueness,
//                    1f,
//                    0f,
//                    Transition.LINEAR_INTERPOLATOR_FLOAT,
//                    2f,
//                    Transition.TransitionType.TRANSITION_ONCE,
//                    () -> {
//                        rainDrops.remove(rainDrop);
//                        removeRainDrop.accept(rainDrop, WATER_DROP_LAYER);
//                    }
//            );
//        }
//    }
//
//
//    @Override
//    public void onAvatarJump() {
//        Vector2 cloudPosition = this.cloudBlocks.get(cloudBlocks.size() / 2).getCenter();
//        Random random = new Random();
//        int randomNumberForRain = random.nextInt(3, 6);
//        createRain(cloudPosition, this.imageReader, randomNumberForRain, this.removeRainDrop);
//        System.out.println("The avatar jumped!");
//    }
//}
//
