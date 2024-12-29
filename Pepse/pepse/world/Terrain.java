package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.util.NoiseGenerator;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Terrain {
    private int groundHeightAtX0;
    private double seed;
    private NoiseGenerator noiseGenerator;
    private static final Color BASE_GROUND_COLOR = new Color(212, 123, 74);

    public Terrain(Vector2 windowDimensions, int seed){
        this.groundHeightAtX0 = (int)windowDimensions.y() * (2/3);
        this.seed = seed;
        this.noiseGenerator = new NoiseGenerator(this.seed, this.groundHeightAtX0);
    }

    public float groundHeightAt(float x) {
        float noise = (float) noiseGenerator.noise(x, Block.SIZE *7);
        return groundHeightAtX0 + noise;
    }

    public List<Block> createInRange(int minX, int maxX) {
        Renderable renderable = new RectangleRenderable(ColorSupplier.approximateColor(BASE_GROUND_COLOR));
        List<Block> blocksList = new ArrayList<>();
        for (int i = getCloseX(minX); i <= getCloseX(maxX); i += Block.SIZE) {
            Block block = new Block(Vector2.ZERO, renderable);
            blocksList.add(block);
        }
        return blocksList;
    }

    private int getCloseX(int x){
        int closeFromUp = (x / Block.SIZE) * Block.SIZE;
        int closeFromDown = ((x + Block.SIZE - 1) / Block.SIZE) * Block.SIZE;
        return Math.abs(closeFromUp - closeFromDown);
    }

}
