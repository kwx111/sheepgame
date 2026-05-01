package datamoduleTest.module;

import javax.swing.*;
import java.util.*;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消除3张相同牌
 */
public class NameSame {
    private static int count = 0;
    private static List<Brand> slot = new ArrayList<>();
    private int slotYPosition = 758;

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<Brand> getSlot() {
        return slot;
    }

    public int getSlotSize() {
        return slot.size();
    }

    public int getSlotYPosition() {
        return slotYPosition;
    }

    public void setSlotYPosition(int slotYPosition) {
        this.slotYPosition = slotYPosition;
    }

    public void reset() {
        for (Brand brand : slot) {
            if (brand.getParent() != null) {
                brand.getParent().remove(brand);
            }
        }
        slot.clear();
        count = 0;
    }

    public void addSlot(Brand brand){
        slot.add(brand);
        slot.sort(Comparator.comparing(Brand::getName));
        
        Map<String, List<Brand>> collect = slot.stream().collect(Collectors.groupingBy(Brand::getName));
        Set<String> key = collect.keySet();
        for (String s : key){
            List<Brand> brands = collect.get(s);
            if (brands.size() == 3){
                deleteBrand(s);
                count += 3;
                break;
            }
        }
        Brandpaint();
        victory(brand);
        gameover(brand);
    }

    void Brandpaint(){
        for (int i = 0; i < slot.size(); i++) {
            Brand brand = slot.get(i);
            int x = i * brand.getImage_w() + 45;
            brand.setBounds(x, slotYPosition, 50, 50);
        }
    }

    void deleteBrand(String name){
        Iterator<Brand> iterator = slot.iterator();
        while (iterator.hasNext()){
            Brand next = iterator.next();
            if (next.getName().equals(name)){
                next.getParent().remove(next);
                iterator.remove();
            }
        }

    }

    public void victory(Brand brand){
        if(count == 27){
            new Music().music("e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\v.mp3");
            JOptionPane.showMessageDialog(brand,"恭喜你，胜利了！");
            System.out.println("胜利!");
        }
    }
    
    void gameover(Brand brand){
        if (slot.size() >= 7){
            new Music().music("e:\\Astudysystem\\SH1T\\sheepgame\\Sheepgame1\\music\\d.mp3");
            JOptionPane.showMessageDialog(brand,"游戏结束! 槽位已满。");
            System.exit(0);
        }
    }

}
