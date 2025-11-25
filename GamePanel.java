package flappybird;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    public static final int WIDTH = 400, HEIGHT = 600;

    private Timer timer;
    private Bird bird;
    private ArrayList<Pipe> pipes;
    private int score = 0;

    private BufferedImage backgroundImage, groundImage;
    private int groundX = 0;
    private boolean isPaused = false;
    private Point mousePoint = new Point(0, 0);

    private enum GameState { MENU, SKIN_SELECT, PLAYING, PAUSED, GAME_OVER }
    private GameState gameState = GameState.MENU;

    private String[] birdSkins = {"bird1.png","bird2.png","bird3.png"};
    private int selectedSkin = 0;

    private final Rectangle startButton = new Rectangle(125,250,150,50);
    private final Rectangle skinButton = new Rectangle(125,320,150,50);
    private final Rectangle resumeButton = new Rectangle(125,240,150,50);
    private final Rectangle restartButton = new Rectangle(125,310,150,50);
    private final Rectangle exitButton = new Rectangle(125,380,150,50);
    private final Rectangle backButton = new Rectangle(125,500,150,40);
    private final Rectangle leftArrow = new Rectangle(50,300,50,50);
    private final Rectangle rightArrow = new Rectangle(300,300,50,50);

    public GamePanel() {
        super(true);  
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        try {
            backgroundImage = ImageIO.read(new File("assets/background.png"));
            
        } catch (IOException e) {
            System.out.println("Error loading images: " + e.getMessage());
        }

        bird = new Bird(100, HEIGHT/2, birdSkins[selectedSkin]);
        pipes = new ArrayList<>();
        generatePipe();

        timer = new Timer(20, this);
    }

    private void generatePipe() {
        int gap = 150, pw = 60;
        int th = 50 + (int)(Math.random()*200);
        pipes.add(new Pipe(WIDTH,0,pw,th,true,4));
        pipes.add(new Pipe(WIDTH,th+gap,pw,HEIGHT-th-gap-100,false,4));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage,0,0,WIDTH,HEIGHT,null);
        g.drawImage(groundImage,groundX,HEIGHT-100,WIDTH,100,null);
        g.drawImage(groundImage,groundX+WIDTH,HEIGHT-100,WIDTH,100,null);

        switch (gameState) {
            case MENU: drawMenu(g); break;
            case SKIN_SELECT: drawSkinSelect(g); break;
            case PLAYING: drawGame(g); break;
            case PAUSED: drawGame(g); drawPausePopup(g); break;
            case GAME_OVER: drawGame(g); drawGameOverPopup(g); break;
        }
    }

    private void drawMenu(Graphics g) {
        drawTitle(g,"FLAPPY BIRD",90,150);
        drawButton(g,startButton,"Start Game");
        drawButton(g,skinButton,"Choose Skin");
    }

    private void drawSkinSelect(Graphics g) {
        drawTitle(g,"Choose Your Bird",80,100);
        bird.draw(g);
        drawArrow(g,leftArrow,"<");
        drawArrow(g,rightArrow,">");
        drawButton(g,backButton,"Back");
    }

    private void drawGame(Graphics g) {
        for (Pipe p : pipes) p.draw(g);
        bird.draw(g);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial",Font.BOLD,24));
        g.drawString("Score: "+score,10,30);
        int high = ScoreManager.getHighScore();
        g.setFont(new Font("Arial",Font.PLAIN,16));
        g.setColor(Color.YELLOW);
        g.drawString("High Score: "+high,10,60);
    }

    private void drawPausePopup(Graphics g) {
        drawPopup(g,"Paused");
        drawButton(g,resumeButton,"Resume");
        drawButton(g,restartButton,"Restart");
        drawButton(g,exitButton,"Exit to Menu");
    }

    private void drawGameOverPopup(Graphics g) {
        drawPopup(g,"Game Over!");
        drawButton(g,restartButton,"Restart");
        drawButton(g,exitButton,"Exit to Menu");
    }

    private void drawPopup(Graphics g, String title) {
        Graphics2D g2 = (Graphics2D)g;
        g2.setColor(new Color(0,0,0,180));
        g2.fillRect(50,150,300,300);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial",Font.BOLD,32));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(title);
        g2.drawString(title,(WIDTH-tw)/2,200);
    }

    private void drawTitle(Graphics g, String text, int x, int y) {
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial",Font.BOLD,36));
        g.drawString(text,x,y);
    }

    private void drawButton(Graphics g, Rectangle r, String text) {
        Graphics2D g2 = (Graphics2D)g;
        boolean hover = r.contains(mousePoint);
        Color c1 = hover ? new Color(255,204,0) : new Color(255,153,51);
        Color c2 = hover ? new Color(255,102,0) : new Color(255,51,51);
        g2.setPaint(new GradientPaint(r.x, r.y, c1, r.x, r.y + r.height, c2));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g2.setFont(new Font("Arial",Font.BOLD,18));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(text), th = fm.getAscent();
        int tx = r.x + (r.width - tw)/2;
        int ty = r.y + (r.height + th)/2 - 4;
        g2.setColor(Color.BLACK);
        g2.drawString(text, tx, ty);
    }

    private void drawArrow(Graphics g, Rectangle r, String s) {
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial",Font.BOLD,28));
        g.drawString(s,r.x+15,r.y+35);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState != GameState.PLAYING || isPaused) return;

        bird.update();
        for (Pipe p : pipes) p.update();

        if (pipes.get(0).x + pipes.get(0).width < 0) {
            pipes.remove(0); pipes.remove(0); generatePipe();
            score++;
            SoundPlayer.playSound("point.wav");
        }

        for (Pipe p : pipes) {
            if (p.getBounds().intersects(bird.getBounds())) {
                SoundPlayer.playSound("crash.wav");
                gameState = GameState.GAME_OVER;
                timer.stop();
                checkHighScore();
            }
        }

        if (bird.y > HEIGHT-100 || bird.y < 0) {
            SoundPlayer.playSound("crash.wav");
            gameState = GameState.GAME_OVER;
            timer.stop();
            checkHighScore();
        }

        groundX -= 2;
        if (groundX <= -WIDTH) groundX = 0;

        repaint();
    }

    private void checkHighScore() {
        if (score > ScoreManager.getHighScore()) {
            ScoreManager.saveHighScore(score);
        }
    }

    private void restartGame() {
        bird = new Bird(100, HEIGHT/2, birdSkins[selectedSkin]);
        pipes.clear(); generatePipe(); score = 0;
        gameState = GameState.PLAYING; isPaused = false;
        timer.start();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameState == GameState.PLAYING) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                bird.jump(); SoundPlayer.playSound("jump.wav");
            } else if (e.getKeyCode() == KeyEvent.VK_P) {
                isPaused = true;
                gameState = GameState.PAUSED;
                repaint(); 
            }
        } else if (gameState == GameState.GAME_OVER && e.getKeyCode() == KeyEvent.VK_SPACE) {
            restartGame();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX(), my = e.getY();
        switch (gameState) {
            case MENU:
                if (startButton.contains(mx, my)) restartGame();
                else if (skinButton.contains(mx, my)) {
                    gameState = GameState.SKIN_SELECT; repaint();
                }
                break;
            case SKIN_SELECT:
                if (leftArrow.contains(mx, my)) {
                    selectedSkin = (selectedSkin - 1 + birdSkins.length) % birdSkins.length;
                    bird = new Bird(100, HEIGHT/2, birdSkins[selectedSkin]);
                    repaint();
                } else if (rightArrow.contains(mx, my)) {
                    selectedSkin = (selectedSkin + 1) % birdSkins.length;
                    bird = new Bird(100, HEIGHT/2, birdSkins[selectedSkin]);
                    repaint();
                } else if (backButton.contains(mx, my)) {
                    gameState = GameState.MENU; repaint();
                }
                break;
            case PAUSED:
                if (resumeButton.contains(mx, my)) {
                    isPaused = false; gameState = GameState.PLAYING;
                } else if (restartButton.contains(mx, my)) {
                    restartGame();
                } else if (exitButton.contains(mx, my)) {
                    gameState = GameState.MENU; repaint();
                }
                break;
            case GAME_OVER:
                if (restartButton.contains(mx, my)) {
                    restartGame();
                } else if (exitButton.contains(mx, my)) {
                    gameState = GameState.MENU; repaint();
                }
                break;
        }
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {}
    @Override
    public void mouseMoved(MouseEvent e) {
        mousePoint = e.getPoint();
        repaint();
    }
}
