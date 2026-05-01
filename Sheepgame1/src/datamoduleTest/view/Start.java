package datamoduleTest.view;

import javax.swing.*;

/**
 * 游戏入口类 - 启动StartPage首页
 */
public class Start {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StartPage().setVisible(true);
        });
    }
}
