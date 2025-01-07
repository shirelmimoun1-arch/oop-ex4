package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.world.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class Tree extends GameObject {
    private static final int MIN_TRUNK_HEIGHT = 6;
    private static final int MAX_TRUNK_HEIGHT = 12;
    private static final int LEAVES_RADIUS = 6;
    private static final int LEAF_SIZE = 15;
    private static final String TRUNK_BLOCK_NAME = "trunk block";
    private static final String LEAF_BLOCK_NAME = "leaf block";
    public static final String FRUIT_NAME = "fruit";
    private final Vector2 topLeftCorner;
    private final Renderable trunkRenderable;
    private final Renderable leavesRenderable;
    private final Renderable fruitRenderable;
    private final Consumer<Float> increaseAvatarsEnergy;
    private final List<Block> trunk;
    private final List<Block> leaves;
    private final List<GameObject> fruits;
    private final Random rand;

    public Tree(Vector2 topLeftCorner, Vector2 dimensions, Renderable trunkRenderable,
                Renderable leafRenderable, Renderable fruitRenderable, Consumer<Float> increaseAvatarsEnergy) {
        super(topLeftCorner, dimensions, null);
        this.topLeftCorner = topLeftCorner;
        this.trunkRenderable = trunkRenderable;
        this.leavesRenderable = leafRenderable;
        this.fruitRenderable = fruitRenderable;
        this.increaseAvatarsEnergy = increaseAvatarsEnergy;
        this.rand = new Random();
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
                Vector2 blockPosition = leaf.getTopLeftCorner();
                GameObject fruit = new Fruit(blockPosition, new Vector2(
                        (float) LEAF_SIZE, (float) LEAF_SIZE), fruitRenderable, increaseAvatarsEnergy);
                leaf.renderer().setRenderable(null);
                fruit.setTag(FRUIT_NAME);
                fruits.add(fruit);
            }
        }
    }

    private void createTrunk() {
        int trunkHeight = MIN_TRUNK_HEIGHT + new Random().nextInt(MAX_TRUNK_HEIGHT - MIN_TRUNK_HEIGHT);
        for (int i = 0; i < trunkHeight; i++) {
            Vector2 blockPosition = topLeftCorner.add(new Vector2(0, -i * Block.SIZE));
            Block trunkBlock = new Block(blockPosition, trunkRenderable);
            trunkBlock.setTag(TRUNK_BLOCK_NAME);
            trunk.add(trunkBlock);
        }
    }

    private void createLeaves() {
        Vector2 centerLeavesHeight = trunk.getLast().getCenter();
        for (int x = -LEAVES_RADIUS; x <= LEAVES_RADIUS; x++){
            for (int y = -LEAVES_RADIUS; y <= LEAVES_RADIUS; y++){
                if (rand.nextFloat() < 0.5) {
                    Vector2 blockPosition = centerLeavesHeight.add(new Vector2(x * LEAF_SIZE,
                            y * LEAF_SIZE));
                    Block leafBlock = new Block(blockPosition, leavesRenderable);
                    leafBlock.setDimensions(new Vector2(LEAF_SIZE, LEAF_SIZE));
                    leafBlock.setTag(LEAF_BLOCK_NAME);
                    leaves.add(leafBlock);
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
        float transitionTime = 1f;
        new Transition<>(
                leafBlock,
                leafBlock.renderer()::setRenderableAngle, 
                0f, // initial transition value
                30f, // final transition value
                Transition.LINEAR_INTERPOLATOR_FLOAT,// use a cubic interpolator
                transitionTime, // transition fully over half a day
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH, // Choose appropriate ENUM value
                null);// nothing further to execute upon reaching final value
        new Transition<>(
                leafBlock,
                size -> leafBlock.setDimensions(new Vector2(size, LEAF_SIZE)),
                (float)((2*LEAF_SIZE)/3),
                (float)LEAF_SIZE,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                transitionTime,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH, // Choose appropriate ENUM value
                null
        );
    }

    public List<Block> getTrunk() {
        return trunk;
    }

    public List<Block> getLeaves() {
        return leaves;
    }

    public List<GameObject> getFruits() {
        return fruits;
    }
}
