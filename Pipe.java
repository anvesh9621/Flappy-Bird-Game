package flappybird;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Pipe {

    public int x, y, width, height;
    public boolean isTop;
    private int speed;

    private static BufferedImage topPipeImage;
    private static BufferedImage bottomPipeImage;

    static {
        try {
            topPipeImage = ImageIO.read(new File("assets/toppipe.png"));
            bottomPipeImage = ImageIO.read(new File("assets/bottompipe.png"));
        } catch (IOException e) {
            System.out.println("Error loading pipe images.");
        }
    }

    public Pipe(int x, int y, int width, int height, boolean isTop, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isTop = isTop;
        this.speed = speed;
    }

    public void update() {
        x -= speed;
    }

    public void draw(Graphics g) {
        if (isTop && topPipeImage != null) {
            g.drawImage(topPipeImage, x, y + height - topPipeImage.getHeight(), width, topPipeImage.getHeight(), null);
        } else if (!isTop && bottomPipeImage != null) {
            g.drawImage(bottomPipeImage, x, y, width, bottomPipeImage.getHeight(), null);
        } else {
            
            g.setColor(Color.GREEN.darker());
            g.fillRect(x, y, width, height);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
