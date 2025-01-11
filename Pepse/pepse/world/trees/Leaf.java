package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import java.util.Random;

public class Leaf extends GameObject {
    public static final String LEAF_BLOCK_NAME = "leaf";
    public static final float INITIAL_LEAF_ANGLE = 0f;
    public static final float FINAL_LEAF_ANGLE = 30f;
    public static final float LEAF_DIMENSION_CHANGE_FACTOR = (float) 2/3;
    public static final float TRANSITION_TIME = 0.5f;
    public static final int LEAF_SIZE = 15;

    private Random rand;

    public Leaf(Vector2 topLeftCorner, Vector2 leafDimensions, Renderable renderable){
        super(topLeftCorner, leafDimensions, renderable);
        this.setTag(LEAF_BLOCK_NAME);
        this.rand = new Random();
        scheduledLeafsTransitions();
    }

    private void scheduledLeafsTransitions(){
        float delay = rand.nextFloat();
        new ScheduledTask(this, delay, false, () -> leafTransitions(this));
    }

    private void leafTransitions(GameObject leafBlock) {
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
}
