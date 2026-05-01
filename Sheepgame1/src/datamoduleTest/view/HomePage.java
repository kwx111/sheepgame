package datamoduleTest.view;

import datamoduleTest.module.Brand;
import datamoduleTest.module.GameSettings;
import datamoduleTest.module.Music;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 主页 - 包含音乐控制、开始游戏、行列数选择、难度选择
 */
public class HomePage extends JFrame {
    private Integer width = 500;
    private Integer height = 900;
    private Brand background;
    private Music bgMusic;
    private JButton musicButton;
    private boolean isMusicPlaying = true;
    private GameSettings settings;
    private JComboBox<Integer> rowComboBox;
    private JComboBox<Integer> colComboBox;
    private JButton easyButton;
    private JButton hardButton;

    public HomePage() {
        settings = GameSettings.getInstance();
        bgMusic = new Music();
        initUI();
        initMusic();
        initComponents();
        this.setVisible(true);
        this.requestFocusInWindow();
    }

    private void initUI() {
        this.setTitle("羊了个羊小游戏");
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

    private void initComponents() {
        initMusicButton();
        initRowColSelectors();
        initDifficultyButtons();
        initStartButton();
    }

    private void initMusicButton() {
        musicButton = createGlassButton("♪", 20, 20, 50, 50, new Color(255, 215, 0));
        musicButton.setFont(new Font("SansSerif", Font.BOLD, 28));
        musicButton.setToolTipText("点击切换背景音乐");
        musicButton.addActionListener(e -> toggleMusic());
        this.getContentPane().add(musicButton);
    }

    private void initDifficultyButtons() {
        JLabel difficultyLabel = new JLabel("难度选择", JLabel.CENTER);
        difficultyLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        difficultyLabel.setForeground(new Color(34, 85, 51));
        difficultyLabel.setBounds(50, 300, 400, 30);
        this.getContentPane().add(difficultyLabel);

        JPanel difficultyPanel = createGlassPanel(50, 340, 400, 60);
        difficultyPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 40, 10));

        easyButton = createStyleButton("简单模式", new Color(76, 175, 80), new Color(56, 142, 60));
        hardButton = createStyleButton("困难模式", new Color(244, 67, 54), new Color(211, 47, 47));

        easyButton.addActionListener(e -> selectDifficulty(GameSettings.Difficulty.EASY));
        hardButton.addActionListener(e -> selectDifficulty(GameSettings.Difficulty.HARD));

        difficultyPanel.add(easyButton);
        difficultyPanel.add(hardButton);
        this.getContentPane().add(difficultyPanel);

        selectDifficulty(GameSettings.Difficulty.EASY);
    }

    private void initRowColSelectors() {
        JLabel sizeLabel = new JLabel("行列选择", JLabel.CENTER);
        sizeLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        sizeLabel.setForeground(new Color(34, 85, 51));
        sizeLabel.setBounds(50, 430, 400, 30);
        this.getContentPane().add(sizeLabel);

        JPanel sizePanel = createGlassPanel(50, 470, 400, 100);
        sizePanel.setLayout(null);

        JLabel rowLabel = new JLabel("行数:");
        rowLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        rowLabel.setForeground(new Color(34, 85, 51));
        rowLabel.setBounds(30, 20, 50, 25);
        sizePanel.add(rowLabel);

        rowComboBox = createStyledComboBox();
        rowComboBox.setBounds(90, 20, 80, 25);
        rowComboBox.addActionListener(e -> {
            if (rowComboBox.getSelectedItem() != null) {
                settings.setRows((Integer) rowComboBox.getSelectedItem());
            }
        });
        sizePanel.add(rowComboBox);

        JLabel colLabel = new JLabel("列数:");
        colLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        colLabel.setForeground(new Color(34, 85, 51));
        colLabel.setBounds(220, 20, 50, 25);
        sizePanel.add(colLabel);

        colComboBox = createStyledComboBox();
        colComboBox.setBounds(280, 20, 80, 25);
        colComboBox.addActionListener(e -> {
            if (colComboBox.getSelectedItem() != null) {
                settings.setCols((Integer) colComboBox.getSelectedItem());
            }
        });
        sizePanel.add(colComboBox);

        JLabel hintLabel = new JLabel("行列数必须为3的倍数", JLabel.CENTER);
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(100, 100, 100));
        hintLabel.setBounds(0, 65, 400, 25);
        sizePanel.add(hintLabel);

        this.getContentPane().add(sizePanel);
        updateRowColOptions();
    }

    private JComboBox<Integer> createStyledComboBox() {
        JComboBox<Integer> comboBox = new JComboBox<>();
        comboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        comboBox.setBackground(new Color(255, 255, 255, 200));
        comboBox.setForeground(new Color(34, 85, 51));
        return comboBox;
    }

    private void updateRowColOptions() {
        int[] availableRows = settings.getAvailableRows();
        int[] availableCols = settings.getAvailableCols();

        rowComboBox.removeAllItems();
        colComboBox.removeAllItems();

        for (int row : availableRows) {
            rowComboBox.addItem(row);
        }
        for (int col : availableCols) {
            colComboBox.addItem(col);
        }

        rowComboBox.setSelectedItem(settings.getRows());
        colComboBox.setSelectedItem(settings.getCols());
    }

    private void selectDifficulty(GameSettings.Difficulty difficulty) {
        settings.setDifficulty(difficulty);
        
        if (difficulty == GameSettings.Difficulty.EASY) {
            easyButton.setBackground(new Color(56, 142, 60));
            hardButton.setBackground(new Color(244, 67, 54));
        } else {
            easyButton.setBackground(new Color(76, 175, 80));
            hardButton.setBackground(new Color(211, 47, 47));
        }
        
        updateRowColOptions();
    }

    private void initStartButton() {
        JButton startButton = createGlassButton("开始游戏", 125, 650, 250, 70, new Color(76, 175, 80));
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 28));
        startButton.setForeground(Color.WHITE);
        startButton.addActionListener(e -> startGame());
        
        startButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                startButton.setBackground(new Color(56, 142, 60, 230));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                startButton.setBackground(new Color(76, 175, 80, 180));
            }
        });
        
        this.getContentPane().add(startButton);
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
                if (settings.isEasy() && text.equals("简单模式")) {
                    button.setBackground(new Color(56, 142, 60));
                } else if (settings.isHard() && text.equals("困难模式")) {
                    button.setBackground(new Color(211, 47, 47));
                } else {
                    button.setBackground(bgColor);
                }
            }
        });
        
        return button;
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
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
            }
        };
        panel.setBounds(x, y, w, h);
        panel.setOpaque(false);
        return panel;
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

    private void startGame() {
        bgMusic.stop();
        this.dispose();
        new GameWindow().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HomePage().setVisible(true);
        });
    }
}
