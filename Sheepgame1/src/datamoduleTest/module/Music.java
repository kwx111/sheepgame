package datamoduleTest.module;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import java.io.*;

/**
 * 音乐播放类 - 支持播放/停止控制和循环播放
 */
public class Music {
    private Player player;
    private FileInputStream fileInputStream;
    private BufferedInputStream bufferedInputStream;
    private Thread playThread;
    private volatile boolean isPlaying = false;
    private volatile boolean shouldLoop = false;
    private String currentPath;

    public synchronized void play(String filePath) {
        stop();
        this.currentPath = filePath;
        this.shouldLoop = false;
        startPlayback();
    }

    public synchronized void playLoop(String filePath) {
        stop();
        this.currentPath = filePath;
        this.shouldLoop = true;
        startPlayback();
    }

    private void startPlayback() {
        playThread = new Thread(() -> {
            while (shouldLoop || !isInterrupted()) {
                try {
                    isPlaying = true;
                    File mp3 = new File(currentPath);
                    fileInputStream = new FileInputStream(mp3);
                    bufferedInputStream = new BufferedInputStream(fileInputStream);
                    player = new Player(bufferedInputStream);
                    player.play();
                    fileInputStream.close();
                    bufferedInputStream.close();
                    
                    if (!shouldLoop) {
                        break;
                    }
                    
                    Thread.sleep(500);
                } catch (FileNotFoundException e) {
                    System.err.println("音乐文件未找到: " + currentPath);
                    isPlaying = false;
                    break;
                } catch (JavaLayerException | IOException | InterruptedException e) {
                    if (isInterrupted()) {
                        break;
                    }
                    isPlaying = false;
                }
            }
            isPlaying = false;
        });
        playThread.start();
    }

    private boolean isInterrupted() {
        return Thread.currentThread().isInterrupted();
    }

    public synchronized void stop() {
        isPlaying = false;
        shouldLoop = false;
        
        if (player != null) {
            player.close();
            player = null;
        }
        
        try {
            if (fileInputStream != null) {
                fileInputStream.close();
                fileInputStream = null;
            }
            if (bufferedInputStream != null) {
                bufferedInputStream.close();
                bufferedInputStream = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        if (playThread != null && playThread.isAlive()) {
            playThread.interrupt();
            try {
                playThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            playThread = null;
        }
    }

    public synchronized boolean isPlaying() {
        return isPlaying;
    }

    public synchronized void toggle(String filePath) {
        if (isPlaying) {
            stop();
        } else {
            playLoop(filePath);
        }
    }

    public void music(String str) {
        play(str);
    }
}
