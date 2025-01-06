package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import pepse.world.*;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;

import java.util.List;
import java.util.Random;

public class PepseGameManager extends GameManager {
    private Random rand;
    private static  final int DAY_CIRCLE = 30; //ask if its here or in night
    private static final int AVATAR_Y_POSITION_OFFSET = 80;
    private Avatar avatar;
    private EnergyUi energyUi;


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader, UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        windowController.setTargetFramerate(100);  // שינוי קצב הפריימים ל־60 פריימים לשנייה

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

         float AvatarXPosition = windowController.getWindowDimensions().x()*0.5f;
         this.avatar = new Avatar(new Vector2(AvatarXPosition,
                 terrain.groundHeightAt(AvatarXPosition)-AVATAR_Y_POSITION_OFFSET),
                 inputListener, imageReader);
         gameObjects().addGameObject(avatar, Layer.DEFAULT);

        TextRenderable energyUiText = new TextRenderable("");
        this.energyUi = new EnergyUi(Vector2.ZERO, new Vector2(100, 100), energyUiText,
                avatar::getEnergy);
        gameObjects().addGameObject(energyUi, Layer.UI);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        avatar.update(deltaTime);
        energyUi.renderEnergyUi();
    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}

//TODO:
// 1. check if press at the same time on left and right is working
// 2. sun layer- add new layer? or add new layer to the ground?
