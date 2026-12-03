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
    public double paddleSpeed = 5;
    public static final int PADDLE_WIDTH = 20;
    public static final int PADDLE_HEIGHT = 100;

    public int[] movementKeys = {0,0};

    // These save the fractional components of the paddle's position
    private double yRemainder;

    // Keeps track of which player controls the paddle - 1 is on the left and 2 is on the right
    private int playerNum;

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
                if(e.getKeyChar() == 'w') {
                    movementKeys[0] = 1;
                }
                if(e.getKeyChar() == 's') {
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

            default:
                break;
        }

        changeYDirection(paddleSpeed * (movementKeys[1] - movementKeys[0]));
        move();
    }

    //called from GamePanel when any key is released (no longer being pressed down)
    //Makes the ball stop moving in that direction
    public void keyReleased(KeyEvent e){
        switch (playerNum) {
            case 1:
                if(e.getKeyChar() == 'w') {
                    movementKeys[0] = 0;
                }
                if(e.getKeyChar() == 's') {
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

            default:
                break;
        }

        changeYDirection(paddleSpeed * (movementKeys[1] - movementKeys[0]));
        move();
    }

    //called from GamePanel whenever a mouse click is detected
    //changes the current location of the ball to be wherever the mouse is located on the screen
    public void mousePressed(MouseEvent e){
        //x = e.getX();
        //y = e.getY();
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void changeYDirection(double yDirection){
        yVelocity = yDirection;
    }

    // Updates the current location of the ball
    public void move(){
        yRemainder += yVelocity;
        int yMovement = (int) yRemainder;
        y += yMovement;
        yRemainder -= yMovement;
    }

    // Draws the current location of the ball to the screen
    public void draw(Graphics g){
        g.setColor(Color.black);
        g.fillRect(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
    }
}
