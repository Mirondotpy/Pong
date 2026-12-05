/*
Author: Miron Attard
Date: 
Description: GamePanel class runs the main game loop.
        Child of JPanel because JPanel contains methods for drawing to the screen.
        Implements KeyListener interface to listen for keyboard input.
        Implements Runnable interface to use threading.
*/

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GamePanel extends JPanel implements Runnable, KeyListener{

    // Dimensions of window - fairly large with a 3:2 aspect ratio
    public static final int GAME_WIDTH = 1080;
    public static final int GAME_HEIGHT = 720;

    public Thread gameThread;
    public Image image;
    public Graphics graphics;
    public Ball ball;
    public Paddle paddle1, paddle2;
    public ScoreKeeper scoreKeeper;

    public GamePanel(){
        ball = new Ball(0, 0); //create the ball at 0, 0 - location will be reset later
        paddle1 = new Paddle(30, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 1, false);
        paddle2 = new Paddle(GAME_WIDTH - 30 - Paddle.PADDLE_WIDTH, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 2, false);
        scoreKeeper = new ScoreKeeper();

        // Initialise the velocity of the ball and serve to player 1
        ball.resetBall((int)(Math.random()*2+1));

        this.setFocusable(true); //make everything in this class appear on the screen
        this.addKeyListener(this); //start listening for keyboard input

        // Add the MousePressed method from the MouseAdapter - by doing this we can listen for mouse input. We do this differently from the KeyListener because MouseAdapter has SEVEN mandatory methods - we only need one of them, and we don't want to make 6 empty methods
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                // Nothing for now
            }
        });
        this.setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));

        //make this class run at the same time as other classes (without this each class would "pause" while another class runs). By using threading we can remove lag, and also allows us to do features like display timers in real time!
        gameThread = new Thread(this);
        gameThread.start();
    }

    // Paint is a method in java.awt library that we are overriding. It is a special method - it is called automatically in the background in order to update what appears in the window. You NEVER call paint() yourself
    public void paint(Graphics g){
        // We are using "double buffering" here - if we draw images directly onto the screen, it takes time and the human eye can actually notice flashes of lag as each pixel on the screen is drawn one at a time. Instead, we are going to draw images OFF the screen, then simply move the image on screen as needed. 
        image = createImage(GAME_WIDTH, GAME_HEIGHT); //draw off screen
        graphics = image.getGraphics();
        draw(graphics);//update the positions of everything on the screen 
        g.drawImage(image, 0, 0, this); //move the image on the screen

    }

    // Call the draw methods in each class to update positions as things move
    public void draw(Graphics g){
        ball.draw(g);
        paddle1.draw(g);
        paddle2.draw(g);
        scoreKeeper.draw(g);
    }

    //call the move methods in other classes to update positions
    //this method is constantly called from run(). By doing this, movements appear fluid and natural. If we take this out the movements appear sluggish and laggy
    public void move(){
        ball.move();
        paddle1.move(ball.y); // Passes the ball y position for AI mode
        paddle2.move(ball.y);
    }

    //handles all collision detection and responds accordingly
    public void checkCollision(){
        
        // Collision detection between ball and sides of screen
        if (ball.y < 0) {
            ball.y = 0;
            ball.yVelocity = -ball.yVelocity; // Invert y velocity to bounce
        }
        if (ball.y > GAME_HEIGHT - Ball.BALL_DIAMETER) {
            ball.y = GAME_HEIGHT-Ball.BALL_DIAMETER;
            ball.yVelocity = -ball.yVelocity;
        }
        if (ball.x <= 0) {
            scoreKeeper.incrementScore(2); // Increment player 2's score
            ball.resetBall(1); // Serve to player 1 since they just lost
        }
        if (ball.x + Ball.BALL_DIAMETER >= GAME_WIDTH) {
            scoreKeeper.incrementScore(1); // Increment player 1's score
            ball.resetBall(2); // Serve to player 2 since they just lost
        }

        // Collision detection between paddles and sides of screen
        // Iterates over both paddles since both have the same collision code
        for (Paddle paddle : new Paddle[] {paddle1, paddle2}) {
            if (paddle.y <= 0) {
                paddle.y = 0;
            }
            if (paddle.y >= GAME_HEIGHT - Paddle.PADDLE_HEIGHT) {
                paddle.y = GAME_HEIGHT-Paddle.PADDLE_HEIGHT;
            }

            // Collision detection between paddle and ball
            if (paddle.intersects(ball)) {
                ball.bounce(paddle);
            }
        }
    }

    //run() method is what makes the game continue running without end. It calls other methods to move objects,  check for collision, and update the screen
    public void run(){
        //the CPU runs our game code too quickly - we need to slow it down! The following lines of code "force" the computer to get stuck in a loop for short intervals between calling other methods to update the screen. 
        long lastTime = System.nanoTime();
        double amountOfTicks = 60;
        double ns = 1000000000/amountOfTicks;
        double delta = 0;
        long now;

        while(true){ //this is the infinite game loop
            now = System.nanoTime();
            delta = delta + (now-lastTime)/ns;
            lastTime = now;

            //only move objects around and update screen if enough time has passed
            if(delta >= 1){
                move();
                checkCollision();
                repaint();
                delta--;
            }
        }
    }

    //if a key is pressed, we'll send it over to the PlayerBall class for processing
    public void keyPressed(KeyEvent e){
        paddle1.keyPressed(e);
        paddle2.keyPressed(e);
    }

    //if a key is released, we'll send it over to the PlayerBall class for processing
    public void keyReleased(KeyEvent e){
        paddle1.keyReleased(e);
        paddle2.keyReleased(e);
    }

    //left empty because we don't need it; must be here because it is required to be overridded by the KeyListener interface
    public void keyTyped(KeyEvent e){

    }
}