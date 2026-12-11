/*
Author: Miron Attard
Date:
Description: ScoreKeeper class keeps track of score/time and prints it to the screen, as well as the "net" in the middle.
*/

import java.awt.*;

public class ScoreKeeper {

    public String scoreMode;
    public static int winAmount = 10; // Default amount is 10
    
    private long startTime;
    private long elapsedNanos;
    private int score1 = 0, score2 = 0;

    public ScoreKeeper(String scoreMode) {
        startTime = System.nanoTime(); // Set the game start to the current time when the scoreKeeper is created
        this.scoreMode = scoreMode;
    }

    public void draw(Graphics g, boolean gameOver) {
        int fontSize = 48;
        String display;

        Font font = new Font("SansSerif", Font.BOLD, fontSize);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics(font);

        g.setColor(Color.white);

        // Draw a dashed line as the "net" if the game is running
        if (!gameOver) {
            for (int i = 0; i < GamePanel.GAME_HEIGHT; i+=20) {
                g.drawLine(GamePanel.GAME_WIDTH/2, i, GamePanel.GAME_WIDTH/2, i+10);
            }
        }
        
        if (scoreMode.equals("points")) {
            // Display scores on the appropriate size of the "net"
            display = String.valueOf(score1);
            g.drawString(display, GamePanel.GAME_WIDTH/2 - metrics.stringWidth(display) - fontSize, fontSize);

            display = String.valueOf(score2);
            g.drawString(display, GamePanel.GAME_WIDTH/2 + fontSize, fontSize);
        }
        else {
            // Display the time left, with minutes on the left and seconds on the right of the net
            elapsedNanos = System.nanoTime() - startTime;

            display = String.valueOf(minutesLeft(elapsedNanos, winAmount));
            g.drawString(display, GamePanel.GAME_WIDTH/2 - metrics.stringWidth(display) - fontSize, fontSize);

            display = String.valueOf(secondsLeft(elapsedNanos, winAmount));
            g.drawString(display, GamePanel.GAME_WIDTH/2 + fontSize, fontSize);
        }
        

        // Winner is 0 if game is running, otherwise is the number of the player who won
        if (gameOver) {
            if (score1 > score2) {
                display = String.valueOf("Player 1 Wins!");
            }
            else {
                display = String.valueOf("Player 2 Wins!");
            }
            g.drawString(display, (GamePanel.GAME_WIDTH - metrics.stringWidth(display))/2, GamePanel.GAME_HEIGHT/2 - 20);
        }
    }

    public boolean incrementScore(int player) {
        switch (player) {
            case 1:
                score1++;
                break;
            case 2:
                score2++;
                break;
        }

        return score1 >= winAmount || score2 >= winAmount;
    }

    public void updateWinAmount(int newAmt) {
        winAmount = newAmt;
    }

    private int minutesLeft(long elapsedNanos, int timeLimit) {
        int elapsedSeconds = (int)(elapsedNanos/1_000_000_000L);
        return elapsedSeconds;
    }

    private int secondsLeft(long elapsedNanos, int timeLimit) {
        return (int)elapsedNanos;
    }
}
