import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener {
    class Block {
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean alive = true;
        boolean used = false;

        Block(int x, int y, int width, int height, Image img) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    // board
    int tileSize = 32;
    int rows = 16;
    int columns = 16;
    int boardwidth = 16 * 32;
    int boardheight = 16 * 32;

    Image shipImg;
    Image alienImg;
    Image alienCyanImg;
    Image alienMagentaImg;
    Image alienYellowImg;
    ArrayList<Image> alienImgArray;

    // ship
    int shipwidth = tileSize * 2;
    int shipHeight = tileSize;
    int shipX = tileSize * columns / 2 - tileSize;
    int shipY = boardheight - tileSize * 2;
    int shipVelocityX = tileSize;
    Block ship;

    // aliens
    ArrayList<Block> alienArray;
    int alienWidth = tileSize * 2;
    int alienHeight = tileSize;
    int alienX = tileSize;
    int alienY = tileSize;

    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0;
    int alienVelocityX = 1;

    // bullets
    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize / 8;
    int bulletHeight = tileSize / 2;
    int bulletVelocityY = -10;

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;

    // --- animation fields for Game Over ---
    private float gameOverAlpha = 0f;   // 0..1 fade
    private float gameOverScale = 0.8f; // start small -> pop
    private long gameOverStartTime = 0L;
    private Timer gameOverTimer;        // separate timer for animation

    SpaceInvaders() {
        setPreferredSize(new Dimension(boardwidth, boardheight));
        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(this);

        shipImg = new ImageIcon(getClass().getResource("./ship.png")).getImage();
        alienImg = new ImageIcon(getClass().getResource("./alien.png")).getImage();
        alienCyanImg = new ImageIcon(getClass().getResource("./alien-cyan.png")).getImage();
        alienMagentaImg = new ImageIcon(getClass().getResource("./alien-magenta.png")).getImage();
        alienYellowImg = new ImageIcon(getClass().getResource("./alien-yellow.png")).getImage();

        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienImg);
        alienImgArray.add(alienCyanImg);
        alienImgArray.add(alienMagentaImg);
        alienImgArray.add(alienYellowImg);

        ship = new Block(shipX, shipY, shipwidth, shipHeight, shipImg);
        alienArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();
        // gameLoop
        gameLoop = new Timer(1000 / 60, this);
        createAliens();
        gameLoop.start();
    }

    // --- Sound helper ---
    private void playSound(String soundFileName) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(
                    getClass().getResource(soundFileName));
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (Exception e) {
            System.out.println("Audio resource not found: " + soundFileName);
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // ship
        g2.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);

        // aliens
        for (int i = 0; i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.alive) {
                g2.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
            }
        }
        // bullets
        g2.setColor(Color.white);
        for (int i = 0; i < bulletArray.size(); i++) {
            Block bullet = bulletArray.get(i);
            if (!bullet.used) {
                g2.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
            }
        }

        // HUD / score or animated Game Over
        if (!gameOver) {
            g2.setColor(Color.white);
            g2.setFont(new Font("Arial", Font.PLAIN, 32));
            g2.drawString(String.valueOf((int) score), 10, 35);
        } else {
            String text = "Game Over: " + (int) score;

            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int baseSize = 36;
            float scaledSize = baseSize * gameOverScale;
            Font font = new Font("Arial", Font.BOLD, baseSize).deriveFont(scaledSize);
            g2.setFont(font);

            Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, gameOverAlpha));

            FontMetrics fm = g2.getFontMetrics(font);
            int tx = (getWidth() - fm.stringWidth(text)) / 2;
            int ty = (getHeight() / 2) - (fm.getHeight() / 2) + fm.getAscent();

            int shadowAlpha = Math.min(200, (int) (200 * gameOverAlpha));
            g2.setColor(new Color(0, 0, 0, shadowAlpha));
            g2.drawString(text, tx + 4, ty + 4);

            g2.setColor(Color.white);
            g2.drawString(text, tx, ty);

            g2.setComposite(oldComp);
        }

        g2.dispose();
    }

    public void move() {
        for (int i = 0; i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.alive) {
                alien.x += alienVelocityX;

                if (alien.x + alien.width >= boardwidth || alien.x <= 0) {
                    alienVelocityX *= -1;
                    alien.x += alienVelocityX * 2;

                    for (int j = 0; j < alienArray.size(); j++) {
                        alienArray.get(j).y += alienHeight;
                    }
                }
                if (alien.y >= ship.y && !gameOver) {
                    triggerGameOver();
                }
            }
        }

        for (int i = 0; i < bulletArray.size(); i++) {
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocityY;

            for (int j = 0; j < alienArray.size(); j++) {
                Block alien = alienArray.get(j);
                if (!bullet.used && alien.alive && detectCollision(bullet, alien)) {
                    bullet.used = true;
                    alien.alive = false;
                    alienCount--;
                    score += 100;
                }
            }
        }

        while (bulletArray.size() > 0 && (bulletArray.get(0).used || bulletArray.get(0).y < 0)) {
            bulletArray.remove(0);
        }

        if (alienCount == 0) {
            score += alienColumns * alienRows * 100;
            alienColumns = Math.min(alienColumns + 1, columns / 2 - 2);
            alienRows = Math.min(alienRows + 1, rows - 6);
            alienArray.clear();
            bulletArray.clear();
            alienVelocityX = 1;
            createAliens();
        }
    }

    public void createAliens() {
        Random random = new Random();
        for (int r = 0; r < alienRows; r++) {
            for (int c = 0; c < alienColumns; c++) {
                int randomImgIndex = random.nextInt(alienImgArray.size());
                Block alien = new Block(
                        alienX + c * alienWidth,
                        alienY + r * alienHeight,
                        alienWidth,
                        alienHeight,
                        alienImgArray.get(randomImgIndex)
                );
                alienArray.add(alien);
            }
        }
        alienCount = alienArray.size();
    }

    public boolean detectCollision(Block a, Block b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            move();
        }
        repaint();
    }

    private void triggerGameOver() {
        gameOver = true;
        gameOverAlpha = 0f;
        gameOverScale = 0.75f;
        gameOverStartTime = System.currentTimeMillis();

        if (gameLoop != null) {
            gameLoop.stop();
        }

        // 🎵 Play Game Over sound
        playSound("/gameover.wav");

        gameOverTimer = new Timer(30, ev -> {
            if (gameOverAlpha < 1f) {
                gameOverAlpha = Math.min(1f, gameOverAlpha + 0.04f);
            }

            if (gameOverAlpha < 1f) {
                float target = 1.12f;
                gameOverScale += (target - gameOverScale) * 0.14f;
            } else {
                double t = (System.currentTimeMillis() - gameOverStartTime) / 350.0;
                gameOverScale = 1.0f + (float) (0.04 * Math.sin(t));
            }

            repaint();
        });
        gameOverTimer.setRepeats(true);
        gameOverTimer.start();
    }

    private void resetGameOver() {
        gameOver = false;
        if (gameOverTimer != null) {
            gameOverTimer.stop();
            gameOverTimer = null;
        }
        gameOverAlpha = 0f;
        gameOverScale = 1f;
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver) {
            ship.x = shipX;
            bulletArray.clear();
            alienArray.clear();
            resetGameOver();
            score = 0;
            alienColumns = 3;
            alienRows = 2;
            alienVelocityX = 1;
            createAliens();
            if (gameLoop != null) gameLoop.start();
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && ship.x - shipVelocityX >= 0) {
            ship.x -= shipVelocityX;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && ship.x + ship.width + shipVelocityX <= boardwidth) {
            ship.x += shipVelocityX;
        } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            Block bullet = new Block(ship.x + ship.width * 15 / 32, ship.y, bulletWidth, bulletHeight, null);
            bulletArray.add(bullet);
        }
    }
}
