import java.awt.*;
import javax.swing.*;

public class Character {
    private int x, y, width, height, direction = 0, animFrame = 0;
    private int moveStep = 8;
    private Image[][] frames;

    public Character(String folderPath) {
        frames = new Image[4][2];
        frames[0][0] = new ImageIcon(folderPath + "/character-down-right.png").getImage();
        frames[0][1] = new ImageIcon(folderPath + "/character-down-left.png").getImage();
        frames[1][0] = new ImageIcon(folderPath + "/character-stop-left.png").getImage();
        frames[1][1] = new ImageIcon(folderPath + "/character-move-left.png").getImage();
        frames[2][0] = new ImageIcon(folderPath + "/character-stop-right.png").getImage();
        frames[2][1] = new ImageIcon(folderPath + "/character-move-right.png").getImage();
        frames[3][0] = new ImageIcon(folderPath + "/character-up-right.png").getImage();
        frames[3][1] = new ImageIcon(folderPath + "/character-up-left.png").getImage();
        width = frames[0][0].getWidth(null) / 20;
        height = frames[0][0].getHeight(null) / 20;
    }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public void draw(Graphics g, JPanel panel) { g.drawImage(frames[direction][animFrame], x, y, width, height, panel); }
    public void nextFrame() { animFrame = (animFrame + 1) % 2; }
    public void move(int keyCode, int frameWidth, int frameHeight) {
    int marginBottom = 40; // ป้องกันทะลุขอบล่าง (เพิ่มขึ้น)
        switch (keyCode) {
            case java.awt.event.KeyEvent.VK_W: direction = 3; y = Math.max(0, y - moveStep); break;
            case java.awt.event.KeyEvent.VK_S: direction = 0; y = Math.min(frameHeight - height - marginBottom, y + moveStep); break;
            case java.awt.event.KeyEvent.VK_A: direction = 1; x = Math.max(0, x - moveStep); break;
            case java.awt.event.KeyEvent.VK_D: direction = 2; x = Math.min(frameWidth - width, x + moveStep); break;
        }
    }
    public int getX() { return x; } public int getY() { return y; } public int getWidth() { return width; } public int getHeight() { return height; }
}
