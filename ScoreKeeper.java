/*
Author: Miron Attard
Date:
Description: ScoreKeeper class keeps track of score/time and prints it to the screen, as well as the "net" in the middle.
*/

import java.awt.*;

public class ScoreKeeper {

    public String scoreMode;
    public static final int STARTING_WIN_AMOUNT = 10;
    public static int winAmount = STARTING_WIN_AMOUNT;
    
    private long startTime;
    private long elapsedNanos;
    private int score1 = 0, score2 = 0;

    public ScoreKeeper(String scoreMode) {
        startTime = System.nanoTime(); // Set the game start to the current time when the scoreKeeper is created
        this.scoreMode = scoreMode;
    }

    // Draws elements relevant to scoring, and returns whether the game should end
    public boolean draw(Graphics g, boolean gameOver) {
        int fontSize = 48;
        String display;

        Font font = new Font("SansSerif", Font.BOLD, fontSize);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics(font);

        g.setColor(Color.white);

        // Display scores on the appropriate size of the "net"
        display = String.valueOf(score1);
        g.drawString(display, GamePanel.GAME_WIDTH/2 - metrics.stringWidth(display) - fontSize, fontSize);

        display = String.valueOf(score2);
        g.drawString(display, GamePanel.GAME_WIDTH/2 + fontSize, fontSize);

        // Draw some additional elements based on if the game is over or not
        if (gameOver) {

            // Display who won when the game is over
            if (score1 > score2) {
                display = String.valueOf("Player 1 Wins!");
            }
            else if (score2 > score1) {
                display = String.valueOf("Player 2 Wins!");
            }
            else {
                display = "It's a tie!";
            }
            g.drawString(display, (GamePanel.GAME_WIDTH - metrics.stringWidth(display))/2, GamePanel.GAME_HEIGHT/2 - 20);
        
        }

        else { // Game is running

            // Draw a dashed line as the "net"
            for (int i = 0; i < GamePanel.GAME_HEIGHT; i+=20) {
                g.drawLine(GamePanel.GAME_WIDTH/2, i, GamePanel.GAME_WIDTH/2, i+10);
            }

            // If the scoring mode is time, show the time left below the scores
            if (scoreMode.equals(GamePanel.TIME_MODE)) {
                // Display the time left, with minutes on the left and seconds on the right of the net
                elapsedNanos = System.nanoTime() - startTime;
    
                int mins = minutesLeft(elapsedNanos, winAmount);
                int secs = secondsLeft(elapsedNanos, winAmount);

                display = String.valueOf(mins);
                g.drawString(display, GamePanel.GAME_WIDTH/2 - metrics.stringWidth(display) - 10, fontSize + 60);
    
                display = String.format("%02d", secs); // This format tag pads the number with zeros so that it's 2 digits long
                g.drawString(display, GamePanel.GAME_WIDTH/2 + 10, fontSize + 60);

                return (mins == 0 && secs == 0); // Return true if the time is up
            }
        }

        // All other cases do not result in the game ending
        return false;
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
        int elapsedMinutes = (int)Math.ceil((elapsedNanos/1_000_000_000L)/60.0); // How many minutes have passed (rounded up using ceiling function)

        return (timeLimit - elapsedMinutes); // Return the difference of time limit and elapsed minutes
    }

    private int secondsLeft(long elapsedNanos, int timeLimit) {

        int elapsedSeconds = (int)(elapsedNanos/1_000_000_000L); // How many seconds have elapsed since the start of the game
        int limitSeconds = timeLimit*60; // How many seconds the game should last

        return (limitSeconds - elapsedSeconds) % 60; // Return the difference, mod 60
    }
}
