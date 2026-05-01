package datamoduleTest.view;

import datamoduleTest.module.Brand;
import datamoduleTest.module.Cell;
import datamoduleTest.module.GameSettings;
import datamoduleTest.module.Music;
import datamoduleTest.util.LinkMatchUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 娱乐模式游戏窗口 - 连连看玩法
 */
public class EntertainmentGameWindow extends JFrame {
    private Integer width = 500;
    private Integer height = 900;
    private Brand background;
    private Music bgMusic;
    private JButton musicButton;
    private boolean isMusicPlaying = true;
    private GameSettings settings;
    private Brand[][] board;
    private List<Brand> brandsOnBoard = new ArrayList<>();
    private Brand selectedBrand1 = null;
    private Brand selectedBrand2 = null;
    private int selectedRow1 = -1;
    private int selectedCol1 = -1;
    private int selectedRow2 = -1;
    private int selectedCol2 = -1;
    private int remainingCount;
    private int timeRemaining;
    private Timer timer;
    private JLabel timerLabel;
    private JLabel remainingLabel;
    private int cellSize = 50;

    public EntertainmentGameWindow() {
        settings = GameSettings.getInstance();
        bgMusic = new Music();
        
        initUI();
        initMusic();
        initGame();
        initComponents();
        startTimer();
        this.setVisible(true);
        this.requestFocusInWindow();
    }

    private void initUI() {
        this.setTitle("羊了个羊小游戏 - 娱乐模式 - " + settings.getDifficultyName());
        this.setSize(width, height);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(null);
        this.setLocationRelativeTo(null);
        this.setResizable(false);

        background = new Brand("草地背景2");
        background.setGrey(false);
        background.setBounds(0, 0, width, height);
        this.getContentPane().add(background);
    }

    private void initMusic() {
        String musicPath = "e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\sheep.mp3";
        bgMusic.playLoop(musicPath);
    }

