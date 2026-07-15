package com.example.a2048_game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;

/**
 * GameView is a custom View that renders the 2048 game grid.
 */
public class GameView extends View {

    private GameManager gameManager;
    private Paint paint;
    private GestureDetector gestureDetector;
    private static final int MARGIN = 20;
    private float cellSize;

    public GameView(Context context) {
        super(context);
        init(context);
    }

    public GameView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GameView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gestureDetector = new GestureDetector(context, new GestureListener());
    }

    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (gameManager == null) return;

        int[][] grid = gameManager.getGrid();
        cellSize = (Math.min(getWidth(), getHeight()) - (GameManager.GRID_SIZE + 1) * MARGIN) / (float) GameManager.GRID_SIZE;

        // Draw background
        paint.setColor(Color.parseColor("#BBADA0"));
        canvas.drawRoundRect(0, 0, getWidth(), getHeight(), 15, 15, paint);

        for (int i = 0; i < GameManager.GRID_SIZE; i++) {
            for (int j = 0; j < GameManager.GRID_SIZE; j++) {
                drawTile(canvas, i, j, grid[i][j]);
            }
        }
    }

    private void drawTile(Canvas canvas, int row, int col, int value) {
        float left = MARGIN + col * (cellSize + MARGIN);
        float top = MARGIN + row * (cellSize + MARGIN);
        float right = left + cellSize;
        float bottom = top + cellSize;

        RectF rect = new RectF(left, top, right, bottom);
        paint.setColor(getTileColor(value));
        canvas.drawRoundRect(rect, 10, 10, paint);

        if (value != 0) {
            paint.setColor(value <= 4 ? Color.parseColor("#776E65") : Color.WHITE);
            paint.setTextSize(cellSize / 2.5f);
            paint.setTextAlign(Paint.Align.CENTER);
            String text = String.valueOf(value);
            float x = rect.centerX();
            float y = rect.centerY() - (paint.descent() + paint.ascent()) / 2;
            canvas.drawText(text, x, y, paint);
        }
    }

    private int getTileColor(int value) {
        switch (value) {
            case 2: return Color.parseColor("#EEE4DA");
            case 4: return Color.parseColor("#EDE0C8");
            case 8: return Color.parseColor("#F2B179");
            case 16: return Color.parseColor("#F59563");
            case 32: return Color.parseColor("#F67C5F");
            case 64: return Color.parseColor("#F65E3B");
            case 128: return Color.parseColor("#EDCF72");
            case 256: return Color.parseColor("#EDCC61");
            case 512: return Color.parseColor("#EDC850");
            case 1024: return Color.parseColor("#EDC53F");
            case 2048: return Color.parseColor("#EDC22E");
            default: return Color.parseColor("#CDC1B4");
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (gameManager == null) return false;
            
            float diffY = e2.getY() - e1.getY();
            float diffX = e2.getX() - e1.getX();
            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) gameManager.move(GameManager.Direction.RIGHT);
                    else gameManager.move(GameManager.Direction.LEFT);
                    return true;
                }
            } else {
                if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) gameManager.move(GameManager.Direction.DOWN);
                    else gameManager.move(GameManager.Direction.UP);
                    return true;
                }
            }
            return false;
        }
    }
}
