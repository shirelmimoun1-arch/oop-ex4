package pepse.world.trees;

import danogl.GameObject;
import danogl.util.Vector2;
import pepse.world.Block;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * This class is responsible for creating trees in the game.
 */
public class Flora {
    /**
     *The probability of a tree being generated at a given position.
     */
    public static final double TREE_RANDOMNESS_BOUND = 0.1;

    private final Function<Float, Float> groundHeightAt;
    private final Consumer<Float> fruitStrategy;
    private final int globalSeed;
    private final BiConsumer<GameObject, Integer> addObject;
    private final BiConsumer<GameObject, Integer> removeObject;

    /**
     * Constructor for the Flora class.
     * @param groundHeightAt - A function that returns the ground height at a given x coordinate.
     * @param fruitStrategy - A strategy for creating fruits.
     * @param globalSeed - The global seed for the game.
     * @param addObject - A consumer for adding game objects.
     * @param removeObject - A consumer for removing game objects.
     */
    public Flora(Function<Float, Float> groundHeightAt, Consumer<Float> fruitStrategy,
                 int globalSeed, BiConsumer<GameObject, Integer> addObject,
                 BiConsumer<GameObject, Integer> removeObject) {
        this.groundHeightAt = groundHeightAt;
        this.fruitStrategy = fruitStrategy;
        this.globalSeed = globalSeed;
        this.addObject = addObject;
        this.removeObject = removeObject;
    }

    /**
     * Create trees in the given range.
     * @param minX - The minimum x value of the range.
     * @param maxX - The maximum x value of the range.
     * @return List of trees.
     */
    public List<Tree> createInRange(int minX, int maxX) {
        List<Tree> trees = new ArrayList<>();
        int startX = (int) Math.floor(minX / (double) Block.SIZE) * Block.SIZE;
        int endX = (int) Math.ceil(maxX / (double) Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            Random random = new Random(Objects.hash(x, globalSeed));
            if(random.nextFloat() < TREE_RANDOMNESS_BOUND){
                Vector2 treePosition = new Vector2(x, groundHeightAt.apply((float)x) - Block.SIZE);
                Tree tree = new Tree(treePosition, this.fruitStrategy, random, addObject, removeObject);
                trees.add(tree);
            }
        }
        return trees;
    }
}
