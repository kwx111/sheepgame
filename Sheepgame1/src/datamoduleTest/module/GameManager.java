package datamoduleTest.module;

import datamoduleTest.view.GameWindow;

/**
 * 游戏管理器 - 单例模式，管理游戏状态
 */
public class GameManager {
    private static GameManager instance;
    private Map currentMap;
    private GameWindow currentWindow;
    private NameSame nameSame;

    private GameManager() {
        nameSame = new NameSame();
    }

    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    public Map getCurrentMap() {
        return currentMap;
    }

    public void setCurrentMap(Map currentMap) {
        this.currentMap = currentMap;
    }

    public GameWindow getCurrentWindow() {
        return currentWindow;
    }

    public void setCurrentWindow(GameWindow currentWindow) {
        this.currentWindow = currentWindow;
    }

    public NameSame getNameSame() {
        return nameSame;
    }

    public void setNameSame(NameSame nameSame) {
        this.nameSame = nameSame;
    }

    public void compareAll() {
        if (currentMap != null) {
            currentMap.compareAll();
        }
    }
}
