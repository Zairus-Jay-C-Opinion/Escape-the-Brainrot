package exception;

/**
 * Thrown when attempting to use the AI Assistant or consumables while locked
 * (such as after reaching the rebirth limit or during boss 67).
 */
public class ToolLockedException extends Exception {

    public ToolLockedException(String message) {
        super(message);
    }

    public ToolLockedException(String message, Throwable cause) {
        super(message, cause);
    }
}
