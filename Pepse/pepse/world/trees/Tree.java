package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.world.Block;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Represents a tree in the game.
 */
public class Tree {
    private static final Color LEAF_COLOR = new Color(50, 200, 30);
    private static final Color TRUNK_COLOR = new Color(100, 50, 20);
    private static final Color FRUIT_COLOR = new Color(255, 50, 30);
    private static final float INITIAL_LEAF_ANGLE = 0f;
    private static final float FINAL_LEAF_ANGLE = 30f;
    private static final float LEAF_DIMENSION_CHANGE_FACTOR = (float) 2/3;
    private static final int MIN_TRUNK_HEIGHT = 6;
    private static final int MAX_TRUNK_HEIGHT = 11;
    private static final int LEAVES_RADIUS = 6;
    private static final int LEAF_SIZE = 15;
    public static final String TRUNK_BLOCK_NAME = "trunk";
    private static final String LEAF_BLOCK_NAME = "leaf";
    public static final String FRUIT_NAME = "fruit";
    public static final float TRANSITION_TIME = 0.5f;
    private final Vector2 treePosition;
    private final Consumer<Float> fruitStrategy;
    private final List<Block> trunk;
    private final List<Block> leaves;
    private final List<GameObject> fruits;
    private final Random rand;
//    private final BiConsumer<GameObject, Integer> addObject;
//    private final BiConsumer<GameObject, Integer> removeObject;

    /**
     * Create a tree object.
     * @param treePosition - position of the tree.
     * @param fruitStrategy - strategy for the fruit.
     * @param rand - random object.
     * @param addObject - function to add object to the game.
     * @param removeObject - function to remove object from the game.
     */
    public Tree(Vector2 treePosition, Consumer<Float> fruitStrategy,
                Random rand, BiConsumer<GameObject, Integer> addObject,
                BiConsumer<GameObject, Integer> removeObject) {
        this.treePosition = treePosition;
        this.fruitStrategy = fruitStrategy;
        this.rand = rand;
//        this.addObject = addObject;
//        this.removeObject = removeObject;
        this.trunk = new ArrayList<>();
        this.leaves = new ArrayList<>();
        this.fruits = new ArrayList<>();
        createTrunk();
        createLeaves();
        createFruit();
    }

    private void createFruit() {
        for (Block leaf : leaves) {
            if(rand.nextFloat() < 0.3) {
                if (leaf.getCenter().x() < treePosition.x() - Block.SIZE ||
                        leaf.getCenter().x() > treePosition.x() + Block.SIZE) {
                    Renderable fruitRenderable = new OvalRenderable
                            (ColorSupplier.approximateColor(FRUIT_COLOR));
                    Vector2 fruitPosition = leaf.getTopLeftCorner();
                    GameObject fruit = new Fruit(fruitPosition, new Vector2(LEAF_SIZE, LEAF_SIZE),
                            fruitRenderable, fruitStrategy);
                    leaf.renderer().setRenderable(null);
                    fruit.setTag(FRUIT_NAME);
                    fruits.add(fruit);
//                addObject.accept(fruit, Layer.STATIC_OBJECTS);
                }
            }
        }
    }

    private void createTrunk() {
        int trunkHeight = MIN_TRUNK_HEIGHT + rand.nextInt(MAX_TRUNK_HEIGHT - MIN_TRUNK_HEIGHT);
        for (int i = 0; i < trunkHeight; i++) {
            Renderable trunkRenderable = new RectangleRenderable(ColorSupplier.approximateColor(TRUNK_COLOR));
            Vector2 blockPosition = treePosition.add(new Vector2(0, -i * Block.SIZE));
            Block trunkBlock = new Block(blockPosition, trunkRenderable);
            trunkBlock.setTag(TRUNK_BLOCK_NAME);
            trunk.add(trunkBlock);
//            addObject.accept(trunkBlock, Layer.STATIC_OBJECTS);
        }
    }

    private void createLeaves() {
        Vector2 centerLeavesHeight = trunk.get(trunk.size() - 1).getCenter();
        for (int x = -LEAVES_RADIUS; x <= LEAVES_RADIUS; x++){
            for (int y = -LEAVES_RADIUS; y <= LEAVES_RADIUS; y++){
                if (rand.nextFloat() < 0.5) {
                    Renderable leafRenderable = new RectangleRenderable(
                            ColorSupplier.approximateColor(LEAF_COLOR));
                    Vector2 blockPosition = centerLeavesHeight.add(new Vector2(x * LEAF_SIZE,
                            y * LEAF_SIZE));
                    Block leafBlock = new Block(blockPosition, leafRenderable);
                    leafBlock.setDimensions(new Vector2(LEAF_SIZE, LEAF_SIZE));
                    leafBlock.setTag(LEAF_BLOCK_NAME);
                    leaves.add(leafBlock);
//                    addObject.accept(leafBlock, Layer.STATIC_OBJECTS);
                    scheduledLeafsTransitions(leafBlock);
                }
            }
        }
    }

    private void scheduledLeafsTransitions(Block leafBlock){
        float delay = rand.nextFloat();
        new ScheduledTask(leafBlock, delay, false, () -> leafTransitions(leafBlock));
    }

    private void leafTransitions(Block leafBlock) {
        new Transition<>(
                leafBlock,
                leafBlock.renderer()::setRenderableAngle,
                INITIAL_LEAF_ANGLE,
                FINAL_LEAF_ANGLE,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                TRANSITION_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);
        new Transition<>(
                leafBlock,
                size -> leafBlock.setDimensions(new Vector2(size, LEAF_SIZE)),
                (float)LEAF_SIZE,
                (float)LEAF_SIZE * LEAF_DIMENSION_CHANGE_FACTOR,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                TRANSITION_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null
        );
    }

    /**
     * Getter to the leaves list.
     * @return List of the leaves blocks.
     */
    public List<Block> getLeaves() {
        return leaves;
    }

    /**
     * Getter to the trunk list
     * @return List of the trunk blocks.
     */
    public List<Block> getTrunk() {
        return trunk;
    }

    /**
     * Getter to the fruits list
     * @return List of the fruits game objects.
     */
    public List<GameObject> getFruits() {
        return fruits;
    }
}
