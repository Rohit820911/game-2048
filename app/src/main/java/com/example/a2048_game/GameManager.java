package com.example.a2048_game;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GameManager handles the logic of the 2048 game.
 * It manages the game state, score, and communication with the UI.
 */
public class GameManager {

    private static final String PREFS_NAME = "2048Prefs";
    private static final String BEST_SCORE_KEY = "bestScore";
    public static final int GRID_SIZE = 4;

    private final MainActivity activity;
    private final GameView gameView;
    private final SharedPreferences sharedPreferences;
    private int[][] grid;
    private int score;
    private int bestScore;
    private final Random random = new Random();

    public GameManager(MainActivity activity, GameView gameView) {
        this.activity = activity;
        this.gameView = gameView;
        this.sharedPreferences = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.bestScore = sharedPreferences.getInt(BEST_SCORE_KEY, 0);
        this.grid = new int[GRID_SIZE][GRID_SIZE];
        initGame();
    }

    private void initGame() {
        score = 0;
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j] = 0;
            }
        }
        addRandomTile();
        addRandomTile();
    }

    private void addRandomTile() {
        List<int[]> emptyCells = new ArrayList<>();
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j] == 0) {
                    emptyCells.add(new int[]{i, j});
                }
            }
        }
        if (!emptyCells.isEmpty()) {
            int[] cell = emptyCells.get(random.nextInt(emptyCells.size()));
            grid[cell[0]][cell[1]] = random.nextInt(10) == 0 ? 4 : 2;
        }
    }

    public void restartGame() {
        initGame();
        activity.updateScore(score);
        gameView.invalidate();
    }

    public int getBestScore() {
        return bestScore;
    }

    public int[][] getGrid() {
        return grid;
    }

    public void move(Direction direction) {
        boolean moved = false;
        switch (direction) {
            case UP: moved = moveUp(); break;
            case DOWN: moved = moveDown(); break;
            case LEFT: moved = moveLeft(); break;
            case RIGHT: moved = moveRight(); break;
        }

        if (moved) {
            addRandomTile();
            activity.updateScore(score);
            if (score > bestScore) {
                bestScore = score;
                activity.updateBestScore(bestScore);
                sharedPreferences.edit().putInt(BEST_SCORE_KEY, bestScore).apply();
            }
            gameView.invalidate();
        }
    }

    private boolean moveLeft() {
        boolean moved = false;
        for (int i = 0; i < GRID_SIZE; i++) {
            int[] row = grid[i];
            int[] newRow = new int[GRID_SIZE];
            int lastMergedIndex = -1;
            int k = 0;
            for (int j = 0; j < GRID_SIZE; j++) {
                if (row[j] != 0) {
                    if (k > 0 && newRow[k - 1] == row[j] && lastMergedIndex != k - 1) {
                        newRow[k - 1] *= 2;
                        score += newRow[k - 1];
                        lastMergedIndex = k - 1;
                        moved = true;
                    } else {
                        newRow[k] = row[j];
                        if (k != j) moved = true;
                        k++;
                    }
                }
            }
            grid[i] = newRow;
        }
        return moved;
    }

    private boolean moveRight() {
        boolean moved = false;
        for (int i = 0; i < GRID_SIZE; i++) {
            int[] row = grid[i];
            int[] newRow = new int[GRID_SIZE];
            int lastMergedIndex = -1;
            int k = GRID_SIZE - 1;
            for (int j = GRID_SIZE - 1; j >= 0; j--) {
                if (row[j] != 0) {
                    if (k < GRID_SIZE - 1 && newRow[k + 1] == row[j] && lastMergedIndex != k + 1) {
                        newRow[k + 1] *= 2;
                        score += newRow[k + 1];
                        lastMergedIndex = k + 1;
                        moved = true;
                    } else {
                        newRow[k] = row[j];
                        if (k != j) moved = true;
                        k--;
                    }
                }
            }
            grid[i] = newRow;
        }
        return moved;
    }

    private boolean moveUp() {
        boolean moved = false;
        for (int j = 0; j < GRID_SIZE; j++) {
            int[] col = new int[GRID_SIZE];
            for (int i = 0; i < GRID_SIZE; i++) col[i] = grid[i][j];
            
            int[] newCol = new int[GRID_SIZE];
            int lastMergedIndex = -1;
            int k = 0;
            for (int i = 0; i < GRID_SIZE; i++) {
                if (col[i] != 0) {
                    if (k > 0 && newCol[k - 1] == col[i] && lastMergedIndex != k - 1) {
                        newCol[k - 1] *= 2;
                        score += newCol[k - 1];
                        lastMergedIndex = k - 1;
                        moved = true;
                    } else {
                        newCol[k] = col[i];
                        if (k != i) moved = true;
                        k++;
                    }
                }
            }
            for (int i = 0; i < GRID_SIZE; i++) grid[i][j] = newCol[i];
        }
        return moved;
    }

    private boolean moveDown() {
        boolean moved = false;
        for (int j = 0; j < GRID_SIZE; j++) {
            int[] col = new int[GRID_SIZE];
            for (int i = 0; i < GRID_SIZE; i++) col[i] = grid[i][j];

            int[] newCol = new int[GRID_SIZE];
            int lastMergedIndex = -1;
            int k = GRID_SIZE - 1;
            for (int i = GRID_SIZE - 1; i >= 0; i--) {
                if (col[i] != 0) {
                    if (k < GRID_SIZE - 1 && newCol[k + 1] == col[i] && lastMergedIndex != k + 1) {
                        newCol[k + 1] *= 2;
                        score += newCol[k + 1];
                        lastMergedIndex = k + 1;
                        moved = true;
                    } else {
                        newCol[k] = col[i];
                        if (k != i) moved = true;
                        k--;
                    }
                }
            }
            for (int i = 0; i < GRID_SIZE; i++) grid[i][j] = newCol[i];
        }
        return moved;
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
}
