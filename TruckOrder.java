import java.awt.*;

public class TruckOrder {
    public Image fruitImage;
    public int currentCount;
    public int requiredCount;

    public TruckOrder(Image fruitImage, int requiredCount) {
        this.fruitImage = fruitImage;
        this.requiredCount = requiredCount;
        this.currentCount = 0;
    }

    public boolean isCompleted() {
        return currentCount >= requiredCount;
    }
}