package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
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
    private static final int BUFFER = 500;
    public static final String AVATAR_NAME = "avatar";
    public static  final int DAY_CIRCLE = 30; //ask if its here or in night
    private static final int AVATAR_Y_POSITION_OFFSET = 120;
    private static final int LEAF_LAYER = 10;
    private static final int CLOUD_LAYER = 5;
    private final int globalSeed = new Random().nextInt();

    private Avatar avatar;
    private Terrain terrain;
    private Flora flora;
    private Vector2 windowDimensions;
    private int currMinX;
    private int currMaxX;
    private Cloud cloud;
    private EnergyUi energyUi;
    private ImageReader imageReader;


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowDimensions = windowController.getWindowDimensions();
        windowController.setTargetFramerate(60);  // שינוי קצב הפריימים ל־60 פריימים לשנייה
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, Layer.DEFAULT, false);
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, Layer.BACKGROUND, false);
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, Layer.UI, false);
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, Layer.FOREGROUND, false);
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, LEAF_LAYER, false);
        this.imageReader = imageReader;  // Assign imageReader to the field

        //windowController.setTargetFramerate(120);

        GameObject sky = Sky.create(windowController.getWindowDimensions());
        gameObjects().addGameObject(sky, Layer.BACKGROUND); //TODO: check if its good

        GameObject night = Night.create(windowController.getWindowDimensions(),DAY_CIRCLE);
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        GameObject sun = Sun.create(windowController.getWindowDimensions(), DAY_CIRCLE);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

        this.terrain = new Terrain(windowController.getWindowDimensions(), globalSeed);

        float AvatarXPosition = windowController.getWindowDimensions().x()*0.5f;
        Vector2 initialAvatarLocation = new Vector2(AvatarXPosition,
                 terrain.groundHeightAt(AvatarXPosition)-AVATAR_Y_POSITION_OFFSET);
        this.avatar = new Avatar(initialAvatarLocation, inputListener, imageReader);
        avatar.setTag(AVATAR_NAME);
        gameObjects().addGameObject(avatar, Layer.DEFAULT);

        Vector2 deltaRelativeToObject = new Vector2(windowController.getWindowDimensions().x() * 0.5f -
                 initialAvatarLocation.x(),
                 windowController.getWindowDimensions().y() * 0.5f - initialAvatarLocation.y());
        setCamera(new Camera(avatar, deltaRelativeToObject,
                windowController.getWindowDimensions(),
                windowController.getWindowDimensions()));

        Vector2 cloudPosition = new Vector2(0, windowController.getWindowDimensions().y() / 4);
        this.cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject,
                cloudPosition);
        gameObjects().addGameObject(this.cloud, CLOUD_LAYER);
        this.cloud.moveCloud(this.cloud,windowController);
        avatar.addObserver(this.cloud);

        TextRenderable energyUiText = new TextRenderable("");
        EnergyUi energyUi = new EnergyUi(Vector2.ZERO, new Vector2(100, 100), energyUiText,
                avatar::getEnergy); // make it at the top left of the camera
        energyUi.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(energyUi, Layer.UI);

        this.flora = new Flora(terrain::groundHeightAt, avatar::increaseEnergy, globalSeed,
                gameObjects()::addGameObject, gameObjects()::removeGameObject);

        this.currMinX = (int)(avatar.getTopLeftCorner().x() - windowDimensions.x()/2);
        this.currMaxX = (int)(avatar.getTopLeftCorner().x() + windowDimensions.x()/2);
        generateObjectsInRange(currMinX  - BUFFER, currMaxX + BUFFER);
    }

    private void generateObjectsInRange(int newMinX, int newMaxX) {
        List<Block> blockList = terrain.createInRange(newMinX, newMaxX);
        for (Block block : blockList) {
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }
        List<Tree> trees = flora.createInRange(newMinX, newMaxX);
//        for (Tree tree : trees) {
//
//            for (Block block : tree.getTrunk()){
//                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
//            }
//            for (Block leaf: tree.getLeaves()){
//                gameObjects().addGameObject(leaf, LEAF_LAYER);
//
//            }
//            for (GameObject fruit : tree.getFruits()){
//                gameObjects().addGameObject(fruit, Layer.STATIC_OBJECTS);
//            }
//        }
    }

    private void removeOutOfRangeObjects(int newMinX, int newMaxX) {
        for(GameObject gameObject : gameObjects().objectsInLayer(Layer.STATIC_OBJECTS)) {
            if (gameObject.getTopLeftCorner().x() < newMinX ||
                    gameObject.getTopLeftCorner().x() > newMaxX){
                gameObjects().removeGameObject(gameObject, Layer.STATIC_OBJECTS);
            }
        }
        for(GameObject gameObject : gameObjects().objectsInLayer(LEAF_LAYER)) {
            if (gameObject.getTopLeftCorner().x() < newMinX ||
                    gameObject.getTopLeftCorner().x() > newMaxX){
                gameObjects().removeGameObject(gameObject, LEAF_LAYER);
            }
        }
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        avatar.update(deltaTime);

        int newMinX = (int)(avatar.getTopLeftCorner().x() - (windowDimensions.x()*0.5));
        int newMaxX = (int)(avatar.getTopLeftCorner().x() + (windowDimensions.x()*0.5));
        if (currMaxX + BUFFER < newMaxX){ // move right
            generateObjectsInRange(newMinX, newMaxX + BUFFER);
            removeOutOfRangeObjects(newMinX - BUFFER, newMinX);
            currMaxX = newMaxX;
            currMinX = newMinX;
        }
        if (currMinX - BUFFER > newMinX){ // move left
            generateObjectsInRange(newMinX - BUFFER, newMinX);
            removeOutOfRangeObjects(newMinX, newMaxX + BUFFER);
            currMinX = newMinX;
            currMaxX = newMaxX;
        }
    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}

//TODO:
// 1. check if press at the same time on left and right is working V
// 2. sun layer- add new layer? or add new layer to the ground? V
// 3. is it right to add the energy of the fruit in the avatar? or send a callback to the fruit? V
// 4. center cycle of the sun - factor from terrain
// 5. infinite world - is it a problem that after the fruit is eaten and out of frame - it comes back
// 6. static classes when needed
// 7. the responsability of the game manager to add the trees fruits leaves and trunk?
// 8. Is it okay that the fruit renderable is changing to null instead of being removed ?

