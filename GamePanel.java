/*
Author: Miron Attard
Date: 
Description: GamePanel class runs the main game loop and controls the UI.
        Child of JPanel because JPanel contains methods for drawing to the screen.
        Implements KeyListener interface to listen for keyboard input.
        Implements Runnable interface to use threading.
*/

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GamePanel extends JPanel implements Runnable, KeyListener, ActionListener {

    // Dimensions of window - fairly large with a 3:2 aspect ratio
    public static final int GAME_WIDTH = 1080;
    public static final int GAME_HEIGHT = 720;

    // Game elements
    public Thread gameThread;
    public Ball ball;
    public Paddle paddle1, paddle2;
    public ScoreKeeper scoreKeeper;
    
    // UI elements
    public JButton startButton;
    public JButton modeButton;
    public JButton homeButton;
    public JButton playAgainButton;
    public JButton scoringButton;
    public JTextField winConditionField;

    public String gameState = "start"; // Game state: "start" in menu, "play" while running, "end" when someone wins
    public boolean player2Computer = true; // Controls whether player 2 is computer or player-controlled
    public String scoreMode = "points"; // Controls whether the end of the game is decided by time or points

    public GamePanel(){
        resetGame(); // Set the game to the starting state

        initialiseButtons(); // Create the UI

        this.setLayout(null); // Allow manual positioning of objects on screen
        this.setBackground(Color.black); // Black background
        this.setFocusable(true); // Make everything in this class appear on the screen
        this.addKeyListener(this); // Start listening for keyboard input

        this.setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));

        // Move focus to the window when the mouse is pressed in blank areas
        // I'm making the mouse listener here to avoid making many empty overridden methods
        this.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                requestFocusInWindow();
            }
        });

        // Use threading to make the game run more smoothly - this class runs independantly of the others
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void initialiseButtons() {
        startButton = new JButton("START");
        modeButton = new JButton("Singleplayer");
        homeButton = new JButton("Home");
        playAgainButton = new JButton("Play Again");
        scoringButton = new JButton("Scoring: First to");
        winConditionField = new JTextField("10");
        
        // Loop over all the buttons to implement common features without reusing code
        for (JButton button : new JButton[] {startButton, modeButton, homeButton, playAgainButton, scoringButton}) {
            button.setFocusPainted(false); // Remove the click border
            button.setBackground(Color.white);
            button.setFont(new Font("SansSerif", Font.BOLD, 32));
            
            this.add(button); // Add the button to the JPanel
        }

        // Add the win condition text field to the screen
        winConditionField.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 230, 120, 40);
        winConditionField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        
        // Create a timer which sets the text field background to white after 200 ms
        Timer flashTimer = new Timer(200, e -> winConditionField.setBackground(Color.white));

        winConditionField.addActionListener(e -> {
            // Set the score amount to whatever is in the text field
            try {
                int newWinAmt = Integer.parseInt(winConditionField.getText());

                if (newWinAmt <= 0) { // Minute or point amounts less than 0 aren't accepted
                    // Keep current win amount when input is invalid, and reset the input field
                    winConditionField.setText("");
                    winConditionField.setBackground(Color.red.darker()); // Flash background red
                } else {
                    scoreKeeper.updateWinAmount(newWinAmt);
                    winConditionField.setBackground(Color.green.darker()); // Flash background green
                }

            } catch (NumberFormatException exception) {
                // Keep the current win amount when input is invalid, and reset the input field
                winConditionField.setText("");
                winConditionField.setBackground(Color.red.darker()); // Flash background red
            }

            flashTimer.restart(); // Activate the flash timer to clear the background colour

            this.requestFocusInWindow(); // Lose focus on the text field by moving focus to the panel
        });
        this.add(winConditionField);

        // Start button starts the game
        startButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 - 80, 240, 80);
        startButton.addActionListener(e -> { // I'm using a lambda function to implement simple events
            gameState = "play";
            resetGame();
        });

        // Mode button switches between single and multiplayer
        modeButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 40, 240, 80);
        modeButton.addActionListener(e -> {
            // Toggles player 2 from player to computer and updates the button's text accordingly
            player2Computer = !player2Computer;
            if (player2Computer) {
                modeButton.setText("Singleplayer");
            }
            else {
                modeButton.setText("Multiplayer");
            }
        });

        // Home button goes back to menu
        homeButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 120, 240, 80);
        homeButton.addActionListener(e -> {
            gameState = "start";
        });

        // Play again button starts the game again
        playAgainButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 20, 240, 80);
        playAgainButton.addActionListener(e -> {
            gameState = "play";
            resetGame();
        });

        // Scoring button changes scoring mode
        scoringButton.setBounds(GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 160, 240, 60);
        scoringButton.setFont(new Font("SansSerif", Font.BOLD, 22));
        scoringButton.addActionListener(e -> {
            if (scoreMode.equals("points")) {
                scoreMode = "time";
                scoringButton.setText("Scoring: End after");
            } else {
                scoreMode = "points";
                scoringButton.setText("Scoring: First to");
            }
        });
    }

    // paintComponent is a built-in method and uses double buffering automatically
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        
        draw(g); // Draw all the objects on the screen after the screen is drawn

    }

    // Controls when each button is visible, called from draw
    public void setButtonVisibility() {
        // Menu buttons become visible only when game state is start
        for (JButton button : new JButton[] {startButton, modeButton, scoringButton}) {
            button.setVisible(gameState.equals("start"));
        }
        winConditionField.setVisible(gameState.equals("start"));

        // Play again and home buttons become visible at the end of a game
        for (JButton button : new JButton[] {homeButton, playAgainButton}) {
            button.setVisible(gameState.equals("end"));
        }
    }

    // Call the draw methods in each class to update positions as things move
    public void draw(Graphics g) {
        Font font;
        FontMetrics metrics;

        switch (gameState) {
            case "start":
                // Draw the word Pong in large font at the top
                font = new Font("SansSerif", Font.BOLD, 120);
                metrics = g.getFontMetrics(font);
                g.setFont(font);
                g.setColor(Color.white);
                g.drawString("Pong", (GAME_WIDTH - metrics.stringWidth("Pong"))/2, 120);

                // Put the correct unit based on scoring method in smaller font
                font = new Font("SansSerif", Font.BOLD, 24);
                metrics = g.getFontMetrics(font);
                g.setFont(font);
                
                if (scoreMode.equals("points")) {
                    g.drawString("Points", GAME_WIDTH/2 + 10, GAME_HEIGHT/2 + 260);
                }
                else {
                    g.drawString("Minutes", GAME_WIDTH/2 + 10, GAME_HEIGHT/2 + 260);
                }

                // Explain controls
                g.drawString("Player 1:", GAME_WIDTH/2 - 400, GAME_HEIGHT/2);
                g.drawString("W and S", GAME_WIDTH/2 - 400, GAME_HEIGHT/2 + 35);

                g.drawString("Player 2:", GAME_WIDTH/2 + 300, GAME_HEIGHT/2);
                if (player2Computer) {
                    g.drawString("Computer", GAME_WIDTH/2 + 295, GAME_HEIGHT/2 + 35);
                } else {
                    g.drawString("Up and Down", GAME_WIDTH/2 + 275, GAME_HEIGHT/2 + 35);
                }

                if (winConditionField.isFocusOwner()) { // Only show the enter reminder when the text field is in focus
                    font = new Font("SansSerif", Font.PLAIN, 20);
                    g.setFont(font);
                    g.drawString("[Press Enter to set value]", GAME_WIDTH/2 - 120, GAME_HEIGHT/2 + 300);
                }
                
                break;

            case "play":
                // Draw the game objects
                ball.draw(g);
                paddle1.draw(g);
                paddle2.draw(g);
                // Increment the score and check whether the game ends
                if (scoreKeeper.draw(g, false)) {
                    // If the time is up, the game will end
                    gameState = "end";
                }
                break;

            case "end":
                // Draw the game objects
                ball.draw(g);
                paddle1.draw(g);
                paddle2.draw(g);
                scoreKeeper.draw(g, true); // Game over is set to true
                break;

            default:
                break;
        }

        // Shows buttons based on game state
        setButtonVisibility();
    }

    // Called every frame from run(), moves the paddles and ball
    public void move(){
        ball.move();
        paddle1.move(ball.y); // Passes the ball y position for use by the bot
        paddle2.move(ball.y);
    }

    public void resetGame() {
        ball = new Ball(0, 0); // Create the ball at 0, 0
        ball.resetBall((int)(Math.random()*2+1)); // Set the ball's location to the centre, initialise its velocity, and serve to a random player

        paddle1 = new Paddle(30, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 1, false);
        paddle2 = new Paddle(GAME_WIDTH - 30 - Paddle.PADDLE_WIDTH, (GAME_HEIGHT - Paddle.PADDLE_HEIGHT)/2, 2, player2Computer);
        scoreKeeper = new ScoreKeeper(scoreMode);
    }

    //handles all collision detection and responds accordingly
    public void checkCollision(){
        
        // Collision detection between ball and top edges of screen
        if (ball.y < 0) {
            ball.y = 0;
            ball.yVelocity = -ball.yVelocity; // Invert y velocity to bounce
        }
        if (ball.y > GAME_HEIGHT - Ball.BALL_DIAMETER) {
            ball.y = GAME_HEIGHT-Ball.BALL_DIAMETER;
            ball.yVelocity = -ball.yVelocity;
        }

        // Collision detection between ball and sides of screen
        if (ball.x <= 0) {
            // Increment score and check whether player 2 won the game (if scoring mode is points)
            if (scoreKeeper.incrementScore(2) && scoreMode.equals("points")) {
                gameState = "end"; // End the game since player 2 won
            }
            else {
                ball.resetBall(1); // Serve to player 1 since they lost the rally
            }
        }
        if (ball.x + Ball.BALL_DIAMETER >= GAME_WIDTH) {
            // Increment score and check whether player 1 won the game (if scoring mode is points)
            if (scoreKeeper.incrementScore(1) && scoreMode.equals("points")) {
                gameState = "end"; // End the game since player 2 won
            }
            else {
                ball.resetBall(2); // Serve to player 2 since they lost the rally
            }
        }

        // Collision detection between paddles and sides of screen
        // Iterates over both paddles since both have the same collision code
        for (Paddle paddle : new Paddle[] {paddle1, paddle2}) {
            if (paddle.y <= 0) {
                paddle.y = 0;
                paddle.yVelocity = 0;
            }
            if (paddle.y >= GAME_HEIGHT - Paddle.PADDLE_HEIGHT) {
                paddle.y = GAME_HEIGHT-Paddle.PADDLE_HEIGHT;
                paddle.yVelocity = 0;
            }

            // Collision detection between paddle and ball
            if (paddle.intersects(ball)) {
                ball.bounce(paddle); // Call the ball's bounce method, passing the paddle so the ball can use its velocity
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
                // Paddle and ball only need to be moved if the game is running
                if (gameState.equals("play")) {
                    move();
                    checkCollision();
                }

                // The screen always needs to be repainted every frame
                repaint();
                delta--;
            }
        }
    }

    // Key pressed event - sent over to both paddles
    public void keyPressed(KeyEvent e) {
        paddle1.keyPressed(e);
        paddle2.keyPressed(e);
    }

    // Key released event - sent over to both paddles
    public void keyReleased(KeyEvent e) {
        paddle1.keyReleased(e);
        paddle2.keyReleased(e);
    }

    // Key typed event is empty because it's required but unused
    public void keyTyped(KeyEvent e) {}

    // Same thing for action performed, since it's implemented individually for each button
    public void actionPerformed(ActionEvent e) {}
}