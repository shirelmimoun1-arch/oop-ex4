package pepse.world;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Vector2;
import pepse.world.trees.Tree;

import java.awt.event.KeyEvent;

public class Avatar extends GameObject {
    private static final float VELOCITY_X = 400;
    private static final float VELOCITY_Y = -650;
    private static final float GRAVITY = 600;
    private final UserInputListener inputListener;
    private float energy;
    public static final float MAX_ENERGY = 100;
    private static final float MIN_ENERGY = 0;
    private static final float ENERGY_INCREMENT = 1;
    private static final float ENERGY_DECREMENT_LEFT_RIGHT = 0.5f;
    private static final float ENERGY_DECREMENT_JUMP = 10;
    private final AnimationRenderable idleAnimation;
    private final AnimationRenderable runAnimation;
    private final AnimationRenderable jumpAnimation;
    private boolean isFacingRight = true;

    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader) {
        super(topLeftCorner, Vector2.ONES.mult(50),
                imageReader.readImage("assets/idle_0.png", true));
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.energy = MAX_ENERGY;
        this.idleAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage("assets/idle_0.png", true),
                imageReader.readImage("assets/idle_1.png", true),
                imageReader.readImage("assets/idle_2.png", true),
                imageReader.readImage("assets/idle_3.png", true),
        }, 0.1);
        this.runAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage("assets/run_0.png", true),
                imageReader.readImage("assets/run_1.png", true),
                imageReader.readImage("assets/run_2.png", true),
                imageReader.readImage("assets/run_3.png", true),
                imageReader.readImage("assets/run_4.png", true),
                imageReader.readImage("assets/run_5.png", true)
        }, 0.1);

        this.jumpAnimation = new AnimationRenderable(new ImageRenderable[]{
                imageReader.readImage("assets/jump_0.png", true),
                imageReader.readImage("assets/jump_1.png", true),
                imageReader.readImage("assets/jump_2.png", true),
                imageReader.readImage("assets/jump_3.png", true)
        }, 0.1);
    }

    public float getEnergy() {
        return this.energy;
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        float xVel = 0;
        if (this.energy > MIN_ENERGY) {
            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                    && getVelocity().y() == 0
                    && this.energy >= MIN_ENERGY + ENERGY_DECREMENT_JUMP) {
                transform().setVelocityY(VELOCITY_Y);
                decreaseEnergy(ENERGY_DECREMENT_JUMP);
                renderer().setRenderable(jumpAnimation);
            } if(inputListener.isKeyPressed(KeyEvent.VK_LEFT) &&
                    inputListener.isKeyPressed(KeyEvent.VK_RIGHT) &&
                    getVelocity().y() == 0){
                increaseEnergy(ENERGY_INCREMENT);
                renderer().setRenderable(idleAnimation);
                System.out.println("energy: " + this.energy);
            } if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) && this.energy >=
                    MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel = -VELOCITY_X;
                if(getVelocity().y() == 0){
                    decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);
                }
                renderer().setRenderable(runAnimation);
                if (isFacingRight) {
                    renderer().setIsFlippedHorizontally(true);
                    isFacingRight = false;
                }
            } if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT) && this.energy >=
                    MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel += VELOCITY_X;
                if(getVelocity().y() == 0){
                    decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);
                }
                renderer().setRenderable(runAnimation);
                if (!isFacingRight) {
                    renderer().setIsFlippedHorizontally(false);
                    isFacingRight = true;
                }
            }
            transform().setVelocityX(xVel);
        }
        if ((getVelocity().y() == 0 && getVelocity().x() == 0)) {
            increaseEnergy(ENERGY_INCREMENT);
            renderer().setRenderable(idleAnimation);
            System.out.println("energy: " + this.energy);
        }
    }

    // tried to implement the second option, without success
//    @Override
//    public void onCollisionStay(GameObject other, Collision collision) {
//        super.onCollisionStay(other, collision);
//        if (collision.getNormal().x() != 0 && other.getTag().equals("surface ground")) {
//            transform().setVelocityX(0); // Prevent horizontal movement
//
//            // If movement keys are pressed, avatar is stuck, so switch to idle animation and regain energy
//            if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) || inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
//                renderer().setRenderable(idleAnimation);
//                increaseEnergy();
//                System.out.println("########################################");
//            }
//        }
//    }

    public void increaseEnergy(float increment) {
        this.energy += increment;
        if (this.energy > MAX_ENERGY) {
            this.energy = MAX_ENERGY;
        }
        System.out.println("energy: " + this.energy);

    }

    private void decreaseEnergy(float decrement) {
        this.energy -= decrement;
        if (this.energy < MIN_ENERGY) {
            this.energy = MIN_ENERGY;
        }
        System.out.println("energy: " + this.energy);

    }
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if(other.getTag().equals(Terrain.BLOCK_TAG)){
            this.transform().setVelocityY(0);
        }
//        if(other.getTag().equals(Tree.FRUIT_NAME)){
//            increaseEnergy(ENERGY_INCREMENT_FRUIT);
//        }
    }

}
