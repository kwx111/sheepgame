package datamoduleTest.view;

import datamoduleTest.module.*;
import datamoduleTest.util.DynamicMapUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏主窗口 - 包含游戏区域、行列数选择、难度限制
 */
public class GameWindow extends JFrame {
    private Integer width = 500;
    private Integer height = 900;
    private Brand background;
    private Music bgMusic;
    private JButton musicButton;
    private boolean isMusicPlaying = true;
    private GameSettings settings;
    private Map map;
    private NameSame nameSame;
    private JPanel pendingBox;
    private JPanel eliminateBox;
    private JComboBox<Integer> rowComboBox;
    private JComboBox<Integer> colComboBox;
    private JButton refreshButton;
    private List<Brand> brandsOnBoard = new ArrayList<>();

    public GameWindow() {
        settings = GameSettings.getInstance();
        bgMusic = new Music();
        
        GameManager manager = GameManager.getInstance();
        manager.setCurrentWindow(this);
        nameSame = manager.getNameSame();
        
        initUI();
        initMusic();
        initGame();
        initComponents();
        this.setVisible(true);
        this.requestFocusInWindow();
    }

    private void initUI() {
        this.setTitle("羊了个羊小游戏 - " + settings.getDifficultyName() + "模式");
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
        map = DynamicMapUtil.buildMap(settings.getRows(), settings.getCols());
        GameManager.getInstance().setCurrentMap(map);
        renderMap();
        autoRefresh();
    }

    private void clearGameBoard() {
        for (Brand brand : brandsOnBoard) {
            if (brand.getParent() != null) {
                brand.getParent().remove(brand);
            }
        }
        brandsOnBoard.clear();
        if (nameSame != null) {
            nameSame.reset();
        }
    }

    private void renderMap() {
        List<Layer> list = map.getList();
        for (int i = 0; i < list.size(); i++) {
            renderLayer(list.get(i));
        }
        map.compareAll();
    }

