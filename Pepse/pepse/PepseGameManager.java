package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import pepse.world.Block;
import pepse.world.Sky;
import pepse.world.Terrain;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;

import java.util.List;
import java.util.Random;

public class PepseGameManager extends GameManager {
    private Random rand;
    private static  final int DAY_CIRCLE = 30; //ask if its here or in night


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader, UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        GameObject sky = Sky.create(windowController.getWindowDimensions());
        gameObjects().addGameObject(sky, Layer.BACKGROUND); //TODO: check if its good
        this.rand = new Random(); // TODO: check is its necessary
        Terrain terrain = new Terrain(windowController.getWindowDimensions(), this.rand.nextInt());
        List<Block> blockList = terrain.createInRange(0, (int) windowController.getWindowDimensions().x());
        for (Block b : blockList) {
            if (b.getTag().equals(Terrain.GROUND_TAG)) {
                gameObjects().addGameObject(b, Layer.BACKGROUND);
            } else {
                gameObjects().addGameObject(b, Layer.STATIC_OBJECTS);
            }
        }
         GameObject night = Night.create(windowController.getWindowDimensions(),DAY_CIRCLE);
         gameObjects().addGameObject(night, Layer.FOREGROUND);

         GameObject sun = Sun.create(windowController.getWindowDimensions(), DAY_CIRCLE);
         gameObjects().addGameObject(sun, Layer.BACKGROUND);

         GameObject sunHalo = SunHalo.create(sun);
         gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
