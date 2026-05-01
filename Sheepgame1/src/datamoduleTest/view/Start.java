package datamoduleTest.view;

import javax.swing.*;

/**
 * 游戏入口类 - 直接启动HomePage主页面
 */
public class Start {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new HomePage().setVisible(true);
        });
    }
}
