/*
Author: Miron Attard
Date: 13 December 2026
Description: Ball class defines the ball that bounces between the paddles.
        Child of Rectangle to allow for easy drawing and collision detection.
*/

import java.awt.*;

public class Ball extends Rectangle {

    // Define ball motion and size parameters
    public static final int BALL_DIAMETER = 20;
    public static final double STARTING_VELOCITY = 5.0;
    public static final double HIT_MODIFIER = 0.2;

    // Ball motion
    public double yVelocity;
    public double xVelocity;
    
    private double xRemainder = 0; // Saves the fractional components of the ball's position
    private double yRemainder = 0; // Same as above

    // Constructor creates ball at given location with given dimensions
    public Ball(int x, int y){
        super(x, y, BALL_DIAMETER, BALL_DIAMETER);
    }

    //called whenever the movement of the ball changes in the y-direction (up/down)
    public void updateYVelocity(double newYV) {
        yVelocity = newYV;
    }

    //called whenever the movement of the ball changes in the x-direction (left/right)
    public void updateXVelocity(double newXV) {
        xVelocity = newXV;
    }

    // Called from both GamePanel class, updates the current location of the ball
    public void move() {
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
    public void draw(Graphics g) {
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
        
        // Start out with a random y velocity
        yVelocity = STARTING_VELOCITY * (Math.random() - 0.5);  
    }

    public void bounce(Paddle paddle) {
        xVelocity = -(xVelocity + HIT_MODIFIER*Math.signum(xVelocity)); // Invert x velocity and add a small amount
        yVelocity += paddle.yVelocity / 2.0; // Add half of paddle's y velocity to the ball

        // Don't let the y velocity get larger than twice the x velocity (equivalent to 60 degrees from horizontal)
        if (Math.abs(yVelocity) > 2*Math.abs(xVelocity)) {
            yVelocity = 2*Math.abs(xVelocity) * Math.signum(yVelocity); // Keep sign of y velocity but magnitude of twice x velocity
        }

        switch (paddle.getPlayerNum()) {
            case 1:
                x = paddle.x + Paddle.PADDLE_WIDTH;
                break;
            case 2:
                x = paddle.x - BALL_DIAMETER;
                break;
        }
    }
    
}