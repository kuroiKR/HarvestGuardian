import java.awt.*;
import javax.swing.*;

public class Truck {
    private Image[] framesLeft;
    private Image[] framesRight;
    private int animFrame = 0;
    private int x, y, width, height;
    private int startX, offscreenX;
    private boolean moving = false;
    private boolean leaving = false;
    private Timer animationTimer;
    private Timer moveTimer;
    private JPanel panel;

    public Truck(JPanel panel, int panelWidth, int panelHeight) {
        this.panel = panel;
        framesLeft = new Image[] {
            new ImageIcon("truck/truck1-left.png").getImage(),
            new ImageIcon("truck/truck2-left.png").getImage()
        };
        framesRight = new Image[] {
            new ImageIcon("truck/truck1-right.png").getImage(),
            new ImageIcon("truck/truck2-right.png").getImage()
        };
        width = 260;
        height = 160;
        x = panelWidth - width - 10;
        y = 60;
        startX = x;
        offscreenX = panelWidth;
        animationTimer = new Timer(200, e -> {
            animFrame = (animFrame + 1) % 2;
            panel.repaint();
        });
        animationTimer.start();
        moveTimer = new Timer(16, e -> {
            if (moving) {
                int speed = 8;
                if (leaving) {
                    x += speed;
                    if (x > offscreenX) {
                        moving = false;
                        if (panel instanceof GamePanel) {
                            // ((GamePanel)panel).onTruckLeftScreen(); // ไม่มี method นี้ใน GamePanel
                        }
                        leaving = false;
                        x = offscreenX;
                        moving = true;
                    }
                } else {
                    x -= speed;
                    if (x <= startX) {
                        x = startX;
                        moving = false;
                    }
                }
                panel.repaint();
            }
        });
        moveTimer.start();
    }
    public void draw(Graphics g, int panelWidth) {
        Image[] frames = leaving ? framesRight : framesLeft;
        g.drawImage(frames[animFrame], x, y, width, height, panel);
    }
    public void setLeaving(boolean leaving) { this.leaving = leaving; }
    public void setMoving(boolean moving) { this.moving = moving; }
    public boolean isMoving() { return moving; }
    public boolean isLeaving() { return leaving; }
    public void setOffscreenX(int offscreenX) { this.offscreenX = offscreenX; }
    public void setStartX(int startX) { this.startX = startX; }
    public void setX(int x) { this.x = x; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void stop() { moving = false; }
}

