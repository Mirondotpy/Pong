/*
Author: Miron Attard
Date:
Description: Paddle class defines the player-controlled paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;
import java.awt.event.*;

public class Paddle extends Rectangle{
    public int yVelocity;
    public int paddleSpeed = 5;
    public static final int PADDLE_WIDTH = 20;
    public static final int PADDLE_HEIGHT = 100;

    public static int[] wsKeys = {0,0};
    public static int[] upDownKeys = {0,0};

    //constructor creates ball at given location with given dimensions
    public Paddle(int x, int y){
        super(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
    }

    //called from GamePanel when any keyboard input is detected
    //updates the direction of the ball based on user input
    //if the keyboard input isn't any of the options (w,a,s,d), then nothing happens
    public void keyPressed(KeyEvent e) {
        if(e.getKeyChar() == 'w' || e.getKeyCode() == KeyEvent.VK_UP) {
            wsKeys[0] = 1;
        }
        if(e.getKeyChar() == 's' || e.getKeyCode() == KeyEvent.VK_DOWN) {
            wsKeys[1] = 1;
        }

        changeYDirection(paddleSpeed * (wsKeys[1] - wsKeys[0]));
        move();
    }

    //called from GamePanel when any key is released (no longer being pressed down)
    //Makes the ball stop moving in that direction
    public void keyReleased(KeyEvent e){
        if(e.getKeyChar() == 'w' || e.getKeyCode() == KeyEvent.VK_UP) {
            wsKeys[0] = 0;
        }
        if(e.getKeyChar() == 's' || e.getKeyCode() == KeyEvent.VK_DOWN) {
            wsKeys[1] = 0;
        }

        changeYDirection(paddleSpeed * (wsKeys[1] - wsKeys[0]));
        move();
    }

    //called from GamePanel whenever a mouse click is detected
    //changes the current location of the ball to be wherever the mouse is located on the screen
    public void mousePressed(MouseEvent e){
        //x = e.getX();
        //y = e.getY();
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void changeYDirection(int yDirection){
        yVelocity = yDirection;
    }

    //called frequently from both PlayerBall class and GamePanel class
    //updates the current location of the ball
    public void move(){
        y += yVelocity;
    }

    //called frequently from the GamePanel class
    //draws the current location of the ball to the screen
    public void draw(Graphics g){
        g.setColor(Color.black);
        g.fillRect(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
    }
}