    private void initGame() {
        clearGameBoard();
        
        int rows = settings.getRows();
        int cols = settings.getCols();
        
        board = new Brand[rows][cols];
        
        Brand[] brands = LinkMatchUtil.buildLinkMatchBrands(rows * cols);
        
        int flag = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Brand brand = brands[flag++];
                Cell cell = new Cell();
                cell.setState(1);
                cell.setBrand(brand);
                brand.setCell(cell);
                board[row][col] = brand;
            }
        }
        
        remainingCount = rows * cols;
        timeRemaining = settings.getTimeLimit();
        
        renderBoard();
    }

    private void clearGameBoard() {
        for (Brand brand : brandsOnBoard) {
            if (brand.getParent() != null) {
                brand.getParent().remove(brand);
            }
        }
        brandsOnBoard.clear();
        selectedBrand1 = null;
        selectedBrand2 = null;
        selectedRow1 = -1;
        selectedCol1 = -1;
        selectedRow2 = -1;
        selectedCol2 = -1;
    }

    private void renderBoard() {
        int rows = board.length;
        int cols = board[0].length;
        
        int totalWidth = cols * cellSize;
        int totalHeight = rows * cellSize;
        
        int startX = (width - totalWidth) / 2;
        int startY = 150;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Brand brand = board[row][col];
                if (brand != null) {
                    int x = startX + col * cellSize;
                    int y = startY + row * cellSize;
                    brand.setBounds(x, y, cellSize, cellSize);
                    
                    int finalRow = row;
                    int finalCol = col;
                    brand.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            handleBrandClick(finalRow, finalCol);
                        }
                    });
                    
                    this.getContentPane().add(brand);
                    brandsOnBoard.add(brand);
                }
            }
        }
    }

    private void handleBrandClick(int row, int col) {
        Brand clickedBrand = board[row][col];
        if (clickedBrand == null) {
            return;
        }
        
        if (selectedBrand1 == null) {
            selectedBrand1 = clickedBrand;
            selectedRow1 = row;
            selectedCol1 = col;
            selectedBrand1.setGrey(true);
            this.repaint();
        } else if (selectedBrand2 == null) {
            if (selectedBrand1 == clickedBrand) {
                selectedBrand1.setGrey(false);
                selectedBrand1 = null;
                selectedRow1 = -1;
                selectedCol1 = -1;
                this.repaint();
                return;
            }
            
            selectedBrand2 = clickedBrand;
            selectedRow2 = row;
            selectedCol2 = col;
            selectedBrand2.setGrey(true);
            this.repaint();
            
            if (LinkMatchUtil.canConnect(board, selectedRow1, selectedCol1, selectedRow2, selectedCol2)) {
                eliminateBrands();
            } else {
                Timer delayTimer = new Timer();
                delayTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        SwingUtilities.invokeLater(() -> {
                            if (selectedBrand1 != null) selectedBrand1.setGrey(false);
                            if (selectedBrand2 != null) selectedBrand2.setGrey(false);
                            selectedBrand1 = null;
                            selectedBrand2 = null;
                            selectedRow1 = -1;
                            selectedCol1 = -1;
                            selectedRow2 = -1;
                            selectedCol2 = -1;
                            repaint();
                        });
                    }
                }, 500);
            }
        }
    }

    private void eliminateBrands() {
        if (selectedBrand1 != null && selectedBrand1.getParent() != null) {
            selectedBrand1.getParent().remove(selectedBrand1);
        }
        if (selectedBrand2 != null && selectedBrand2.getParent() != null) {
            selectedBrand2.getParent().remove(selectedBrand2);
        }
        
        board[selectedRow1][selectedCol1] = null;
        board[selectedRow2][selectedCol2] = null;
        
        remainingCount -= 2;
        
        selectedBrand1 = null;
        selectedBrand2 = null;
        selectedRow1 = -1;
        selectedCol1 = -1;
        selectedRow2 = -1;
        selectedCol2 = -1;
        
        updateRemainingLabel();
        this.repaint();
        
        checkVictory();
    }

    private void checkVictory() {
        if (remainingCount <= 0) {
            stopTimer();
            bgMusic.stop();
            new Music().music("e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\v.mp3");
            JOptionPane.showMessageDialog(this, "恭喜你，胜利了！");
            returnToHomePage();
        }
    }

    private void checkGameOver() {
        if (timeRemaining <= 0) {
            stopTimer();
            bgMusic.stop();
            new Music().music("e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\d.mp3");
            JOptionPane.showMessageDialog(this, "时间到！游戏结束。");
            returnToHomePage();
        }
    }

    private void returnToHomePage() {
        this.dispose();
        new HomePage().setVisible(true);
    }

    private void startTimer() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    timeRemaining--;
                    updateTimerLabel();
                    checkGameOver();
                });
            }
        }, 1000, 1000);
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void updateTimerLabel() {
        if (timerLabel != null) {
            int minutes = timeRemaining / 60;
            int seconds = timeRemaining % 60;
            timerLabel.setText(String.format("剩余时间: %02d:%02d", minutes, seconds));
            
            if (timeRemaining <= 10) {
                timerLabel.setForeground(new Color(244, 67, 54));
            } else {
                timerLabel.setForeground(new Color(34, 85, 51));
            }
        }
    }

    private void updateRemainingLabel() {
        if (remainingLabel != null) {
            remainingLabel.setText("剩余牌数: " + remainingCount);
        }
    }

    private void initComponents() {
        initMusicButton();
        initInfoPanel();
        initBackButton();
    }

    private void initMusicButton() {
        musicButton = createGlassButton("♪", 20, 20, 50, 50, new Color(255, 215, 0));
        musicButton.setFont(new Font("SansSerif", Font.BOLD, 28));
        musicButton.setToolTipText("点击切换背景音乐");
        musicButton.addActionListener(e -> toggleMusic());
        this.getContentPane().add(musicButton);
    }

    private void initInfoPanel() {
        JPanel infoPanel = createGlassPanel(90, 20, 380, 80);
        infoPanel.setLayout(null);

        JLabel modeLabel = new JLabel("娱乐模式 - 连连看", JLabel.CENTER);
        modeLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        modeLabel.setForeground(new Color(156, 39, 176));
        modeLabel.setBounds(0, 5, 380, 25);
        infoPanel.add(modeLabel);

        timerLabel = new JLabel("", JLabel.CENTER);
        timerLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        timerLabel.setForeground(new Color(34, 85, 51));
        timerLabel.setBounds(0, 30, 190, 25);
        infoPanel.add(timerLabel);

        remainingLabel = new JLabel("", JLabel.CENTER);
        remainingLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        remainingLabel.setForeground(new Color(34, 85, 51));
        remainingLabel.setBounds(190, 30, 190, 25);
        infoPanel.add(remainingLabel);

        this.getContentPane().add(infoPanel);
        
        updateTimerLabel();
        updateRemainingLabel();
    }

    private void initBackButton() {
        JButton backButton = createStyleButton("返回主页", new Color(158, 158, 158), new Color(97, 97, 97));
        backButton.setBounds(30, 800, 440, 40);
        backButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        backButton.addActionListener(e -> {
            stopTimer();
            bgMusic.stop();
            returnToHomePage();
        });
        this.getContentPane().add(backButton);
    }

    private JButton createGlassButton(String text, int x, int y, int w, int h, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int alpha = 180;
                g2d.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alpha));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);
                
                super.paintComponent(g);
            }
        };
        
        button.setBounds(x, y, w, h);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }

    private JPanel createGlassPanel(int x, int y, int w, int h) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int alpha = 150;
                g2d.setColor(new Color(255, 255, 255, alpha));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);
            }
        };
        panel.setBounds(x, y, w, h);
        panel.setOpaque(false);
        return panel;
    }

    private JButton createStyleButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }

    private void toggleMusic() {
        String musicPath = "e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\sheep.mp3";
        bgMusic.toggle(musicPath);
        isMusicPlaying = bgMusic.isPlaying();
        
        if (isMusicPlaying) {
            musicButton.setText("♪");
            musicButton.setForeground(new Color(255, 215, 0));
        } else {
            musicButton.setText("♪");
            musicButton.setForeground(new Color(150, 150, 150));
        }
    }

    public static void main(String[] args) {
        GameSettings.getInstance().setMode(GameSettings.Mode.ENTERTAINMENT);
        GameSettings.getInstance().setDifficulty(GameSettings.Difficulty.EASY);
        
        SwingUtilities.invokeLater(() -> {
            new EntertainmentGameWindow().setVisible(true);
        });
    }
}