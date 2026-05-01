package datamoduleTest.view;

import datamoduleTest.module.Brand;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * 首页 - 显示"按任意键进入游戏"
 */
public class StartPage extends JFrame {
    private Integer width = 500;
    private Integer height = 900;
    private Brand background;

    public StartPage() {
        initUI();
        initComponents();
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

        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    private void initComponents() {
        JPanel glassPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int alpha = 120;
                Color glassColor = new Color(255, 255, 255, alpha);
                g2d.setColor(glassColor);
                
                int x = 50;
                int y = 350;
                int w = 400;
                int h = 200;
                
                g2d.fillRoundRect(x, y, w, h, 20, 20);
                
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(x, y, w, h, 20, 20);
            }
        };
        glassPanel.setOpaque(false);
        glassPanel.setBounds(0, 0, width, height);
        this.getContentPane().add(glassPanel);

        JLabel titleLabel = new JLabel("羊了个羊", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        titleLabel.setForeground(new Color(34, 85, 51));
        titleLabel.setBounds(0, 320, width, 80);
        this.getContentPane().add(titleLabel);

        JLabel hintLabel = new JLabel("按任意键进入游戏", JLabel.CENTER);
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        hintLabel.setForeground(new Color(68, 136, 85));
        hintLabel.setBounds(0, 450, width, 50);
        this.getContentPane().add(hintLabel);

        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                goToHomePage();
            }
        });

        this.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                goToHomePage();
            }
        });
    }

    private void goToHomePage() {
        this.dispose();
        new HomePage().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StartPage().setVisible(true);
        });
    }
}
