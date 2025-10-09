import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class PlantedFruit {
    Rectangle plot;
    Fruit fruit;
    float alpha;
    float scale;
    javax.swing.Timer growTimer;
    javax.swing.Timer destroyTimer;
    boolean destroyScheduled = false;

    public PlantedFruit(Rectangle plot, Fruit fruit) {
        this.plot = plot;
        this.fruit = fruit;
        this.alpha = 0f;
        this.scale = 0.2f;
    }
    public void startGrowing(GamePanel panel) {
        int totalTicks = 300;
        final float minScale = 0.2f;
        final float maxScale = 0.6f;
        growTimer = new javax.swing.Timer(100, new ActionListener() {
            int ticks = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                ticks++;
                alpha = Math.min(1f, ticks / (float) totalTicks);
                scale = Math.min(maxScale, minScale + (maxScale - minScale) * ticks / totalTicks);
                // ถ้าโตเต็มที่และมี enemy อยู่ plot เดียวกัน ให้เริ่มจับเวลา destroy
                if (!destroyScheduled && scale >= maxScale) {
                    int myPlotIdx = -1;
                    Rectangle[] plots = panel.getFarmPlots();
                    for (int i = 0; i < plots.length; i++) if (plots[i] == plot) myPlotIdx = i;
                    if (myPlotIdx != -1) {
                        final int idx = myPlotIdx;
                        boolean hasEnemy = panel.getEnemies().stream().anyMatch(e2 -> e2.getPlotIndex() == idx);
                        if (hasEnemy) {
                            destroyScheduled = true;
                            destroyTimer = new javax.swing.Timer(3000, ev -> {
                                // เช็คอีกครั้งว่า enemy ยังอยู่ plot นี้ไหม
                                boolean stillHasEnemy = panel.getEnemies().stream().anyMatch(e2 -> e2.getPlotIndex() == idx);
                                List<PlantedFruit> pfList = panel.getPlantedFruits();
                                if (stillHasEnemy && pfList.contains(PlantedFruit.this) && scale >= maxScale) {
                                    pfList.remove(PlantedFruit.this);
                                    panel.showDestroyedMessage("Fruit obliterated!");
                                    panel.repaint();
                                }
                                destroyTimer.stop();
                            });
                            destroyTimer.setRepeats(false);
                            destroyTimer.start();
                        }
                    }
                }
                panel.repaint();
                if (ticks >= totalTicks) growTimer.stop();
            }
        });
        growTimer.start();
    }

    public void draw(Graphics2D g2d, JPanel panel) {
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        int w = (int)(plot.width * scale);
        int h = (int)(plot.height * scale);
        int x = plot.x + (plot.width - w) / 2;
        int y = plot.y + (plot.height - h) / 2;
        g2d.drawImage(fruit.getImage(), x, y, w, h, panel);
    }
}
