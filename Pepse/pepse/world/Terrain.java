package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.util.NoiseGenerator;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Terrain for the game.
 */
public class Terrain {
    /**
     * A factor used to determine the ground height at the starting x-coordinate.
     */
    public static final float HORIZONTAL_FACTOR = (float) 2 / 3;
    /**
     * The depth of the terrain.
     */
    public static final int TERRAIN_DEPTH = 20;
    /**
     * Tag for the ground object.
     */
    public static final String GROUND_TAG = "ground";
    /**
     * Tag for the two first ground layer in terrain.
     */
    public static final String SURFACE_TAG = "surface";
    /**
     * The first layer of the terrain.
     */
    private static final int FIRST_LAYER = 0;
    /**
     * The second layer of the terrain.
     */
    private static final int SECOND_LAYER = 1;
    /**
     * The color of the ground.
     */
    public static final Color BASE_GROUND_COLOR = new Color(212, 123, 74);
    /**
     * A factor used to determine the noise value.
     */
    public static final float NOISE_FACTOR =7f;

    private final int groundHeightAtX0;
    private final NoiseGenerator noiseGenerator;

    /**
     * Constructor for Terrain object.
     * @param windowDimensions - dimensions of the window.
     * @param seed - seed for the noise generator.
     */
    public Terrain(Vector2 windowDimensions, int seed) {
        this.groundHeightAtX0 = (int) (windowDimensions.y() * HORIZONTAL_FACTOR);
        this.noiseGenerator = new NoiseGenerator(seed, this.groundHeightAtX0);
    }

    /**
     * Calculates the ground height at a given x coordinate.
     * @param x - x coordinate.
     * @return - ground height at x coordinate.
     */
    public float groundHeightAt(float x) {
        float noise = (float) noiseGenerator.noise(x, Block.SIZE * NOISE_FACTOR);
        return groundHeightAtX0 + noise;
    }

    /**
     * Creates a list of blocks within a given range.
     * @param minX - minimum x coordinate.
     * @param maxX - maximum x coordinate.
     * @return - list of blocks in the given range.
     */
    public List<Block> createInRange(int minX, int maxX) {
        List<Block> blocksList = new ArrayList<>();
        int startX = (int) Math.floor(minX / (double) Block.SIZE) * Block.SIZE;
        int endX = (int) Math.ceil(maxX / (double) Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            float groundHeight = (float) Math.floor(groundHeightAt(x) / Block.SIZE) * Block.SIZE;
            for (int i = 0; i < TERRAIN_DEPTH; i++) {
                Renderable renderable = new RectangleRenderable(
                        ColorSupplier.approximateColor(BASE_GROUND_COLOR));
                Vector2 blockPosition = new Vector2(x, groundHeight + i * Block.SIZE);
                Block block = new Block(blockPosition, renderable);
                blocksList.add(block);
                if (i == FIRST_LAYER || i == SECOND_LAYER){
                    block.setTag(SURFACE_TAG);
                }
                else {
                    block.setTag(GROUND_TAG);
                }
            }
        }
        return blocksList;
    }

}