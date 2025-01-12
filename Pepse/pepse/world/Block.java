package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/***
 * Represents a block.
 * Use for the terrain, and tree.
 */
public class Block extends GameObject {
    /**
     * Size of the block.
     */
    public static final int SIZE = 30;

    /**
     * Cons
     * @param topLeftCorner - top left corner of the block.
     * @param renderable - renderable of the block.
     */
    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
    }
}