    private void renderLayer(Layer layer) {
        Cell[][] cells = layer.getCells();
        int cellSize = 50;
        
        int totalWidth = layer.getColnum() * cellSize;
        int totalHeight = layer.getRownum() * cellSize;
        
        int startX = (width - totalWidth) / 2 + layer.getOffsetx();
        int startY = 180 + layer.getOffsety();

        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Brand brand = cells[row][col].getBrand();
                if (brand != null) {
                    int x = startX + col * cellSize;
                    int y = startY + row * cellSize;
                    brand.setBounds(x, y, cellSize, cellSize);
                    
                    Brand finalBrand = brand;
                    brand.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            handleBrandClick(finalBrand);
                        }
                    });
                    
                    this.getContentPane().add(brand);
                    brandsOnBoard.add(brand);
                }
            }
        }
    }

    private void handleBrandClick(Brand brand) {
        if (brand.getGrey()) {
            return;
        }
        
        nameSame.addSlot(brand);
        Cell cell = brand.getCell();
        cell.setState(0);
        cell.setBrand(null);
        map.compareAll();
        refreshEliminateBox();
    }

    private void refreshEliminateBox() {
        this.repaint();
    }

    private void autoRefresh() {
        GameWindow gameWindow = this;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    gameWindow.repaint();
                    try {
                        Thread.sleep(40);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    private void initComponents() {
        initMusicButton();
        initRowColSelector();
        initPendingBox();
        initEliminateBox();
        initDifficultyInfo();
    }

    private void initMusicButton() {
        musicButton = createGlassButton("♪", 20, 20, 50, 50, new Color(255, 215, 0));
        musicButton.setFont(new Font("SansSerif", Font.BOLD, 28));
        musicButton.setToolTipText("点击切换背景音乐");
        musicButton.addActionListener(e -> toggleMusic());
        this.getContentPane().add(musicButton);
    }

    private void initRowColSelector() {
        JPanel selectorPanel = createGlassPanel(90, 20, 380, 80);
        selectorPanel.setLayout(null);

        JLabel rowLabel = new JLabel("行数:");
        rowLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        rowLabel.setForeground(new Color(34, 85, 51));
        rowLabel.setBounds(15, 10, 40, 25);
        selectorPanel.add(rowLabel);

        rowComboBox = createStyledComboBox();
        rowComboBox.setBounds(60, 10, 70, 25);
        selectorPanel.add(rowComboBox);

        JLabel colLabel = new JLabel("列数:");
        colLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        colLabel.setForeground(new Color(34, 85, 51));
        colLabel.setBounds(150, 10, 40, 25);
        selectorPanel.add(colLabel);

        colComboBox = createStyledComboBox();
        colComboBox.setBounds(195, 10, 70, 25);
        selectorPanel.add(colComboBox);

        refreshButton = createStyleButton("刷新", new Color(33, 150, 243), new Color(25, 118, 210));
        refreshButton.setBounds(290, 10, 80, 25);
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        refreshButton.addActionListener(e -> refreshGame());
        selectorPanel.add(refreshButton);

        JLabel limitLabel = new JLabel("行列数必须为3的倍数", JLabel.CENTER);
        limitLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        limitLabel.setForeground(new Color(100, 100, 100));
        limitLabel.setBounds(0, 45, 380, 20);
        selectorPanel.add(limitLabel);

        this.getContentPane().add(selectorPanel);
        updateRowColOptions();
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

    private void refreshGame() {
        int newRows = (Integer) rowComboBox.getSelectedItem();
        int newCols = (Integer) colComboBox.getSelectedItem();

        if (!settings.canSetRows(newRows) || !settings.canSetCols(newCols)) {
            String msg = settings.isEasy() 
                ? "简单模式不允许设置行列数为6以上！" 
                : "困难模式不允许设置行列数为6以下！";
            JOptionPane.showMessageDialog(this, msg, "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            settings.setRows(newRows);
            settings.setCols(newCols);
            initGame();
            this.repaint();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JComboBox<Integer> createStyledComboBox() {
        JComboBox<Integer> comboBox = new JComboBox<>();
        comboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        comboBox.setBackground(new Color(255, 255, 255, 200));
        comboBox.setForeground(new Color(34, 85, 51));
        return comboBox;
    }

    private void initPendingBox() {
        pendingBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int alpha = 120;
                Color glassColor = new Color(200, 230, 200, alpha);
                g2d.setColor(glassColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                
                g2d.setColor(new Color(34, 85, 51, 100));
                g2d.drawRect(5, 5, getWidth() - 10, getHeight() - 10);
            }
        };
        pendingBox.setBounds(30, 120, 440, 550);
        pendingBox.setOpaque(false);
        pendingBox.setLayout(null);
        
        JLabel titleLabel = new JLabel("待消除框", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(new Color(34, 85, 51));
        titleLabel.setBounds(0, 5, 440, 25);
        pendingBox.add(titleLabel);
        
        this.getContentPane().add(pendingBox);
    }

    private void initEliminateBox() {
        eliminateBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int alpha = 120;
                Color glassColor = new Color(230, 200, 200, alpha);
                g2d.setColor(glassColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                
                g2d.setColor(new Color(139, 69, 19, 100));
                g2d.drawRect(5, 5, getWidth() - 10, getHeight() - 10);
                
                for (int i = 0; i < 7; i++) {
                    int x = 20 + i * 60;
                    g2d.setColor(new Color(255, 255, 255, 100));
                    g2d.drawRect(x, 40, 55, 55);
                }
            }
        };
        eliminateBox.setBounds(30, 720, 440, 120);
        eliminateBox.setOpaque(false);
        eliminateBox.setLayout(null);
        
        JLabel titleLabel = new JLabel("消除框（槽位：0/7）", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(new Color(139, 69, 19));
        titleLabel.setBounds(0, 5, 440, 25);
        eliminateBox.add(titleLabel);
        
        this.getContentPane().add(eliminateBox);
        
        if (nameSame != null) {
            nameSame.setSlotYPosition(760);
        }
    }

    private void initDifficultyInfo() {
        JPanel infoPanel = createGlassPanel(30, 680, 440, 30);
        infoPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 3));
        
        JLabel diffLabel = new JLabel("当前难度: " + settings.getDifficultyName());
        diffLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        diffLabel.setForeground(settings.isEasy() ? new Color(76, 175, 80) : new Color(244, 67, 54));
        infoPanel.add(diffLabel);
        
        JLabel limitLabel = new JLabel(settings.isEasy() 
            ? "限制：行列数 ≤ 6" 
            : "限制：行列数 ≥ 6");
        limitLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        limitLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(limitLabel);
        
        this.getContentPane().add(infoPanel);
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
        SwingUtilities.invokeLater(() -> {
            GameSettings.getInstance().setDifficulty(GameSettings.Difficulty.EASY);
            GameSettings.getInstance().setRows(3);
            GameSettings.getInstance().setCols(3);
            new GameWindow().setVisible(true);
        });
    }
}
