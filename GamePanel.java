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

public class GamePanel extends JPanel implements Runnable, KeyListener, ActionListener{

    // Dimensions of window - fairly large with a 3:2 aspect ratio
    public static final int GAME_WIDTH = 1080;
    public static final int GAME_HEIGHT = 720;

    public Thread gameThread;
    public Ball ball;
    public Paddle paddle1, paddle2;
    public ScoreKeeper scoreKeeper;
    public JButton startButton;

    public String gameState = "start";

    public GamePanel(){
        ball = new Ball(0, 0); // Create the ball at 0, 0
        ball.resetBall((int)(Math.random()*2+1)); // Set the ball's location to the centre, initialise its velocity, and serve to a random player

        paddle1 = new Paddle(30, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 1, false);
        paddle2 = new Paddle(GAME_WIDTH - 30 - Paddle.PADDLE_WIDTH, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 2, false);
        scoreKeeper = new ScoreKeeper();

        startButton = new JButton("START"); // Create the start button
        startButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 - 40, 200, 80);
        startButton.setFont(new Font("SansSerif", Font.BOLD, 48));
        startButton.setVisible(gameState.equals("start"));
        startButton.setBackground(Color.white);
        startButton.addActionListener(e -> {
            gameState = "play";
            startButton.setVisible(gameState.equals("start"));
        });
        this.add(startButton);

        this.setLayout(null); // Allow manual positioning
        this.setBackground(Color.black); // Black background
        this.setFocusable(true); // Make everything in this class appear on the screen
        this.addKeyListener(this); // Start listening for keyboard input

        // Add the MousePressed method from the MouseAdapter - by doing this we can listen for mouse input. We do this differently from the KeyListener because MouseAdapter has SEVEN mandatory methods - we only need one of them, and we don't want to make 6 empty methods
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                // Nothing for now
            }
        });
        this.setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));

        // Use threading to make the game run more smoothly - this class runs independantly of the others
        gameThread = new Thread(this);
        gameThread.start();
    }

    // paintComponenet is a built-in method and uses double buffering automatically
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        
        draw(g); // Draw all the objects on the screen after the screen is drawn

    }

    // Call the draw methods in each class to update positions as things move
    public void draw(Graphics g){
        switch (gameState) {
            case "start":
                
                break;

            case "play":
                ball.draw(g);
                paddle1.draw(g);
                paddle2.draw(g);
                scoreKeeper.draw(g);
                break;

            case "end":
                ball.draw(g);
                paddle1.draw(g);
                paddle2.draw(g);
                scoreKeeper.draw(g);
                break;

            default:
                break;
        }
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

    // Runs the game, called automatically by implementing Runnable
    public void run(){
        // These make sure that the frame rate is clamped at 60 fps
        long lastTime = System.nanoTime();
        double frameRate = 60;
        double ns = 1000000000/frameRate;
        double delta = 0;
        long now;

        while(true){ // Game loop
            now = System.nanoTime();
            delta = delta + (now-lastTime)/ns;
            lastTime = now;

            // Only move objects around and update screen if enough time has passed
            if(delta >= 1){
                switch (gameState) {
                    case "start":
                        
                        break;
                    
                    case "play":
                        move();
                        checkCollision();
                        break;
                    
                    case "end":

                        break;

                    default:
                        break;
                }

                // The screen always needs to be repainted every frame
                repaint();
                delta--;
            }
        }
    }

    // Key pressed event - sent over to both paddles
    public void keyPressed(KeyEvent e){
        paddle1.keyPressed(e);
        paddle2.keyPressed(e);
    }

    // Key released event - sent over to both paddles
    public void keyReleased(KeyEvent e){
        paddle1.keyReleased(e);
        paddle2.keyReleased(e);
    }

    // Key typed event is empty because it's required but unused
    public void keyTyped(KeyEvent e){}

    public void actionPerformed(ActionEvent e) {}
}