package datamoduleTest.util;

import datamoduleTest.module.Brand;
import datamoduleTest.module.Cell;
import datamoduleTest.module.Layer;
import datamoduleTest.module.Map;

/**
 * 动态地图工具类 - 支持自定义行列数
 */
public class DynamicMapUtil {
    
    public static Map buildMap(int rows, int cols) {
        if (rows % 3 != 0 || cols % 3 != 0) {
            throw new IllegalArgumentException("行列数必须是3的倍数");
        }
        
        Map map = new Map();
        map.setFloorHeight(1);
        
        int totalCells = rows * cols;
        if (totalCells % 3 != 0) {
            throw new IllegalArgumentException("总牌数必须是3的倍数");
        }
        
        Layer layer = buildLayer(rows, cols, 0, 0);
        map.getList().add(layer);
        
        return map;
    }
    
    public static Layer buildLayer(int rows, int cols, int offsetX, int offsetY) {
        Layer layer = new Layer(rows, cols);
        layer.setOffsetx(offsetX);
        layer.setOffsety(offsetY);
        
        Cell[][] cells = layer.getCells();
        Brand[] brands = BrandUtil.buildBrands(layer.getCapacity());
        
        int flag = 0;
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Brand brand = brands[flag++];
                Cell cell = new Cell();
                cell.setState(1);
                cell.setBrand(brand);
                brand.setCell(cell);
                cells[row][col] = cell;
            }
        }
        
        return layer;
    }
    
    public static Map buildMapWithMultipleLayers(int rows, int cols, int layers) {
        if (rows % 3 != 0 || cols % 3 != 0) {
            throw new IllegalArgumentException("行列数必须是3的倍数");
        }
        
        Map map = new Map();
        map.setFloorHeight(layers);
        
        Layer prevLayer = null;
        
        for (int i = layers - 1; i >= 0; i--) {
            int offsetX = i * 20;
            int offsetY = i * 20;
            
            Layer layer = buildLayer(rows, cols, offsetX, offsetY);
            
            if (prevLayer != null) {
                layer.setLastLayer(prevLayer);
            }
            
            map.getList().add(layer);
            prevLayer = layer;
        }
        
        return map;
    }
}
