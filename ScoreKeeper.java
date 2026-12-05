/*
Author: Miron Attard
Date:
Description: ScoreKeeper class keeps track of score and prints it to the screen, as well as the "net" in the middle.
*/

import java.awt.*;

public class ScoreKeeper {
    public static final int WIN_AMOUNT = 15;

    private int score1 = 0, score2 = 0;

    public ScoreKeeper() {} // Nothing needed in constructor

    public void draw(Graphics g) {
        int fontSize = 48;
        String display;

        Font font = new Font("SansSerif", Font.BOLD, fontSize);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics(font);

        g.setColor(Color.white);

        // Draw a dashed line as the "net"
        for (int i = 0; i < GamePanel.GAME_HEIGHT; i+=20) {
            g.drawLine(GamePanel.GAME_WIDTH/2, i, GamePanel.GAME_WIDTH/2, i+10);
        }
        
        // Display scores on the appropriate size of the "net"
        display = String.valueOf(score1);
        g.drawString(display, GamePanel.GAME_WIDTH/2 - metrics.stringWidth(display) - fontSize, fontSize); // I'm multiplying the string's width by 2 to account for the origin being at the left

        display = String.valueOf(score2);
        g.drawString(display, GamePanel.GAME_WIDTH/2 + fontSize, fontSize);
    }

    public void incrementScore(int player) {
        switch (player) {
            case 1:
                score1++;
                break;
            case 2:
                score2++;
                break;
        }

        if (score1 > WIN_AMOUNT) {
            // Player 1 wins
        }
        else if (score2 > WIN_AMOUNT) {
            // Player 2 wins
        }
    }
}
