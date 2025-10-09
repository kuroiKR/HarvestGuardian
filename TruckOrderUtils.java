import java.awt.*;
import java.util.List;
import java.util.Collections;

public class TruckOrderUtils {
    // สำหรับเลเวล 1 (3 ผลไม้)
    public static void initOrders(List<TruckOrder> truckOrders, Image watermelon, Image grape, Image strawberries) {
        truckOrders.clear();
        truckOrders.add(new TruckOrder(watermelon, 1));
        truckOrders.add(new TruckOrder(grape, 2));
        truckOrders.add(new TruckOrder(strawberries, 3));
    }
    // สำหรับเลเวล 2 (4 ผลไม้)
    public static void initOrders(List<TruckOrder> truckOrders, Image watermelon, Image grape, Image strawberries, Image orange) {
        truckOrders.clear();
        truckOrders.add(new TruckOrder(watermelon, 1));
        truckOrders.add(new TruckOrder(grape, 2));
        truckOrders.add(new TruckOrder(strawberries, 3));
        truckOrders.add(new TruckOrder(orange, 2)); // เพิ่มออร์เดอร์ส้ม
    }
    public static void randomizeOrders(List<TruckOrder> truckOrders, List<Image> fruitImages, int fruitCount) {
        truckOrders.clear();
        List<Image> pool = new java.util.ArrayList<>(fruitImages.subList(0, fruitCount));
        Collections.shuffle(pool);
        int n = 1 + (int)(Math.random() * pool.size());
        for (int i = 0; i < n; i++) {
            int count = 1 + (int)(Math.random() * 4);
            truckOrders.add(new TruckOrder(pool.get(i), count));
        }
    }
}