package pepse.world.trees;

import danogl.GameObject;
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
    public static final Color LEAF_COLOR = new Color(50, 200, 30);
    public static final Color TRUNK_COLOR = new Color(100, 50, 20);
    public static final Color FRUIT_COLOR = new Color(255, 50, 30);
    public static final int MIN_TRUNK_HEIGHT = 6;
    public static final int MAX_TRUNK_HEIGHT = 11;
    public static final int LEAVES_RADIUS = 6;
    public static final String TRUNK_BLOCK_NAME = "trunk";
    public static final double LEAF_RANDOMNESS_BOUND = 0.5;
    public static final double FRUIT_RANDOMNESS_BOUND = 0.3;
    public static final int TRUNK_X_POSITION = 0;

    private final Vector2 treePosition;
    private final Consumer<Float> fruitStrategy;
    private final List<Block> trunk;
    private final List<GameObject> leaves;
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
                Random rand, BiConsumer<? extends GameObject, Integer> addObject,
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
        ArrayList<GameObject> leavesToRemove = new ArrayList<>();
        for (GameObject leaf : leaves) {
            if(rand.nextFloat() < FRUIT_RANDOMNESS_BOUND) {
                if (leaf.getCenter().x() < treePosition.x() - Block.SIZE ||
                        leaf.getCenter().x() > treePosition.x() + Block.SIZE) {
                    leavesToRemove.add(leaf);
                    Renderable fruitRenderable = new OvalRenderable
                            (ColorSupplier.approximateColor(FRUIT_COLOR));
                    Vector2 fruitPosition = leaf.getTopLeftCorner();
                    GameObject fruit = new Fruit(fruitPosition, new Vector2(Leaf.LEAF_SIZE, Leaf.LEAF_SIZE),
                            fruitRenderable, fruitStrategy);
                    fruits.add(fruit);
//                    removeObject.accept(leaf, PepseGameManager.SCENERY_LAYER);
//                addObject.accept(fruit, Layer.STATIC_OBJECTS);
                }
            }
        }
        leaves.removeAll(leavesToRemove);
    }

    private void createTrunk() {
        int trunkHeight = MIN_TRUNK_HEIGHT + rand.nextInt(MAX_TRUNK_HEIGHT - MIN_TRUNK_HEIGHT);
        for (int i = 0; i < trunkHeight; i++) {
            Renderable trunkRenderable = new RectangleRenderable(ColorSupplier.approximateColor(TRUNK_COLOR));
            Vector2 blockPosition = treePosition.add(new Vector2(TRUNK_X_POSITION, -i * Block.SIZE));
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
                if (rand.nextFloat() < LEAF_RANDOMNESS_BOUND) {
                    Renderable leafRenderable = new RectangleRenderable(
                            ColorSupplier.approximateColor(LEAF_COLOR));
                    Vector2 blockPosition = centerLeavesHeight.add(new Vector2(x * Leaf.LEAF_SIZE,
                            y * Leaf.LEAF_SIZE));
                    Vector2 leafDimension = new Vector2(Leaf.LEAF_SIZE, Leaf.LEAF_SIZE);
                    GameObject leafBlock = new Leaf(blockPosition, leafDimension, leafRenderable);
                    leaves.add(leafBlock);
//                    addObject.accept(leafBlock, Layer.STATIC_OBJECTS);

                }
            }
        }
    }

    /**
     * Getter to the leaves list.
     * @return List of the leaves blocks.
     */
    public List<GameObject> getLeaves() {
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
