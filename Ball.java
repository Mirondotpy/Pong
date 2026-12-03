/*
Author: Miron Attard
Date:
Description: Ball class defines the ball that bounces between the paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;
import java.awt.event.*;

public class Ball extends Rectangle{

    public int yVelocity;
    public int xVelocity;
    public int ballSpeed = 5; //movement speed of ball
    public static final int BALL_DIAMETER = 20; //size of ball

    //constructor creates ball at given location with given dimensions
    public Ball(int x, int y){
        super(x, y, BALL_DIAMETER, BALL_DIAMETER);
    }

    //called from GamePanel when any keyboard input is detected
    //updates the direction of the ball based on user input
    //if the keyboard input isn't any of the options (d, a, w, s), then nothing happens
    public void keyPressed(KeyEvent e){
        if(e.getKeyChar() == 'd'){
            setXDirection(ballSpeed);
            move();
        }

        if(e.getKeyChar() == 'a'){
            setXDirection(ballSpeed*-1);
            move();
        }

        if(e.getKeyChar() == 'w'){
            setYDirection(ballSpeed*-1);
            move();
        }

        if(e.getKeyChar() == 's'){
            setYDirection(ballSpeed);
            move();
        }
    }

    //called from GamePanel when any key is released (no longer being pressed down)
    //Makes the ball stop moving in that direction
    public void keyReleased(KeyEvent e){
        if(e.getKeyChar() == 'd'){
            setXDirection(0);
            move();
        }

        if(e.getKeyChar() == 'a'){
            setXDirection(0);
            move();
        }

        if(e.getKeyChar() == 'w'){
            setYDirection(0);
            move();
        }

        if(e.getKeyChar() == 's'){
            setYDirection(0);
            move();
        }
    }

    //called from GamePanel whenever a mouse click is detected
    //changes the current location of the ball to be wherever the mouse is located on the screen
    public void mousePressed(MouseEvent e){
        x = e.getX();
        y = e.getY();
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void setYDirection(int yDirection){
        yVelocity = yDirection;
    }

    //called whenever the movement of the ball changes in the x-direction (left/right)
    public void setXDirection(int xDirection){
        xVelocity = xDirection;
    }

    //called frequently from both PlayerBall class and GamePanel class
    //updates the current location of the ball
    public void move(){
        y = y + yVelocity;
        x = x + xVelocity;
    }

    //called frequently from the GamePanel class
    //draws the current location of the ball to the screen
    public void draw(Graphics g){
        g.setColor(Color.black);
        g.fillOval(x, y, BALL_DIAMETER, BALL_DIAMETER);
    }
    
}