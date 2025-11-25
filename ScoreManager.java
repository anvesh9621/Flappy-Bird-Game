package flappybird;

import java.io.*;

public class ScoreManager {
    private static final String FILE_NAME = "highscore.txt";

    public static int getHighScore() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            return Integer.parseInt(br.readLine());
        } catch (IOException | NumberFormatException e) {
            return 0;
        }
    }

    public static void saveHighScore(int score) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            bw.write(String.valueOf(score));
        } catch (IOException e) {
            System.out.println("Error saving high score.");
        }
    }
}
