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
import pepse.world.weather.Cloud;
import java.util.List;
import java.util.Random;

/**
 * The PepseGameManager class for the simulation the game.
 */
public class PepseGameManager extends GameManager {
    public static  final int DAY_CYCLE = 30;
    public static final int BUFFER = 500;
    public static final String EMPTY_STRING = "";
    public static final int AVATAR_Y_POSITION_OFFSET = 100;
    public static final int SCENERY_LAYER = -10;
    public static final float FACTOR_OF_HALF = 0.5f;
    public static final float CLOUD_POSITION_FACTOR = 0.25f;
    public static final int ENERGY_RENDERER_SIZE = 100;
    public static final int ZERO_FACTOR = 0;

    private final int globalSeed = new Random().nextInt();
    private Avatar avatar;
    private Terrain terrain;
    private Flora flora;
    private Vector2 windowDimensions;
    private float localWorldMin;
    private float localWorldMax;

    /**
     * This function creates the game's objects.
     * @param imageReader Contains a single method: readImage, which reads an image from disk.
     *                 See its documentation for help.
     * @param soundReader Contains a single method: readSound, which reads a wav file from
     *                    disk. See its documentation for help.
     * @param inputListener Contains a single method: isKeyPressed, which returns whether
     *                      a given key is currently pressed by the user or not. See its
     *                      documentation.
     * @param windowController Contains an array of helpful, self explanatory methods
     *                         concerning the window.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowDimensions = windowController.getWindowDimensions();
        manageLayerCollision();
        GameObject sky = Sky.create(windowDimensions);
        gameObjects().addGameObject(sky, Layer.BACKGROUND);
        GameObject night = Night.create(windowDimensions, DAY_CYCLE);
        gameObjects().addGameObject(night, Layer.FOREGROUND);
        GameObject sun = Sun.create(windowDimensions, DAY_CYCLE);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);
        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);
        this.terrain = new Terrain(windowDimensions, globalSeed);
        createAvatar(inputListener, imageReader);
        createCloud(imageReader);
        createUiText();
        this.flora = new Flora(terrain::groundHeightAt, avatar::increaseEnergy, globalSeed);
        float halfOfWindowWidth = windowDimensions.x() * FACTOR_OF_HALF;
        this.localWorldMin = avatar.getCenter().x() - halfOfWindowWidth - BUFFER;
        this.localWorldMax= avatar.getCenter().x() + halfOfWindowWidth + BUFFER;
        generateObjectsInRange((int) localWorldMin, (int) localWorldMax);
    }

    private void createAvatar(UserInputListener inputListener,ImageReader imageReader){
        float AvatarXPosition = windowDimensions.x() * FACTOR_OF_HALF;
        this.avatar = new Avatar(Vector2.ZERO, inputListener, imageReader);
        Vector2 initialAvatarLocation = new Vector2(AvatarXPosition,
                terrain.groundHeightAt(AvatarXPosition) - AVATAR_Y_POSITION_OFFSET);
        this.avatar.setCenter(initialAvatarLocation);
        gameObjects().addGameObject(avatar, Layer.DEFAULT);

        Vector2 deltaRelativeToObject = new Vector2(windowDimensions.x() *
                FACTOR_OF_HALF - initialAvatarLocation.x(),
                windowDimensions.y() * FACTOR_OF_HALF - initialAvatarLocation.y());
        setCamera(new Camera(avatar, deltaRelativeToObject, windowDimensions, windowDimensions));
    }

    private void createCloud(ImageReader imageReader){
        Vector2 cloudPosition = new Vector2(ZERO_FACTOR,
                windowDimensions.y() * CLOUD_POSITION_FACTOR);
        Cloud cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject,
                cloudPosition);
        gameObjects().addGameObject(cloud, Layer.BACKGROUND);
        cloud.moveCloud(windowDimensions, camera());
        avatar.addObserver(cloud);
    }

    private void createUiText(){
        TextRenderable energyUiText = new TextRenderable(EMPTY_STRING);
        EnergyUi energyUi = new EnergyUi(Vector2.ZERO,
                new Vector2(ENERGY_RENDERER_SIZE, ENERGY_RENDERER_SIZE), energyUiText,
                avatar::getEnergy); // make it at the top left of the camera
        energyUi.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(energyUi, Layer.UI);
    }

    private void manageLayerCollision(){
        gameObjects().layers().shouldLayersCollide(SCENERY_LAYER, Layer.DEFAULT, false);
        gameObjects().layers().shouldLayersCollide(SCENERY_LAYER, Layer.BACKGROUND, false);
        gameObjects().layers().shouldLayersCollide(SCENERY_LAYER, Layer.UI, false);
        gameObjects().layers().shouldLayersCollide(SCENERY_LAYER, Layer.FOREGROUND, false);
        gameObjects().layers().shouldLayersCollide(SCENERY_LAYER, SCENERY_LAYER, false);
        gameObjects().layers().shouldLayersCollide(Layer.STATIC_OBJECTS, Layer.DEFAULT, true);
        gameObjects().layers().shouldLayersCollide(Layer.STATIC_OBJECTS, Layer.STATIC_OBJECTS, false);
    }

    private void generateObjectsInRange(int newMinX, int newMaxX) {
        List<Block> blockList = terrain.createInRange(newMinX, newMaxX);
        for (Block block : blockList) {
            if(block.getTag().equals(Terrain.GROUND_TAG)){
                gameObjects().addGameObject(block, SCENERY_LAYER);
            }
            else {
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
            }
        }
        List<Tree> trees = flora.createInRange(newMinX, newMaxX);
        for (Tree tree : trees) {
            for (Block block : tree.getTrunk()){
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
            }
            for (GameObject leaf: tree.getLeaves()){
                gameObjects().addGameObject(leaf, SCENERY_LAYER);
            }
            for (GameObject fruit : tree.getFruits()){
                gameObjects().addGameObject(fruit, Layer.STATIC_OBJECTS);
            }
        }
    }

    private void removeOutOfRangeObjects() {
        for(GameObject gameObject : gameObjects().objectsInLayer(Layer.STATIC_OBJECTS)) {
            if (gameObject.getTopLeftCorner().x() < localWorldMin ||
                    gameObject.getTopLeftCorner().x() > localWorldMax){
                gameObjects().removeGameObject(gameObject, Layer.STATIC_OBJECTS);
            }
        }
        for(GameObject gameObject : gameObjects().objectsInLayer(SCENERY_LAYER)) {
            if (gameObject.getTopLeftCorner().x() < localWorldMin ||
                    gameObject.getTopLeftCorner().x() > localWorldMax){
                gameObjects().removeGameObject(gameObject, SCENERY_LAYER);
            }
        }
    }

    /**
     * This function is called after every time the game is updated.
     * @param deltaTime The time, in seconds, that passed since the last invocation.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        avatar.update(deltaTime);

        float halfOfWindowWidth = windowDimensions.x() * FACTOR_OF_HALF;

        float frameMinX = avatar.getCenter().x() - halfOfWindowWidth;
        float frameMaxX = avatar.getCenter().x() + halfOfWindowWidth;

        if (localWorldMax < frameMaxX){ // move right
            generateObjectsInRange((int)localWorldMax, (int)localWorldMax + BUFFER);
            localWorldMax += BUFFER;
            localWorldMin += BUFFER;
            removeOutOfRangeObjects();

        }
        if (frameMinX < localWorldMin){ // move left
            generateObjectsInRange((int)localWorldMin - BUFFER, (int)localWorldMin);
            localWorldMin -= BUFFER;
            localWorldMax -= BUFFER;
            removeOutOfRangeObjects();
        }
        if(avatar.getCenter().y() > windowDimensions.y()){
            System.out.println(avatar.getCenter().y());
            avatar.setCenter(new Vector2(avatar.getCenter().x(),
                    terrain.groundHeightAt(avatar.getCenter().x()) + AVATAR_Y_POSITION_OFFSET));
        }

//        int numOfStaticObjects = 0;
//        for(GameObject gameObject : gameObjects().objectsInLayer(Layer.STATIC_OBJECTS)) {
//            numOfStaticObjects++;
//        }
//        System.out.println(numOfStaticObjects + "numOfStaticObjects");
//        int numOfCenery = 0;
//        for (GameObject gameObject : gameObjects().objectsInLayer(SCENERY_LAYER)) {
//            numOfCenery++;
//        }
//        System.out.println(numOfCenery + "numOfCenery");
    }

    /**
     * Main function, runs the entire program.
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}

//TODO:
// 10. check the responsability to add the tree lists - and change the flora and tree constructor accordingly
// 11. הגדרת התנגשות בין שכבות קיימות - אין צורך נכון?
// 12. האם אפשר להגדיר את כל בלוקי האדמה להיות סטטים ופשוט להגדיר שאין התנגשות בין סטטי לסטטי אלה רק בין סטטי לדיפולט? או שחייב להוסיף את האדמה התת קרקעית בשכבה אחרת
// 14. check if its a problem that the leaf isn't removed, but rendered null.
// 15. is the color randomness must be reconstructed?

// 13. manage thee fruit to be on the trunk and to hidden under.
// 1. check if press at the same time on left and right is working V
// 2. sun layer- add new layer? or add new layer to the ground? V
// 3. is it right to add the energy of the fruit in the avatar? or send a callback to the fruit? V
// 4. center cycle of the sun - factor from terrain V
// 5. infinite world - is it a problem that after the fruit is eaten and out of frame - it comes back V
// 8. Is it okay that the fruit renderable is changing to null instead of being removed ? V
// 9. read the forum on the layers and imply. שימוש בתגים באדמה V



