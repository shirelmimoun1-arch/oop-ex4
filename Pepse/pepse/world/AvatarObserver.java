package pepse.world;

/**
 * This interface represents an observer for the avatar in the game.
 * It defines a method to be called when the avatar jumps.
 */
public interface AvatarObserver {
    /**
     * This method is called when the avatar jumps.
     */
    void onAvatarJump();
}