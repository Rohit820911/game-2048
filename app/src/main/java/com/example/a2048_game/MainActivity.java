package com.example.a2048_game;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity serves as the entry point for the 2048 game.
 * It manages the main UI components and bridges communication between the UI and GameManager.
 */
public class MainActivity extends AppCompatActivity {

    private GameView gameView;
    private TextView scoreTextView;
    private TextView bestScoreTextView;
    private GameManager gameManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        scoreTextView = findViewById(R.id.scoreTextView);
        bestScoreTextView = findViewById(R.id.bestScoreTextView);
        gameView = findViewById(R.id.gameView);
        Button restartButton = findViewById(R.id.restartButton);

        // Set up the GameManager which will handle the game logic
        gameManager = new GameManager(this, gameView);
        
        // Connect the GameView to the GameManager
        gameView.setGameManager(gameManager);

        // Set up restart button listener
        restartButton.setOnClickListener(v -> {
            gameManager.restartGame();
        });

        // Initialize the scores
        updateScore(0);
        updateBestScore(gameManager.getBestScore());
    }

    /**
     * Updates the current score displayed in the UI.
     * @param score The new score to display.
     */
    public void updateScore(int score) {
        if (scoreTextView != null) {
            scoreTextView.setText(String.valueOf(score));
        }
    }

    /**
     * Updates the best score displayed in the UI.
     * @param bestScore The new best score to display.
     */
    public void updateBestScore(int bestScore) {
        if (bestScoreTextView != null) {
            bestScoreTextView.setText(String.valueOf(bestScore));
        }
    }
}
