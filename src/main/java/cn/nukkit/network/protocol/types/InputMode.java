package cn.nukkit.network.protocol.types;

public enum InputMode {

    UNDEFINED,
    MOUSE,
    TOUCH,
    GAME_PAD,
    MOTION_CONTROLLER,
    /**
     * @since v2259
     */
    GAME_PAD_AND_MOUSE,
    COUNT;

    private static final InputMode[] VALUES = values();

    public static InputMode fromOrdinal(int ordinal) {
        return VALUES[ordinal];
    }
}
