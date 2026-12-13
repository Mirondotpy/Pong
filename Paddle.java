/*
Author: Miron Attard
Date: 13 December 2026
Description: Paddle class defines the player-controlled paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;
import java.awt.event.*;

public class Paddle extends Rectangle {

    // Define paddle motion and size paramesters
    public static final double PADDLE_ACCELERATION = 2.0;
    public static final double DRAG = 0.9;
    public static final int PADDLE_WIDTH = 16;
    public static final int PADDLE_HEIGHT = 100;

    // Stores the status of the up and down controls
    private int[] movementKeys = {0,0};

    public double yVelocity;
    // Saves the fractional components of the paddle's position
    private double yRemainder = 0;
    
    private int playerNum; // Keeps track of which player controls the paddle - 1 is on the left and 2 is on the right
    private boolean computerControlled;

    //constructor creates ball at given location with given dimensions
    public Paddle(int x, int y, int playerNum, boolean computerControlled){
        super(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
        this.playerNum = playerNum;
        this.computerControlled = computerControlled;
    }

    // Called from GamePanel when any keyboard input is detected
    // Updates the direction of the paddles based on user input - player 1 is controlled by W and S, player 2 is controlled by up and down
    public void keyPressed(KeyEvent e) {
        switch (playerNum) {
            // Player 1 is controlled with W and S
            case 1:
                if(e.getKeyCode() == KeyEvent.VK_W) { // Using key event constants ignores case
                    movementKeys[0] = 1;
                }
                if(e.getKeyCode() == KeyEvent.VK_S) {
                    movementKeys[1] = 1;
                }
                break;
        
            // Player 2 is controlled with up and down
            case 2:
                if(e.getKeyCode() == KeyEvent.VK_UP) { // Key event constants are required for non-printing keys
                    movementKeys[0] = 1;
                }
                if(e.getKeyCode() == KeyEvent.VK_DOWN) {
                    movementKeys[1] = 1;
                }
                break;
        }
    }

    // Called from GamePanel when any key is released (no longer being pressed down)
    // Sets the corresponding directions to 0 in the movementKeys array
    public void keyReleased(KeyEvent e){
        switch (playerNum) {
            case 1:
                if(e.getKeyCode() == KeyEvent.VK_W) { // Using key event constants ignores case
                    movementKeys[0] = 0;
                }
                if(e.getKeyCode() == KeyEvent.VK_S) {
                    movementKeys[1] = 0;
                }
                break;
        
            case 2:
                if(e.getKeyCode() == KeyEvent.VK_UP) { // Key event constants are required for non-printing keys
                    movementKeys[0] = 0;
                }
                if(e.getKeyCode() == KeyEvent.VK_DOWN) {
                    movementKeys[1] = 0;
                }
                break;
        }
    }

    // Called whenever the movement of the ball changes in the y-direction (up/down)
    public void updateVelocity(double deltaY){
        yVelocity += deltaY;
        yVelocity *= DRAG;
    }

    // Returns the private player number
    public int getPlayerNum() {
        return playerNum;
    }

    // Sets the bot status of the paddle, called at the start of the game from GamePanel
    public void setBot(boolean computer) {
        computerControlled = computer;
    }

    // Updates the current location of the ball
    public void move(double ballY){
        if (computerControlled) {
            // Accelerate based on whether the ball is above or below if computer-controlled
            updateVelocity(PADDLE_ACCELERATION  * ((ballY + Ball.BALL_DIAMETER/2 > y + PADDLE_HEIGHT/2 ? 1 : 0) - (ballY + Ball.BALL_DIAMETER/2 < y + PADDLE_HEIGHT/2 ? 1 : 0)));
        } else {
            // Accelerate based on movement keys if player-controlled
            updateVelocity(PADDLE_ACCELERATION * (movementKeys[1] - movementKeys[0]));
        }

        // Keeps track of fractional position but moves a whole number of pixels
        yRemainder += yVelocity;
        int yMovement = (int) yRemainder;
        y += yMovement;
        yRemainder -= yMovement;
    }

    // Draws the current location of the ball to the screen
    public void draw(Graphics g){
        g.setColor(Color.white);
        g.fillRect(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
    }
}