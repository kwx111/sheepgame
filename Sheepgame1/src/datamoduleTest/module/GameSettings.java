package datamoduleTest.module;

/**
 * 游戏设置类 - 管理行列数、难度、模式等配置
 */
public class GameSettings {
    public enum Difficulty {
        EASY, HARD
    }

    public enum Mode {
        CLASSIC, ENTERTAINMENT
    }

    private int rows;
    private int cols;
    private Difficulty difficulty;
    private Mode mode;
    private int timeLimit;
    private static GameSettings instance;

    private GameSettings() {
        this.rows = 3;
        this.cols = 3;
        this.difficulty = Difficulty.EASY;
        this.mode = Mode.CLASSIC;
        this.timeLimit = 0;
    }

    public static GameSettings getInstance() {
        if (instance == null) {
            instance = new GameSettings();
        }
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        if (rows % 3 != 0) {
            throw new IllegalArgumentException("行数必须是3的倍数");
        }
        if (!canSetRows(rows)) {
            throw new IllegalArgumentException("当前难度不允许设置此行数");
        }
        this.rows = rows;
    }

    public int getCols() {
        return cols;
    }

    public void setCols(int cols) {
        if (cols % 3 != 0) {
            throw new IllegalArgumentException("列数必须是3的倍数");
        }
        if (!canSetCols(cols)) {
            throw new IllegalArgumentException("当前难度不允许设置此列数");
        }
        this.cols = cols;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        adjustSettingsForDifficulty();
    }

    private void adjustSettingsForDifficulty() {
        if (mode == Mode.ENTERTAINMENT) {
            if (difficulty == Difficulty.EASY) {
                rows = 6;
                cols = 6;
                timeLimit = 90;
            } else {
                rows = 8;
                cols = 8;
                timeLimit = 60;
            }
        } else {
            if (difficulty == Difficulty.EASY) {
                if (rows > 6) rows = 6;
                if (cols > 6) cols = 6;
            } else {
                if (rows < 6) rows = 6;
                if (cols < 6) cols = 6;
            }
            timeLimit = 0;
        }
    }

    public boolean canSetRows(int rows) {
        if (mode == Mode.ENTERTAINMENT) {
            return false;
        }
        if (difficulty == Difficulty.EASY) {
            return rows <= 6;
        } else {
            return rows >= 6;
        }
    }

    public boolean canSetCols(int cols) {
        if (mode == Mode.ENTERTAINMENT) {
            return false;
        }
        if (difficulty == Difficulty.EASY) {
            return cols <= 6;
        } else {
            return cols >= 6;
        }
    }

    public boolean isEasy() {
        return difficulty == Difficulty.EASY;
    }

    public boolean isHard() {
        return difficulty == Difficulty.HARD;
    }

    public int[] getAvailableRows() {
        if (mode == Mode.ENTERTAINMENT) {
            if (difficulty == Difficulty.EASY) {
                return new int[]{6};
            } else {
                return new int[]{8};
            }
        }
        if (difficulty == Difficulty.EASY) {
            return new int[]{3, 6};
        } else {
            return new int[]{6, 9, 12};
        }
    }

    public int[] getAvailableCols() {
        if (mode == Mode.ENTERTAINMENT) {
            if (difficulty == Difficulty.EASY) {
                return new int[]{6};
            } else {
                return new int[]{8};
            }
        }
        if (difficulty == Difficulty.EASY) {
            return new int[]{3, 6};
        } else {
            return new int[]{6, 9, 12};
        }
    }

    public String getDifficultyName() {
        return difficulty == Difficulty.EASY ? "简单" : "困难";
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        adjustSettingsForDifficulty();
    }

    public boolean isClassicMode() {
        return mode == Mode.CLASSIC;
    }

    public boolean isEntertainmentMode() {
        return mode == Mode.ENTERTAINMENT;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public String getModeName() {
        return mode == Mode.CLASSIC ? "经典模式" : "娱乐模式";
    }
}
