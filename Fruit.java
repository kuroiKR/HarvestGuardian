import java.awt.*;
import javax.swing.*;

public class Fruit {
    private Image image;
    private String name;
    public Fruit(String name, String path) {
        this.name = name;
        this.image = new ImageIcon(path).getImage();
    }
    public Image getImage() { return image; }
    public String getName() { return name; }
}
