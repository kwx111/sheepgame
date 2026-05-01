package datamoduleTest.util;

import datamoduleTest.module.Brand;

import java.util.Random;

/**
 * 连连看工具类 - 生成连连看所需的牌组
 */
public class LinkMatchUtil {
    public static Random random = new Random();
    public static String[] brandNames ={
            "刷子","剪刀","叉子","手套","奶瓶","小草","日落",
            "木墩","棉花","水盆","火堆","玉米","白菜","稻草",
            "线球","胡萝卜","铃铛","落日"
    };

    public static String getBrandname(){
        int randomindex = random.nextInt(brandNames.length);
        return brandNames[randomindex];
    }

    public static Brand[] buildLinkMatchBrands(Integer capacity){
        if (capacity % 2 != 0) {
            throw new IllegalArgumentException("连连看牌数必须是偶数");
        }

        Brand[] brands = new Brand[capacity];

        for (int i = 0; i < brands.length; i = i + 2){
            String randombrandname = getBrandname();

            Brand brand1 = new Brand(randombrandname);
            Brand brand2 = new Brand(randombrandname);

            brands[i] = brand1;
            brands[i + 1] = brand2;
        }

        for (int i = 0; i < brands.length; i++) {
            Brand brandA = brands[i];
            int randomindex = random.nextInt(brands.length);
            Brand brandB = brands[randomindex];

            Brand temp = brandA;
            brands[i] = brandB;
            brands[randomindex] = temp;
        }
        return brands;
    }

    public static boolean canConnect(Brand[][] board, int x1, int y1, int x2, int y2) {
        if (x1 == x2 && y1 == y2) {
            return false;
        }

        if (board[x1][y1] == null || board[x2][y2] == null) {
            return false;
        }

        if (!board[x1][y1].getName().equals(board[x2][y2].getName())) {
            return false;
        }

        int rows = board.length;
        int cols = board[0].length;

        if (lineConnect(board, x1, y1, x2, y2)) {
            return true;
        }

        if (oneCornerConnect(board, x1, y1, x2, y2)) {
            return true;
        }

        if (twoCornerConnect(board, x1, y1, x2, y2)) {
            return true;
        }

        return false;
    }

    private static boolean lineConnect(Brand[][] board, int x1, int y1, int x2, int y2) {
        if (x1 == x2) {
            int minY = Math.min(y1, y2);
            int maxY = Math.max(y1, y2);
            for (int y = minY + 1; y < maxY; y++) {
                if (board[x1][y] != null) {
                    return false;
                }
            }
            return true;
        }

        if (y1 == y2) {
            int minX = Math.min(x1, x2);
            int maxX = Math.max(x1, x2);
            for (int x = minX + 1; x < maxX; x++) {
                if (board[x][y1] != null) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    private static boolean oneCornerConnect(Brand[][] board, int x1, int y1, int x2, int y2) {
        int rows = board.length;
        int cols = board[0].length;

        if (board[x1][y2] == null) {
            if (lineConnect(board, x1, y1, x1, y2) && 
                lineConnect(board, x1, y2, x2, y2)) {
                return true;
            }
        }

        if (board[x2][y1] == null) {
            if (lineConnect(board, x1, y1, x2, y1) && 
                lineConnect(board, x2, y1, x2, y2)) {
                return true;
            }
        }

        return false;
    }

    private static boolean twoCornerConnect(Brand[][] board, int x1, int y1, int x2, int y2) {
        int rows = board.length;
        int cols = board[0].length;

        for (int y = 0; y < cols; y++) {
            if (y != y1 && y != y2) {
                if (board[x1][y] == null && board[x2][y] == null) {
                    if (lineConnect(board, x1, y1, x1, y) && 
                        oneCornerConnect(board, x1, y, x2, y2)) {
                        return true;
                    }
                }
            }
        }

        for (int x = 0; x < rows; x++) {
            if (x != x1 && x != x2) {
                if (board[x][y1] == null && board[x][y2] == null) {
                    if (lineConnect(board, x1, y1, x, y1) && 
                        oneCornerConnect(board, x, y1, x2, y2)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}