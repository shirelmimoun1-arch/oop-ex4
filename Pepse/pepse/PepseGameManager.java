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

import java.util.List;
import java.util.Random;

public class PepseGameManager extends GameManager {
    private Random rand;
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader, UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        GameObject sky = Sky.create(windowController.getWindowDimensions());
        gameObjects().addGameObject(sky, Layer.BACKGROUND); //TODO: check if its good
        this.rand = new Random(); // TODO: check is its necessary
        Terrain terrain = new Terrain(windowController.getWindowDimensions(), this.rand.nextInt());
        List<Block> blockList =  terrain.createInRange(0, (int)windowController.getWindowDimensions().x());
        for(Block b : blockList) {
            gameObjects().addGameObject(b, Layer.BACKGROUND);
        }
        System.out.println("hi");
    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
