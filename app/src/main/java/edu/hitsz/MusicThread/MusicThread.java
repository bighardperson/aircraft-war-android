package edu.hitsz.MusicThread;

public class MusicThread extends Thread {
    public MusicThread(String ignoredPath) {
    }

    public void loopMusic() {
    }

    public void stopMusic() {
        interrupt();
    }

    @Override
    public void run() {
    }
}
