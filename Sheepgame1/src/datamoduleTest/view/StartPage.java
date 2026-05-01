package datamoduleTest.view;

import datamoduleTest.module.Brand;

import javax.swing.*;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

/**
 * 首页 - 显示"按任意键进入游戏"
 */
public class StartPage extends JFrame {
    private Integer width = 500;
    private Integer height = 900;
    private Brand background;
    private AWTEventListener globalListener;

    public StartPage() {
        initUI();
        initComponents();
        initGlobalListeners();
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

    private void initGlobalListeners() {
        globalListener = event -> {
            if (event instanceof KeyEvent) {
                KeyEvent keyEvent = (KeyEvent) event;
                if (keyEvent.getID() == KeyEvent.KEY_PRESSED) {
                    goToHomePage();
                }
            } else if (event instanceof MouseEvent) {
                MouseEvent mouseEvent = (MouseEvent) event;
                if (mouseEvent.getID() == MouseEvent.MOUSE_CLICKED) {
                    Component source = mouseEvent.getComponent();
                    if (source != null && SwingUtilities.isDescendingFrom(source, this)) {
                        goToHomePage();
                    }
                }
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(globalListener, 
                AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK);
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
    }

    private void goToHomePage() {
        if (globalListener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(globalListener);
        }
        this.dispose();
        new HomePage().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StartPage().setVisible(true);
        });
    }
}
