import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


import java.util.*;
import java.awt.*;
import javax.swing.*;

public class GamePanel extends JPanel {
    // ===== สำหรับ respawn enemy =====
    private javax.swing.Timer respawnTimer = null;
    private Image background;
    private Character character;
    private javax.swing.Timer animationTimer;
    private Rectangle[] farmPlots;
    private boolean showMenu = false;
    private int menuX, menuY;

    private Image strawberries = new ImageIcon("fruit/strawberries.png").getImage();
    private Image grape = new ImageIcon("fruit/grape.png").getImage();
    private Image watermelon = new ImageIcon("fruit/watermelon.png").getImage();
    private Image orange = new ImageIcon("fruit/orange.png").getImage();

    private List<PlantedFruit> plantedFruits = new ArrayList<>();
    private Rectangle currentPlot = null;
    private String selectedFruitName = "";
    private List<TruckOrder> truckOrders = new ArrayList<>();
    private int truckOrderStartX = 40;
    private int truckOrderY = 70;
    private int truckWidth = 260;
    private int truckHeight = 160;
    private int truckX = 500;
    private int truckStartX;
    private int truckOffscreenX;
    private boolean truckMoving = false;
    private boolean truckLeaving = false;
    private Image[] truckFramesLeft = {
        new ImageIcon("truck/truck1-left.png").getImage(),
        new ImageIcon("truck/truck2-left.png").getImage()
    };
    private Image[] truckFramesRight = {
        new ImageIcon("truck/truck1-right.png").getImage(),
        new ImageIcon("truck/truck2-right.png").getImage()
    };
    private int truckAnimFrame = 0;
    private javax.swing.Timer truckAnimationTimer;
    private javax.swing.Timer truckMoveTimer;
    private List<Enemy> enemies = new ArrayList<>();
    private int ordersCompleted = 0;
    private String destroyedMessage = null;
    private int destroyedMessageY = 0;
    private javax.swing.Timer destroyedMessageTimer = null;
    public void showDestroyedMessage(String msg) {
        destroyedMessage = msg;
        destroyedMessageY = 320;
        if (destroyedMessageTimer != null) destroyedMessageTimer.stop();
        destroyedMessageTimer = new javax.swing.Timer(30, e -> {
            destroyedMessageY -= 3;
            repaint();
        });
        destroyedMessageTimer.start();
        new javax.swing.Timer(1200, e -> {
            destroyedMessage = null;
            if (destroyedMessageTimer != null) destroyedMessageTimer.stop();
            repaint();
        }).start();
    }
    public GamePanel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        background = new ImageIcon("Level1.png").getImage();
        character = new Character("character");
        character.setPosition(width / 2, height / 2);
        farmPlots = new Rectangle[] {
            new Rectangle(60, 300, 140, 100),
            new Rectangle(240, 300, 140, 100),
            new Rectangle(410, 300, 140, 100),
            new Rectangle(590, 300, 140, 100),
            new Rectangle(60, 430, 140, 100),
            new Rectangle(240, 430, 140, 100),
            new Rectangle(410, 430, 140, 100),
            new Rectangle(590, 430, 140, 100)
        };
        initTruckOrdersLevel1();
        animationTimer = new javax.swing.Timer(300, e -> {
            character.nextFrame();
            repaint();
        });
        animationTimer.start();
        truckX = getWidth() - truckWidth - 10;
        truckStartX = truckX;
        truckOffscreenX = getWidth();
        truckMoveTimer = new javax.swing.Timer(16, e -> {
            if (truckMoving) {
                int speed = 8;
                if (truckLeaving) {
                    truckX += speed;
                    if (truckX > truckOffscreenX) {
                        truckMoving = false;
                        randomizeTruckOrders();
                        truckLeaving = false;
                        truckX = truckOffscreenX;
                        truckMoving = true;
                    }
                } else {
                    truckX -= speed;
                    if (truckX <= truckStartX) {
                        truckX = truckStartX;
                        truckMoving = false;
                    }
                }
                repaint();
            }
        });
        truckMoveTimer.start();
        truckAnimationTimer = new javax.swing.Timer(200, e -> {
            truckAnimFrame = (truckAnimFrame + 1) % 2;
            repaint();
        });
        truckAnimationTimer.start();
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_E) toggleMenu();
                else if (key == KeyEvent.VK_F) harvestFruit();
                else if (key == KeyEvent.VK_R) {
                    int charCenterX = character.getX() + character.getWidth() / 2;
                    int charCenterY = character.getY() + character.getHeight() / 2;
                    Enemy target = null;
                    for (Enemy enemy : enemies) {
                        Rectangle eb = enemy.getBounds();
                        int ex = eb.x + eb.width/2, ey = eb.y + eb.height/2;
                        double dist = Math.hypot(charCenterX - ex, charCenterY - ey);
                        if (dist < Math.max(eb.width, eb.height)/2 + 30) { target = enemy; break; }
                    }
                    if (target != null) {
                        target.hit(GamePanel.this);
                        if (target.getHitCount() >= target.getMaxHit()) {
                            enemies.remove(target);
                            repaint();
                            if (enemies.isEmpty()) {
                                if (GamePanel.this.respawnTimer != null) GamePanel.this.respawnTimer.stop();
                                GamePanel.this.respawnTimer = new javax.swing.Timer(30000, ev -> {
                                    spawnEnemies();
                                    repaint();
                                });
                                GamePanel.this.respawnTimer.setRepeats(false);
                                GamePanel.this.respawnTimer.start();
                            }
                        }
                    }
                }
                else character.move(key, width, height);
                repaint();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (showMenu && currentPlot != null) {
                    int mx = e.getX();
                    int my = e.getY();
                    Fruit fruitClicked = null;
                    String fruitName = "";
                    int fruitCount = upgradedToLevel2 ? 4 : 3;
                    int menuW = 80, fruitSizeMenu = 42;
                    int fruitX = menuX + (menuW - fruitSizeMenu) / 2;
                    int menuYAdj = menuY;
                    // ป้องกันเมนูทะลุขอบล่าง
                    int menuH = fruitCount * 55 + 20;
                    if (menuYAdj + menuH > getHeight()) menuYAdj = getHeight() - menuH - 10;
                    // ป้องกันเมนูทะลุขอบขวา
                    int menuXAdj = menuX;
                    if (menuXAdj + menuW > getWidth()) menuXAdj = getWidth() - menuW - 10;
                    Rectangle[] fruitRects = new Rectangle[fruitCount];
                    for (int i = 0; i < fruitCount; i++) {
                        int fy = menuYAdj + 12 + i * 55;
                        fruitRects[i] = new Rectangle(menuXAdj + (menuW - fruitSizeMenu) / 2, fy, fruitSizeMenu, fruitSizeMenu);
                    }
                    if (fruitRects[0].contains(mx, my)) {
                        fruitClicked = new Fruit("Strawberries", "fruit/strawberries.png");
                        fruitName = "Strawberries";
                    } else if (fruitRects[1].contains(mx, my)) {
                        fruitClicked = new Fruit("Grape", "fruit/grape.png");
                        fruitName = "Grape";
                    } else if (fruitRects[2].contains(mx, my)) {
                        fruitClicked = new Fruit("Watermelon", "fruit/watermelon.png");
                        fruitName = "Watermelon";
                    } else if (fruitCount == 4 && fruitRects[3].contains(mx, my)) {
                        fruitClicked = new Fruit("Orange", "fruit/orange.png");
                        fruitName = "Orange";
                    }
                    if (fruitClicked != null) {
                        boolean alreadyPlanted = false;
                        for (PlantedFruit pf : plantedFruits) {
                            if (pf.plot.equals(currentPlot)) {
                                alreadyPlanted = true;
                                break;
                            }
                        }
                        if (!alreadyPlanted) {
                            PlantedFruit pf = new PlantedFruit(currentPlot, fruitClicked);
                            plantedFruits.add(pf);
                            pf.startGrowing(GamePanel.this);
                            selectedFruitName = fruitName;
                            showMenu = false;
                            currentPlot = null;
                        }
                    }
                }
            }
        });
    }
    // --- เพิ่มตัวแปรสำหรับแสดง wheat field popup ---
    private boolean showWheatPopup = false;
    private long wheatPopupStart = 0;
    private final int WHEAT_POPUP_DURATION = 5000; // 5 วินาที
    private Image wheatPopupImg = new ImageIcon("Level 2 Wheat fields.png").getImage();

    private void spawnEnemies() {
        enemies.clear();
        int n = upgradedToLevel2 ? 5 : 3;
        List<String> types = new ArrayList<>();
        types.add("enemy1"); types.add("enemy2"); types.add("enemy3");
        Random rand = new Random();
        List<Integer> plotIdx = new ArrayList<>();
        for (int i = 0; i < farmPlots.length; i++) plotIdx.add(i);
        Collections.shuffle(plotIdx);
        for (int i = 0; i < n; i++) {
            String type = types.get(rand.nextInt(types.size()));
            int enemyW, enemyH;
            if (type.equals("enemy1")) { enemyW = 100; enemyH = 90; }
            else if (type.equals("enemy2")) { enemyW = 80; enemyH = 80; }
            else { enemyW = 90; enemyH = 60; }
            int idx = plotIdx.get(i % plotIdx.size());
            Rectangle plot = farmPlots[idx];
            int px = plot.x + (plot.width - enemyW) / 2;
            int py = plot.y + (plot.height - enemyH) / 2;
            enemies.add(new Enemy(type, idx, px, py, enemyW, enemyH, this));
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        Graphics2D g2d = (Graphics2D) g.create();
        for (PlantedFruit pf : plantedFruits) {
            pf.draw(g2d, this);
        }
        g2d.dispose();
        int truckX = getWidth() - truckWidth - 10;
        int truckY = 60;
        Image[] truckFrames = truckLeaving ? truckFramesRight : truckFramesLeft;
        g.drawImage(truckFrames[truckAnimFrame], truckX, truckY, truckWidth, truckHeight, this);
        for (Enemy e : enemies) {
            int idx = e.getPlotIndex();
            Rectangle plot = (idx >= 0 && idx < farmPlots.length) ? farmPlots[idx] : new Rectangle(0,0,100,100);
            e.draw(g, this, plot);
        }
        drawTruckOrders(g); // <-- วาดออร์เดอร์ก่อน
        character.draw(g, this); // <-- วาดตัวละครทับออร์เดอร์
        for (Enemy e : enemies) {
            if (e.isShowHit()) {
                g.setFont(new Font("Arial", Font.BOLD, 28));
                g.setColor(Color.RED);
                String msg = "Hit";
                Rectangle eb = e.getBounds();
                int strW = g.getFontMetrics().stringWidth(msg);
                g.drawString(msg, eb.x + (eb.width-strW)/2, eb.y + e.getHitY());
            }
        }
        if (showWheatPopup) {
            int popupW = 400, popupH = 250;
            int x = (getWidth() - popupW) / 2;
            int y = (getHeight() - popupH) / 2;
            g.drawImage(wheatPopupImg, x, y, popupW, popupH, this);
        }
        if (showMenu) {
            drawFruitMenu(g);
        }
        if (destroyedMessage != null) {
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.setColor(Color.RED);
            int strW = g.getFontMetrics().stringWidth(destroyedMessage);
            g.drawString(destroyedMessage, (getWidth() - strW) / 2, destroyedMessageY);
        }
    }
    private void toggleMenu() {
        if (showMenu) {
            showMenu = false;
            currentPlot = null;
        } else {
            int charCenterX = character.getX() + character.getWidth() / 2;
            int charCenterY = character.getY() + character.getHeight() / 2;
            currentPlot = null;
            for (Rectangle plot : farmPlots) {
                if (plot.contains(charCenterX, charCenterY)) {
                    boolean alreadyPlanted = false;
                    for (PlantedFruit pf : plantedFruits) {
                        if (pf.plot.equals(plot)) {
                            alreadyPlanted = true;
                            break;
                        }
                    }
                    if (!alreadyPlanted) {
                        currentPlot = plot;
                        showMenu = true;
                        menuX = plot.x + plot.width + 10;
                        menuY = plot.y;
                        int menuWidth = 70;
                        int menuHeight = 220;
                        if (menuX + menuWidth > getWidth()) {
                            menuX = getWidth() - menuWidth - 10;
                        }
                        if (menuY + menuHeight > getHeight()) {
                            menuY = getHeight() - menuHeight - 10;
                        }
                        break;
                    }
                }
            }
        }
        repaint();
    }
    private void harvestFruit() {
        int charCenterX = character.getX() + character.getWidth() / 2;
        int charCenterY = character.getY() + character.getHeight() / 2;
        System.out.println("[DEBUG] charCenterX=" + charCenterX + ", charCenterY=" + charCenterY);
        PlantedFruit target = null;
        for (PlantedFruit pf : plantedFruits) {
            System.out.println("[DEBUG] plot=" + pf.plot + ", scale=" + pf.scale);
            if (pf.plot.contains(charCenterX, charCenterY) && pf.scale >= 0.6f) {
                System.out.println("[DEBUG] Found harvestable fruit at plot: " + pf.plot);
                target = pf;
                break;
            }
        }
        if (target != null) {
            plantedFruits.remove(target);
            selectedFruitName = "";
            currentPlot = null;
            showMenu = false;
            for (TruckOrder order : truckOrders) {
                if (order.fruitImage == target.fruit.getImage()) {
                    if (order.currentCount < order.requiredCount) {
                        order.currentCount++;
                        break;
                    }
                }
            }
            boolean allOrdersCompleted = true;
            for (TruckOrder order : truckOrders) {
                if (order.currentCount < order.requiredCount) {
                    allOrdersCompleted = false;
                    break;
                }
            }
            if (allOrdersCompleted) {
                ordersCompleted++;
                truckLeaving = true;
                truckMoving = true;
                truckOffscreenX = getWidth();
                if (ordersCompleted == 2) spawnEnemies();
                // ก่อนอัปเกรดไปเลเวล 2 ให้แสดง wheat popup
                if (ordersCompleted == 5) { //
                    showWheatPopup = true;
                    wheatPopupStart = System.currentTimeMillis();
                    repaint();
                    new javax.swing.Timer(WHEAT_POPUP_DURATION, e -> {
                        showWheatPopup = false;
                        upgradeToLevel2();
                        repaint();
                    }).start();
                }
            }
            repaint();
            System.out.println("Harvested fruit!");
        } else {
            System.out.println("No harvestable fruit found.");
        }
    }
    private void initTruckOrdersLevel1() {
        TruckOrderUtils.initOrders(truckOrders, watermelon, grape, strawberries);
    }
    private void initTruckOrdersLevel2() {
        TruckOrderUtils.initOrders(truckOrders, watermelon, grape, strawberries, orange);
    }
    private void randomizeTruckOrders() {
        java.util.List<Image> fruitImages = new ArrayList<>();
        fruitImages.add(watermelon);
        fruitImages.add(grape);
        fruitImages.add(strawberries);
        fruitImages.add(orange);
        int fruitCount = upgradedToLevel2 ? 4 : 3;
        TruckOrderUtils.randomizeOrders(truckOrders, fruitImages, fruitCount);
    }
    private void drawTruckOrders(Graphics g) {
        int startX = truckOrderStartX;
        int y = truckOrderY;
        int ovalSize = 100; // ปรับขนาดวงกลมให้เล็กลง
        int fruitSizeTruck = 50;
        int fruitOffset = (ovalSize - fruitSizeTruck) / 2;
        for (TruckOrder order : truckOrders) {
            g.setColor(Color.WHITE);
            g.fillOval(startX, y, ovalSize, ovalSize);
            g.setColor(Color.BLACK);
            g.drawOval(startX, y, ovalSize, ovalSize);
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.setColor(Color.BLACK);
            int strWidth = g.getFontMetrics().stringWidth(order.currentCount + "/" + order.requiredCount);
            int strX = startX + (ovalSize - strWidth) / 2;
            int strY = y + 30;
            g.drawString(order.currentCount + "/" + order.requiredCount, strX, strY);
            g.drawImage(order.fruitImage, startX + fruitOffset, y + 35, fruitSizeTruck, fruitSizeTruck, this);
            startX += 110; // ระยะห่างระหว่างวงกลม
        }
    }
    // --- เมนูเลือกผลไม้ (เลเวล 2) ---
    private void drawFruitMenu(Graphics g) {
        int fruitCount = upgradedToLevel2 ? 4 : 3;
        int menuW = 80, menuH = fruitCount * 55 + 20;
        int x = menuX, y = menuY;
        // ป้องกันเมนูทะลุขอบล่าง
        if (y + menuH > getHeight()) y = getHeight() - menuH - 10;
        // ป้องกันเมนูทะลุขอบขวา
        if (x + menuW > getWidth()) x = getWidth() - menuW - 10;
        g.setColor(new Color(255, 255, 255, 230));
        g.fillRoundRect(x, y, menuW, menuH, 18, 18);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(x, y, menuW, menuH, 18, 18);
        int fruitSizeMenu = 42;
        int fruitX = x + (menuW - fruitSizeMenu) / 2;
        Image[] imgs = upgradedToLevel2 ? new Image[]{strawberries, grape, watermelon, orange} : new Image[]{strawberries, grape, watermelon};
        for (int i = 0; i < fruitCount; i++) {
            int fy = y + 12 + i * 55;
            g.drawImage(imgs[i], fruitX, fy, fruitSizeMenu, fruitSizeMenu, this);
        }
    }
    private boolean upgradedToLevel2 = false;
    private void upgradeToLevel2() {
        if (upgradedToLevel2) return;
        upgradedToLevel2 = true;
        plantedFruits.clear(); // ลบผลไม้ที่ปลูกในเลเวล 1 ออก
        background = new ImageIcon("Level2.png").getImage();
        setupFarmPlotsLevel2();
        initTruckOrdersLevel2();
        spawnEnemies();
        repaint();
    }

    private void setupFarmPlotsLevel2() {
        // ปรับตำแหน่งและขนาดกล่องให้ตรงกับสี่เหลี่ยมสีน้ำตาลในพื้นหลัง
        farmPlots = new Rectangle[] {
            new Rectangle(90, 250, 130, 95),   // แถว 1
            new Rectangle(250, 250, 130, 95),
            new Rectangle(410, 250, 130, 95),
            new Rectangle(570, 250, 130, 95),

            new Rectangle(70, 340, 130, 95),   // แถว 2
            new Rectangle(240, 340, 130, 95),
            new Rectangle(410, 340, 130, 95),
            new Rectangle(590, 340, 130, 95),

            new Rectangle(45, 450, 140, 90),   // แถว 3
            new Rectangle(240, 450, 130, 90),
            new Rectangle(410, 450, 140, 90),
            new Rectangle(600, 450, 140, 90)
        };
    }
    public Rectangle[] getFarmPlots() { return farmPlots; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<PlantedFruit> getPlantedFruits() { return plantedFruits; }
}