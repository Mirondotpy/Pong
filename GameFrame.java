/*
Author: Miron Attard
Date:
Description: GameFrame creates the game window and runs the constructor in GamePanel class.
        Child of JFrame to create the frame.
*/ 

import java.awt.*;
import javax.swing.*;

public class GameFrame extends JFrame{

    GamePanel panel;

    public GameFrame(){
        panel = new GamePanel(); // Run GamePanel constructor
        this.add(panel);
        this.setTitle("Pong"); // Set title for frame
        this.setResizable(false); // Frame can't change size
        this.setBackground(Color.black);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // X button will stop program execution
        this.pack(); // Makes components fit in window - don't need to set JFrame size, as it will adjust accordingly
        this.setVisible(true); // Makes window visible to user
        this.setLocationRelativeTo(null);// Set window in middle of screen
    }
    
}