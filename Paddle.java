/*
Author: Miron Attard
Date:
Description: Paddle class defines the player-controlled paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;
import java.awt.event.*;

public class Paddle extends Rectangle{
    public double yVelocity;
    public static final double PADDLE_ACCELERATION = 2.0;
    public static final double DRAG = 0.9;
    public static final int PADDLE_WIDTH = 16;
    public static final int PADDLE_HEIGHT = 100;

    // Stores the status of the up and down controls
    public int[] movementKeys = {0,0};

    // Saves the fractional components of the paddle's position
    private double yRemainder = 0;

    // Keeps track of which player controls the paddle - 1 is on the left and 2 is on the right
    public int playerNum;

    //constructor creates ball at given location with given dimensions
    public Paddle(int x, int y, int playerNum){
        super(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
        this.playerNum = playerNum;
    }

    // Called from GamePanel when any keyboard input is detected
    // Updates the direction of the paddles based on user input - player 1 is controlled by W and S, player 2 is controlled by up and down
    public void keyPressed(KeyEvent e) {
        switch (playerNum) {
            case 1:
                if(e.getKeyChar() == 'w' || e.getKeyChar() == 'e') {
                    movementKeys[0] = 1;
                }
                if(e.getKeyChar() == 's' || e.getKeyChar() == 'd') {
                    movementKeys[1] = 1;
                }
                break;
        
            case 2:
                if(e.getKeyCode() == KeyEvent.VK_UP) {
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
                if(e.getKeyChar() == 'w' || e.getKeyChar() == 'e') {
                    movementKeys[0] = 0;
                }
                if(e.getKeyChar() == 's' || e.getKeyChar() == 'd') {
                    movementKeys[1] = 0;
                }
                break;
        
            case 2:
                if(e.getKeyCode() == KeyEvent.VK_UP) {
                    movementKeys[0] = 0;
                }
                if(e.getKeyCode() == KeyEvent.VK_DOWN) {
                    movementKeys[1] = 0;
                }
                break;
        }
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void updateVelocity(double deltaY){
        yVelocity += deltaY;
        yVelocity *= DRAG;
    }

    // Updates the current location of the ball
    public void move(){
        updateVelocity(PADDLE_ACCELERATION * (movementKeys[1] - movementKeys[0]));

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
