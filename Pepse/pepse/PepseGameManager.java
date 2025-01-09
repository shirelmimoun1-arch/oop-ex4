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
    private static final int BUFFER = 1000;
    public static final String AVATAR_NAME = "avatar";
    public static  final int DAY_CIRCLE = 30; //ask if its here or in night
    private static final int AVATAR_Y_POSITION_OFFSET = 200;
    private static final int SCENERY_LAYER = -10;
    private static final float FACTOR_OF_HALF = 0.5f;
    private static final float CLOUD_POSITION_FACTOR = 0.25f;
    private static final int ENERGY_RENDERER_SIZE = 100;
    private static final int ZERO_FACTOR = 0;
    private final int globalSeed = new Random().nextInt();

    private Avatar avatar;
    private Terrain terrain;
    private Flora flora;
    private Vector2 windowDimensions;
    private float localWorldMin;
    private float localWorldMax;


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowDimensions = windowController.getWindowDimensions();

        manageLayerCollision();

        GameObject sky = Sky.create(windowDimensions);
        gameObjects().addGameObject(sky, Layer.BACKGROUND); //TODO: check if its good

        GameObject night = Night.create(windowDimensions,DAY_CIRCLE);
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        GameObject sun = Sun.create(windowDimensions, DAY_CIRCLE);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

        this.terrain = new Terrain(windowDimensions, globalSeed);

        createAvatar(inputListener, imageReader);

//        float AvatarXPosition = windowDimensions.x() * FACTOR_OF_HALF;
//        this.avatar = new Avatar(Vector2.ZERO, inputListener, imageReader);
//        Vector2 initialAvatarLocation = new Vector2(AvatarXPosition,
//                terrain.groundHeightAt(AvatarXPosition) - AVATAR_Y_POSITION_OFFSET);
//        this.avatar.setCenter(initialAvatarLocation);
//        avatar.setTag(AVATAR_NAME);
//        gameObjects().addGameObject(avatar, Layer.DEFAULT);

//        Vector2 deltaRelativeToObject = new Vector2(windowDimensions.x() *
//                FACTOR_OF_HALF - initialAvatarLocation.x(),
//                windowDimensions.y() * FACTOR_OF_HALF - initialAvatarLocation.y());
//        setCamera(new Camera(avatar, deltaRelativeToObject, windowDimensions, windowDimensions));

        createCloud(imageReader,windowController);

        createUiText();

//        Vector2 cloudPosition = new Vector2(ZERO_FACTOR,
//                windowDimensions.y() * CLOUD_POSITION_FACTOR);
//        Cloud cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject,
//                cloudPosition);
//        gameObjects().addGameObject(cloud, Layer.BACKGROUND);
//        cloud.moveCloud(windowController,camera());
//        avatar.addObserver(cloud);

        //cloud from block:
//        this.cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject);
//        Vector2 screenDimensions = windowController.getWindowDimensions();
//        List<Block> cloudBlocks = this.cloud.createCloudOutsideLeft(screenDimensions);
//        for (Block block : cloudBlocks) {
//            gameObjects().addGameObject(block, CLOUD_LAYER);
//        }
//
//        this.cloud.moveCloud(cloudBlocks, windowController);
//        avatar.addObserver(cloud);


//        TextRenderable energyUiText = new TextRenderable("");
//        EnergyUi energyUi = new EnergyUi(Vector2.ZERO,
//                new Vector2(ENERGY_RENDERER_SIZE, ENERGY_RENDERER_SIZE), energyUiText,
//                avatar::getEnergy); // make it at the top left of the camera
//        energyUi.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
//        gameObjects().addGameObject(energyUi, Layer.UI);

        this.flora = new Flora(terrain::groundHeightAt, avatar::increaseEnergy, globalSeed,
                gameObjects()::addGameObject, gameObjects()::removeGameObject);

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
        avatar.setTag(AVATAR_NAME);
        gameObjects().addGameObject(avatar, Layer.DEFAULT);

        Vector2 deltaRelativeToObject = new Vector2(windowDimensions.x() *
                FACTOR_OF_HALF - initialAvatarLocation.x(),
                windowDimensions.y() * FACTOR_OF_HALF - initialAvatarLocation.y());
        setCamera(new Camera(avatar, deltaRelativeToObject, windowDimensions, windowDimensions));


    }
    private void createCloud(ImageReader imageReader,WindowController windowController){
        Vector2 cloudPosition = new Vector2(ZERO_FACTOR,
                windowDimensions.y() * CLOUD_POSITION_FACTOR);
        Cloud cloud = new Cloud(imageReader, gameObjects()::removeGameObject, gameObjects()::addGameObject,
                cloudPosition);
        gameObjects().addGameObject(cloud, Layer.BACKGROUND);
        cloud.moveCloud(windowController,camera());
        avatar.addObserver(cloud);
    }

    private  void createUiText(){
        TextRenderable energyUiText = new TextRenderable("");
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
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }
        List<Tree> trees = flora.createInRange(newMinX, newMaxX);
        for (Tree tree : trees) {
            for (Block block : tree.getTrunk()){
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
            }
            for (Block leaf: tree.getLeaves()){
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

//    @Override
//    public void update(float deltaTime) {
//        super.update(deltaTime);
//        avatar.update(deltaTime);
//
//        int newMinX = (int)(avatar.getCenter().x() - (windowDimensions.x() * FACTOR_OF_HALF));
//        int newMaxX = (int)(avatar.getCenter().x() + (windowDimensions.x() * FACTOR_OF_HALF));
//        if (currMaxX + BUFFER < newMaxX){ // move right
//            generateObjectsInRange(newMaxX, newMaxX + BUFFER);
//            removeOutOfRangeObjects(currMinX - BUFFER, currMinX);
//            currMaxX = newMaxX;
//            currMinX = newMinX;
//        } else if (currMinX - BUFFER > newMinX){ // move left
//            generateObjectsInRange(newMinX - BUFFER, newMinX);
//            removeOutOfRangeObjects(currMaxX, currMaxX + BUFFER);
//            currMinX = newMinX;
//            currMaxX = newMaxX;
//        }
//    }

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
//            System.out.println("halfOfWindowDimensions : " + halfOfWindowWidth);
//            System.out.println("WindowDimensions : " + windowDimensions.x());
//            System.out.println("avatar placement : " + avatar.getCenter().x());
//            System.out.println("frameMinX : "+frameMinX);
//            System.out.println("frameMaxX : "+frameMaxX);
//            System.out.println("localWorldMin : "+ localWorldMin);
//            System.out.println("localWorldMax : "+ localWorldMax);
            generateObjectsInRange((int)localWorldMin - BUFFER, (int)localWorldMin);
            localWorldMin -= BUFFER;
            localWorldMax -= BUFFER;
            removeOutOfRangeObjects();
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
// 9. read the forum on the layers and imply. שימוש בתגים באדמה
// 10. check if the

