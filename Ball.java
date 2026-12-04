/*
Author: Miron Attard
Date:
Description: Ball class defines the ball that bounces between the paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;

public class Ball extends Rectangle{

    public static final int BALL_DIAMETER = 20; //size of ball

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
        x = GamePanel.GAME_WIDTH/2;
        y = GamePanel.GAME_HEIGHT/2;

        // Sets total velocity to a constant and calculates components using trig
        double totalVelocity = 7;
        double angle = Math.PI * (Math.random()/2.0 - 0.25); // Random range from -pi/4 to pi/4

        switch (towards) {
            case 1:
                xVelocity = - totalVelocity * Math.cos(angle);
                break;
            case 2:
                xVelocity = totalVelocity * Math.cos(angle);
                break;
        }
        yVelocity = totalVelocity * Math.sin(angle);
        
    }
    
}