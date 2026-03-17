import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

/**
 * Lớp SnakeGame nâng cao - Phiên bản Đồ án chuyên nghiệp
 * Hỗ trợ điều khiển Menu bằng chuột và thay đổi kiểu chướng ngại vật theo mức độ
 */
public class SnakeGame extends JPanel implements ActionListener, KeyListener, MouseListener {

    // Cấu hình hằng số
    private final int TILE_SIZE = 25;
    private final int WIDTH = 600;
    private final int HEIGHT = 600;
    private final String HIGH_SCORE_FILE = "highscore.txt";

    // Lớp nội bộ tọa độ
    private class Tile {
        int x, y;
        Tile(int x, int y) { this.x = x; this.y = y; }
    }

    // Thành phần game
    private Tile snakeHead;
    private ArrayList<Tile> snakeBody;
    private Tile food;
    private ArrayList<Tile> walls; 
    private Random random;

    // Trạng thái game
    private int velocityX, velocityY;
    private Timer gameLoop;
    private boolean gameOver = false;
    private boolean gameStarted = false;
    private boolean isClassicMode = false;
    private int currentDifficulty = 1; // 1: Dễ, 2: Trung bình, 3: Khó
    private int score = 0;
    private int highScore = 0;
    private int currentDelay = 150; 
    private int blinkAlpha = 255; 
    private boolean blinkIncreasing = false;

    // Tọa độ các nút (Cards) để xử lý click chuột
    private final int CARD_X = 120;
    private final int CARD_W = 360;
    private final int CARD_H = 65;
    private final int[] CARD_Y_POSITIONS = {180, 260, 340, 420};

