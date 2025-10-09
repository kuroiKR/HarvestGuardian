import java.awt.*;
import javax.swing.*;

public class Enemy {
    private Image[] frames;
    private int animFrame = 0;
    private int x, y, width, height, plotIndex;
    private javax.swing.Timer animTimer;
    private int hitCount = 0, maxHit;
    private boolean showHit = false;
    private int hitY = 0;
    private javax.swing.Timer hitTimer = null;

    public Enemy(String baseName, int plotIndex, int x, int y, int width, int height, JPanel panel) {
        frames = new Image[2];
        frames[0] = new ImageIcon("enemy/" + baseName + "-1.png").getImage();
        frames[1] = new ImageIcon("enemy/" + baseName + "-2.png").getImage();
        this.x = x; this.y = y; this.width = width; this.height = height; this.plotIndex = plotIndex;
        this.maxHit = 3 + (int)(Math.random() * 4);
        animTimer = new javax.swing.Timer(300, e -> { animFrame = (animFrame + 1) % 2; panel.repaint(); });
        animTimer.start();
    }
    public void draw(Graphics g, JPanel panel, Rectangle plot) {
        int imgW = frames[animFrame].getWidth(panel);
        int imgH = frames[animFrame].getHeight(panel);
        // scale down to 60% of plot size, keep aspect ratio
        float scale = 0.6f;
        float aspect = (imgW > 0 && imgH > 0) ? (float)imgW / imgH : 1f;
        int drawW, drawH;
        if (aspect > 1) {
            drawW = (int)(plot.width * scale);
            drawH = (int)(drawW / aspect);
        } else {
            drawH = (int)(plot.height * scale);
            drawW = (int)(drawH * aspect);
        }
        int px = plot.x + (plot.width - drawW) / 2;
        int py = plot.y + (plot.height - drawH) / 2;
        g.drawImage(frames[animFrame], px, py, drawW, drawH, panel);
    }
    public int getPlotIndex() { return plotIndex; }
    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }
    public void hit(JPanel panel) {
        hitCount++;
        showHit = true;
        hitY = 0;
        if (hitTimer != null) hitTimer.stop();
        hitTimer = new javax.swing.Timer(30, e -> {
            hitY -= 2;
            panel.repaint();
        });
        hitTimer.start();
        new javax.swing.Timer(600, e -> {
            showHit = false;
            if (hitTimer != null) hitTimer.stop();
            panel.repaint();
        }).start();
    }
    public int getHitCount() { return hitCount; } public int getMaxHit() { return maxHit; }
    public boolean isShowHit() { return showHit; } public int getHitY() { return hitY; }
}
