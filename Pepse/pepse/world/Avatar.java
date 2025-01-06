package pepse.world;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.ImageRenderable;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Avatar extends GameObject {
    private static final float VELOCITY_X = 400;
    private static final float VELOCITY_Y = -650;
    private static final float GRAVITY = 600;
    private UserInputListener inputListener;
    private float energy;
    public static final float MAX_ENERGY = 100;
    private static final float MIN_ENERGY = 0;
    private static final float ENERGY_INCREMENT = 1;
    private static final float ENERGY_DECREMENT_LEFT_RIGHT = 0.5f;
    private static final float ENERGY_DECREMENT_JUMP = 10;

    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader) {
        super(topLeftCorner, Vector2.ONES.mult(50),
                imageReader.readImage("assets/idle_0.png", true));
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.energy = MAX_ENERGY;
    }

    public float getEnergy() {
        return this.energy;
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        float xVel = 0;

        if ((getVelocity().y() == 0 && getVelocity().x() ==0)||(inputListener.isKeyPressed(KeyEvent.VK_SPACE)&&inputListener.isKeyPressed(KeyEvent.VK_RIGHT))) {
            increaseEnergy();
            System.out.println("energy: " + this.energy);
        }

        if (this.energy > MIN_ENERGY) {
            if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) && this.energy >= MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel = -VELOCITY_X;
                decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);

            }
            if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT) && this.energy >= MIN_ENERGY + ENERGY_DECREMENT_LEFT_RIGHT) {
                xVel += VELOCITY_X;
                decreaseEnergy(ENERGY_DECREMENT_LEFT_RIGHT);


            }
            transform().setVelocityX(xVel);
            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                    && getVelocity().y() == 0
                    && this.energy >= MIN_ENERGY + ENERGY_DECREMENT_JUMP) {
                transform().setVelocityY(VELOCITY_Y);
                decreaseEnergy(ENERGY_DECREMENT_JUMP);
            }
        }
    }

    public void increaseEnergy() {
        this.energy += ENERGY_INCREMENT;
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
        if(other.getTag().equals("surface ground")){
            this.transform().setVelocityY(0);
        }
    }

}
