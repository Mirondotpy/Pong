/*
Author: Miron Attard
Date:
Description: Ball class defines the ball that bounces between the paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;

public class Ball extends Rectangle{

    public static final int BALL_DIAMETER = 20;
    public static final double STARTING_VELOCITY = 5.0;
    public static final double SPEED_SCALING = 0.05;

    public double yVelocity;
    public double xVelocity;
    public double ballSpeed = 5; //movement speed of ball
    
    private double xRemainder = 0; // Saves the fractional components of the ball's position
    private double yRemainder = 0; // Same as above

    // Constructor creates ball at given location with given dimensions
    public Ball(int x, int y){
        super(x, y, BALL_DIAMETER, BALL_DIAMETER);
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void updateYVelocity(double newYV){
        yVelocity = newYV;
    }

    //called whenever the movement of the ball changes in the x-direction (left/right)
    public void updateXVelocity(double newXV){
        xVelocity = newXV;
    }

    // Called from both GamePanel class, updates the current location of the ball
    public void move(){
        yRemainder += yVelocity;
        int yMovement = (int) yRemainder;
        y += yMovement;
        yRemainder -= yMovement;

        xRemainder += xVelocity;
        int xMovement = (int) xRemainder;
        x += xMovement;
        xRemainder -= xMovement;
    }

    // Called from the GamePanel class, draws the current location of the ball to the screen
    public void draw(Graphics g){
        g.setColor(Color.white);
        g.fillOval(x, y, BALL_DIAMETER, BALL_DIAMETER);
    }

    public void resetBall(int towards) {
        // Go to middle of screen
        x = (GamePanel.GAME_WIDTH - BALL_DIAMETER)/2;
        y = (GamePanel.GAME_HEIGHT - BALL_DIAMETER)/2;

        // Sets x velocity to a constant and towards the appropriate player
        switch (towards) {
            case 1:
                xVelocity = -STARTING_VELOCITY;
                break;
            case 2:
                xVelocity = STARTING_VELOCITY;
                break;
        }
        
        yVelocity = 0; // Start out at perfectly horizontal
        
    }

    public void bounce(double addedVelocity) {
        xVelocity = -xVelocity * (1.0 + SPEED_SCALING); // Invert x velocity and multiply by a small amount
        yVelocity += addedVelocity / 2.0; // Add half of paddle's y velocity to the ball
    }
    
}