package pepse.world.trees;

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
import java.util.function.Consumer;
import java.util.function.Function;

public class Flora {
    private static final Color TRUNK_COLOR = new Color(100, 50, 20);
    private static final Color LEAF_COLOR = new Color(50, 200, 30);
    private static final Color FRUIT_COLOR = new Color(255, 50, 30);
    private final Function<Float, Float> groundHeightAt;
    private final Consumer<Float> fruitStrategy;
    private final Renderable trunkRenderable;
    private final Random rand;
    private final RectangleRenderable leafRenderable;
    private final OvalRenderable fruitRenderable;

    public Flora(Function<Float, Float> groundHeightAt, Consumer<Float> fruitStrategy) {
        this.groundHeightAt = groundHeightAt;
        this.fruitStrategy = fruitStrategy;
        this.trunkRenderable = new RectangleRenderable(ColorSupplier.approximateColor(TRUNK_COLOR));
        this.leafRenderable = new RectangleRenderable(ColorSupplier.approximateColor(LEAF_COLOR));
        this.fruitRenderable = new OvalRenderable(ColorSupplier.approximateColor(FRUIT_COLOR));
        this.rand = new Random();
    }

    public List<Tree> createInRange(int minX, int maxX) {
        List<Tree> trees = new ArrayList<>();
        int startX = (int) Math.floor(minX / (double) Block.SIZE) * Block.SIZE;
        int endX = (int) Math.ceil(maxX / (double) Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            if(this.rand.nextFloat() < 0.1){
                Vector2 treePosition = new Vector2(x, groundHeightAt.apply((float)x) - Block.SIZE);
                Tree tree = new Tree(treePosition, new Vector2(Block.SIZE, Block.SIZE), this.trunkRenderable,
                        this.leafRenderable, this.fruitRenderable, this.fruitStrategy);
                trees.add(tree);
            }
        }
        return trees;
    }
}
