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


public class Flora {
    public static final double TREE_RANDOMNESS_BOUND = 0.1;

    private final Function<Float, Float> groundHeightAt;
    private final Consumer<Float> fruitStrategy;
    private final int globalSeed;

    public Flora(Function<Float, Float> groundHeightAt, Consumer<Float> fruitStrategy,
                 int globalSeed) {
        this.groundHeightAt = groundHeightAt;
        this.fruitStrategy = fruitStrategy;
        this.globalSeed = globalSeed;
    }

    public List<Tree> createInRange(int minX, int maxX) {
        List<Tree> trees = new ArrayList<>();
        int startX = (int) Math.floor(minX / (double) Block.SIZE) * Block.SIZE;
        int endX = (int) Math.ceil(maxX / (double) Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            Random random = new Random(Objects.hash(x, globalSeed));
            if(random.nextFloat() < TREE_RANDOMNESS_BOUND){
                Vector2 treePosition = new Vector2(x, groundHeightAt.apply((float)x) - Block.SIZE);
                Tree tree = new Tree(treePosition, this.fruitStrategy, random);
                trees.add(tree);
            }
        }
        return trees;
    }
}
