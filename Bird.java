package flappybird;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Bird {
    public int x, y;
    public int dy = 0;
    private final int gravity = 1;
    private final int jumpStrength = 12;
    private BufferedImage image;

    public Bird(int x, int y, String skin) {
        this.x = x;
        this.y = y;

        try {
            image = ImageIO.read(new File("assets/" + skin));
        } catch (IOException e) {
            System.out.println("Bird image not found.");
        }
    }

    public void update() {
        dy += gravity;
        y += dy;
    }

    public void jump() {
        dy = -jumpStrength;
    }

    public void draw(Graphics g) {
        g.drawImage(image, x, y, 40, 40, null);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 40, 40);
    }
}