    public SnakeGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(15, 15, 20));
        addKeyListener(this);
        addMouseListener(this); 
        setFocusable(true);

        random = new Random();
        walls = new ArrayList<>();
        loadHighScore();
        initGame();
        
        Timer menuTimer = new Timer(50, e -> {
            if (!gameStarted) {
                if (blinkIncreasing) {
                    blinkAlpha += 15;
                    if (blinkAlpha >= 255) { blinkAlpha = 255; blinkIncreasing = false; }
                } else {
                    blinkAlpha -= 15;
                    if (blinkAlpha <= 100) { blinkAlpha = 100; blinkIncreasing = true; }
                }
                repaint();
            }
        });
        menuTimer.start();
    }

    private void initGame() {
        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<>();
        velocityX = 0;
        velocityY = 0;
        score = 0;
        gameOver = false;
        
        if (!isClassicMode) {
            generateWallsByDifficulty();
        } else {
            walls.clear();
        }
        
        placeFood();
        
        if (gameLoop != null) gameLoop.stop();
        gameLoop = new Timer(currentDelay, this);
    }

    private void generateWallsByDifficulty() {
        walls.clear();
        int cols = WIDTH / TILE_SIZE;
        int rows = HEIGHT / TILE_SIZE;

        if (currentDifficulty == 1) { // MỨC DỄ: Tường bao đơn giản hoặc 2 thanh ngang
            for (int i = 5; i < 15; i++) {
                walls.add(new Tile(i, 8));
                walls.add(new Tile(cols - i - 1, 16));
            }
        } 
        else if (currentDifficulty == 2) { // MỨC TRUNG BÌNH: Kiểu chướng ngại vật mới (4 góc chữ L)
            int offset = 4;
            int length = 6;
            for (int i = 0; i < length; i++) {
                // Góc trên bên trái
                walls.add(new Tile(offset + i, offset));
                walls.add(new Tile(offset, offset + i));
                // Góc trên bên phải
                walls.add(new Tile(cols - offset - 1 - i, offset));
                walls.add(new Tile(cols - offset - 1, offset + i));
                // Góc dưới bên trái
                walls.add(new Tile(offset + i, rows - offset - 1));
                walls.add(new Tile(offset, rows - offset - 1 - i));
                // Góc dưới bên phải
                walls.add(new Tile(cols - offset - 1 - i, rows - offset - 1));
                walls.add(new Tile(cols - offset - 1, rows - offset - 1 - i));
            }
        } 
        else if (currentDifficulty == 3) { // MỨC KHÓ: Mê cung phức tạp hơn
            for (int i = 0; i < cols; i++) {
                if (i % 4 == 0) continue;
                walls.add(new Tile(i, 10));
                walls.add(new Tile(cols - i - 1, 18));
            }
        }
    }

    private void placeFood() {
        while (true) {
            int x = random.nextInt(WIDTH / TILE_SIZE);
            int y = random.nextInt(HEIGHT / TILE_SIZE);
            Tile newFood = new Tile(x, y);
            
            boolean onWall = walls.stream().anyMatch(w -> collision(w, newFood));
            boolean onSnake = collision(snakeHead, newFood) || snakeBody.stream().anyMatch(b -> collision(b, newFood));
            
            if (!onWall && !onSnake) {
                food = newFood;
                break;
            }
        }
    }

    private boolean collision(Tile t1, Tile t2) {
        return t1.x == t2.x && t1.y == t2.y;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (!gameStarted) {
            drawMenu(g2d);
        } else {
            drawGame(g2d);
        }
    }

    private void drawMenu(Graphics2D g) {
        GradientPaint gp = new GradientPaint(0, 0, new Color(20, 20, 30), 0, HEIGHT, new Color(40, 40, 60));
        g.setPaint(gp);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setFont(new Font("Segoe UI", Font.BOLD, 45));
        g.setColor(new Color(0, 0, 0, 100));
        g.drawString("SNAKE GAME PRO", 103, 113); 
        g.setColor(new Color(0, 255, 127));
        g.drawString("SNAKE GAME PRO", 100, 110);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g.setColor(new Color(200, 200, 200));
        g.drawString("Kỷ lục hiện tại: " + highScore, 220, 150);

        // Menu Cards
        drawDifficultyCard(g, "1", "DỄ", "Tốc độ chậm, tường đơn giản", new Color(46, 204, 113), CARD_Y_POSITIONS[0]);
        drawDifficultyCard(g, "2", "TRUNG BÌNH", "Tường chữ L, thử thách", new Color(241, 196, 15), CARD_Y_POSITIONS[1]);
        drawDifficultyCard(g, "3", "KHÓ", "Mê cung, tốc độ cực nhanh!", new Color(231, 76, 60), CARD_Y_POSITIONS[2]);
        drawDifficultyCard(g, "4", "CỔ ĐIỂN", "Không chướng ngại vật", new Color(52, 152, 219), CARD_Y_POSITIONS[3]);

        g.setColor(new Color(255, 255, 255, blinkAlpha));
        g.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        g.drawString("Dùng chuột click vào chế độ để bắt đầu", 165, 530);
    }

    private void drawDifficultyCard(Graphics2D g, String key, String title, String desc, Color color, int y) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fillRoundRect(CARD_X + 4, y + 4, CARD_W, CARD_H, 15, 15);
        g.setColor(new Color(50, 50, 70));
        g.fillRoundRect(CARD_X, y, CARD_W, CARD_H, 15, 15);
        g.setColor(color);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(CARD_X, y, CARD_W, CARD_H, 15, 15);
        g.setColor(color);
        g.fillOval(CARD_X + 20, y + 12, 40, 40);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.drawString(key, CARD_X + 33, y + 39);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g.drawString(title, CARD_X + 80, y + 27);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(new Color(200, 200, 200));
        g.drawString(desc, CARD_X + 80, y + 50);
    }

    private void drawGame(Graphics2D g) {
        if (!isClassicMode) {
            g.setColor(new Color(120, 120, 140));
            for (Tile wall : walls) {
                g.fill3DRect(wall.x * TILE_SIZE, wall.y * TILE_SIZE, TILE_SIZE, TILE_SIZE, true);
            }
        }

        g.setColor(new Color(255, 50, 50));
        g.fillOval(food.x * TILE_SIZE + 3, food.y * TILE_SIZE + 3, TILE_SIZE - 6, TILE_SIZE - 6);

        for (int i = 0; i < snakeBody.size(); i++) {
            Tile part = snakeBody.get(i);
            g.setColor(new Color(46, 125, 50));
            g.fillRoundRect(part.x * TILE_SIZE + 1, part.y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2, 8, 8);
        }

        g.setColor(new Color(102, 187, 106));
        g.fillRoundRect(snakeHead.x * TILE_SIZE, snakeHead.y * TILE_SIZE, TILE_SIZE, TILE_SIZE, 12, 12);
        
        g.setColor(Color.WHITE);
        g.fillOval(snakeHead.x * TILE_SIZE + 4, snakeHead.y * TILE_SIZE + 5, 6, 6);
        g.fillOval(snakeHead.x * TILE_SIZE + 15, snakeHead.y * TILE_SIZE + 5, 6, 6);
        g.setColor(Color.BLACK);
        g.fillOval(snakeHead.x * TILE_SIZE + 6, snakeHead.y * TILE_SIZE + 7, 3, 3);
        g.fillOval(snakeHead.x * TILE_SIZE + 17, snakeHead.y * TILE_SIZE + 7, 3, 3);

        g.setColor(new Color(255, 255, 255, 200));
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString("Điểm: " + score, 15, 30);
        g.drawString("Kỷ lục: " + highScore, 15, 55);
        
        String modeText = isClassicMode ? "CỔ ĐIỂN" : (currentDifficulty == 1 ? "DỄ" : (currentDifficulty == 2 ? "TRUNG BÌNH" : "KHÓ"));
        g.setColor(new Color(200, 200, 200));
        g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g.drawString("CHẾ ĐỘ: " + modeText, 15, 80);

        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(new Color(231, 76, 60));
            g.setFont(new Font("Segoe UI", Font.BOLD, 45));
            g.drawString("THẤT BẠI!", 190, 270);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            g.setColor(Color.WHITE);
            g.drawString("Điểm đạt được: " + score, 220, 310);
            g.drawString("Nhấn SPACE hoặc CLICK để quay lại", 150, 360);
        }
    }

    public void move() {
        if (velocityX == 0 && velocityY == 0) return;

        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            score += 10;
            Toolkit.getDefaultToolkit().beep();
            placeFood();
            updateDifficulty();
        }

        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Tile part = snakeBody.get(i);
            if (i == 0) {
                part.x = snakeHead.x; part.y = snakeHead.y;
            } else {
                Tile prev = snakeBody.get(i - 1);
                part.x = prev.x; part.y = prev.y;
            }
        }

        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        if (snakeHead.x < 0 || snakeHead.x >= WIDTH/TILE_SIZE || snakeHead.y < 0 || snakeHead.y >= HEIGHT/TILE_SIZE) {
            endGame();
        }

        if (!isClassicMode) {
            for (Tile wall : walls) if (collision(snakeHead, wall)) endGame();
        }
        
        for (Tile part : snakeBody) if (collision(snakeHead, part)) endGame();
    }

    private void updateDifficulty() {
        if (score % 50 == 0 && currentDelay > 40) {
            currentDelay -= 8;
            gameLoop.setDelay(currentDelay);
        }
    }

    private void endGame() {
        gameOver = true;
        gameLoop.stop();
        if (score > highScore) {
            highScore = score;
            saveHighScore();
        }
    }

    private void saveHighScore() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {
            pw.print(highScore);
        } catch (IOException e) {}
    }

    private void loadHighScore() {
        try (BufferedReader br = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            String line = br.readLine();
            if (line != null) highScore = Integer.parseInt(line);
        } catch (Exception e) { highScore = 0; }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && gameStarted) move();
        repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();

        if (!gameStarted) {
            for (int i = 0; i < CARD_Y_POSITIONS.length; i++) {
                if (mx >= CARD_X && mx <= CARD_X + CARD_W && 
                    my >= CARD_Y_POSITIONS[i] && my <= CARD_Y_POSITIONS[i] + CARD_H) {
                    
                    switch(i) {
                        case 0: isClassicMode = false; currentDifficulty = 1; currentDelay = 180; break;
                        case 1: isClassicMode = false; currentDifficulty = 2; currentDelay = 110; break;
                        case 2: isClassicMode = false; currentDifficulty = 3; currentDelay = 60; break;
                        case 3: isClassicMode = true; currentDifficulty = 1; currentDelay = 130; break;
                    }
                    startNewGame();
                    return;
                }
            }
        } else if (gameOver) {
            gameStarted = false;
            initGame();
            repaint();
        }
    }

    private void startNewGame() {
        gameStarted = true;
        initGame();
        gameLoop.start();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (gameStarted && !gameOver) {
            if (key == KeyEvent.VK_UP && velocityY != 1) { velocityX = 0; velocityY = -1; }
            else if (key == KeyEvent.VK_DOWN && velocityY != -1) { velocityX = 0; velocityY = 1; }
            else if (key == KeyEvent.VK_LEFT && velocityX != 1) { velocityX = -1; velocityY = 0; }
            else if (key == KeyEvent.VK_RIGHT && velocityX != -1) { velocityX = 1; velocityY = 0; }
        } else if (gameOver && key == KeyEvent.VK_SPACE) {
            gameStarted = false;
            initGame();
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Game Pro");
        SnakeGame game = new SnakeGame();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}