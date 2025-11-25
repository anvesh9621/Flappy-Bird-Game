package flappybird;

import java.io.File;
import javax.sound.sampled.*;

public class SoundPlayer {
    public static void playSound(String fileName) {
        try {
            File soundFile = new File(fileName);
            if (!soundFile.exists()) {
                System.out.println("Sound file not found: " + fileName);
                return;
            }
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (Exception e) {
            System.out.println("Error playing sound: " + fileName + " - " + e.getMessage());
        }
    }
}
