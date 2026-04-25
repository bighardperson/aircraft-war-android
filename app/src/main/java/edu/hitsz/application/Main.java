package edu.hitsz.application;

public final class Main {
    public static final int BASE_WINDOW_WIDTH = 512;
    public static final int BASE_WINDOW_HEIGHT = 768;

    public static int WINDOW_WIDTH = BASE_WINDOW_WIDTH;
    public static int WINDOW_HEIGHT = BASE_WINDOW_HEIGHT;

    private Main() {
    }

    public static void updateWindowSize(int width, int height) {
        WINDOW_WIDTH = Math.max(width, BASE_WINDOW_WIDTH);
        WINDOW_HEIGHT = Math.max(height, BASE_WINDOW_HEIGHT);
    }
}
