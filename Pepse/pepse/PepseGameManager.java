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
import pepse.world.trees.Flora;
import pepse.world.trees.Tree;

import java.util.List;
import java.util.Random;

public class PepseGameManager extends GameManager {
    public static final String AVATAR_NAME = "avatar";
    public static final int DAY_CIRCLE = 30; //ask if its here or in night
    private static final int AVATAR_Y_POSITION_OFFSET = 120;
    private static final int LEAF_LAYER = 10;
    private static final int CLOUD_LAYER = 5;

    private Avatar avatar;
    private Cloud cloud;
    private EnergyUi energyUi;
    private ImageReader imageReader;


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader, UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.imageReader = imageReader;  // Assign imageReader to the field

        //windowController.setTargetFramerate(120);

        GameObject sky = Sky.create(windowController.getWindowDimensions());
        gameObjects().addGameObject(sky, Layer.BACKGROUND); //TODO: check if its good
        Random rand = new Random(); // TODO: check is its necessary
        Terrain terrain = new Terrain(windowController.getWindowDimensions(), rand.nextInt());
        List<Block> blockList = terrain.createInRange(0, (int) windowController.getWindowDimensions().x());
        for (Block b : blockList) {
            gameObjects().addGameObject(b, Layer.STATIC_OBJECTS);
//            if (b.getTag().equals(Terrain.SURFACE_BLOCK_TAG)) {
//                gameObjects().addGameObject(b, Layer.STATIC_OBJECTS);
//            } else {
//                gameObjects().addGameObject(b, Layer.BACKGROUND);
//            }
        }
        GameObject night = Night.create(windowController.getWindowDimensions(), DAY_CIRCLE);
        gameObjects().addGameObject(night, Layer.FOREGROUND);


        float AvatarXPosition = windowController.getWindowDimensions().x() * 0.5f;
        Vector2 initialAvatarLocation = new Vector2(AvatarXPosition,
                terrain.groundHeightAt(AvatarXPosition) - AVATAR_Y_POSITION_OFFSET);
        this.avatar = new Avatar(initialAvatarLocation, inputListener, imageReader);
        avatar.setTag(AVATAR_NAME);
        gameObjects().addGameObject(avatar, Layer.DEFAULT);


        Vector2 cloudPosition = new Vector2(0, windowController.getWindowDimensions().y() / 4);
        this.cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject, cloudPosition);
        gameObjects().addGameObject(this.cloud, CLOUD_LAYER);
        this.cloud.moveCloud(this.cloud,windowController);
        avatar.addObserver(this.cloud);


        GameObject sun = Sun.create(windowController.getWindowDimensions(), DAY_CIRCLE);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

        TextRenderable energyUiText = new TextRenderable("");
        this.energyUi = new EnergyUi(Vector2.ZERO, new Vector2(100, 100), energyUiText,
                avatar::getEnergy);
        gameObjects().addGameObject(energyUi, Layer.UI);

        Flora flora = new Flora(terrain::groundHeightAt, avatar::increaseEnergy);
        List<Tree> trees = flora.createInRange(0, (int) windowController.getWindowDimensions().x());
        for (Tree tree : trees) {
            for (Block block : tree.getTrunk()) {
                gameObjects().addGameObject(block, Layer.DEFAULT);
            }
            for (Block leaf : tree.getLeaves()) {
                gameObjects().addGameObject(leaf, LEAF_LAYER);
            }
            for (GameObject fruit : tree.getFruits()) {
                gameObjects().addGameObject(fruit, Layer.DEFAULT);
            }
        }

    }


    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        avatar.update(deltaTime);
    }
    //energyUi.renderEnergyUi();

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}


//TODO:
// 1. check if press at the same time on left and right is working
// 2. sun layer- add new layer? or add new layer to the ground?
// 3. is it right to add the energy of the fruit in the avatar? or send a callback to the fruit?
