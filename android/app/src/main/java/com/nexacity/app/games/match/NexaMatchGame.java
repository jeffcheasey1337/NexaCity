package com.nexacity.app.games.match;

import android.content.Context;
import android.graphics.*;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.*;

/**
 * NexaMatchGame — Матч-3 из товаров NexaCity.
 *
 * Символы: 📦 🍕 🚗 👟 📱 🎭 (6 типов товаров)
 * Поле: 8×8
 * Геймплей:
 *   - Свайп соседних клеток для обмена
 *   - Совпадение 3+ в ряд = очки
 *   - Комбо 4 = спец. блок (бомба), 5 = радуга
 *   - 60 секунд таймер
 *   - Очки → NexaCoins (100 очков = 1 монета)
 */
public class NexaMatchGame extends View {

    public interface MatchListener {
        void onScoreChanged(int score, int coins);
        void onTimeLeft(int seconds);
        void onGameOver(int score, int coinsEarned);
    }

    private static final int   COLS   = 7;
    private static final int   ROWS   = 8;
    private static final int   TYPES  = 6;
    private static final String[] EMOJIS = {"📦","🍕","🚗","👟","📱","🎁"};
    private static final int[] COLORS = {
        0xFF007AFF, 0xFFFF453A, 0xFFFF9F0A,
        0xFF30D158, 0xFF5E5CE6, 0xFFFF375F
    };

    private int[][] grid = new int[ROWS][COLS];
    private boolean[][] selected = new boolean[ROWS][COLS];
    private float cellSize;
    private int selectedRow = -1, selectedCol = -1;
    private int score = 0, timeLeft = 60;
    private boolean running = false;

    // Анимация совпадений
    private final List<MatchAnim> animations = new ArrayList<>();

    private final Paint cellPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint     = new Paint();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerTask;
    private MatchListener listener;
    private Random random = new Random();

    public NexaMatchGame(Context ctx, AttributeSet attrs) {
        super(ctx, attrs); initPaints();
    }

    private void initPaints() {
        selectPaint.setColor(0xAAFFD60A);
        selectPaint.setStyle(Paint.Style.STROKE);
        selectPaint.setStrokeWidth(4f);
        bgPaint.setColor(0xFF1C1C1E);
        textPaint.setAntiAlias(true); textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setListener(MatchListener l) { this.listener = l; }

    public void startGame() {
        score = 0; timeLeft = 60; running = true;
        selectedRow = -1; selectedCol = -1;
        animations.clear();
        initGrid();
        startTimer();
        invalidate();
    }

    private void initGrid() {
        do {
            for (int r = 0; r < ROWS; r++)
                for (int c = 0; c < COLS; c++)
                    grid[r][c] = random.nextInt(TYPES);
        } while (findMatches().size() > 0); // начинаем без совпадений
    }

    private void startTimer() {
        if (timerTask != null) handler.removeCallbacks(timerTask);
        timerTask = new Runnable() {
            @Override public void run() {
                if (!running) return;
                timeLeft--;
                if (listener != null) listener.onTimeLeft(timeLeft);
                if (timeLeft <= 0) { endGame(); return; }
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(timerTask, 1000);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        cellSize = Math.min(w / (float) COLS, (h * 0.85f) / (float) ROWS);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawRect(0, 0, getWidth(), getHeight(), bgPaint);
        if (!running && score == 0) {
            textPaint.setColor(Color.WHITE); textPaint.setTextSize(28f);
            canvas.drawText("Нажми для старта!", getWidth()/2f, getHeight()/2f, textPaint);
            return;
        }
        drawGrid(canvas);
        drawAnimations(canvas);
    }

    private void drawGrid(Canvas canvas) {
        float offsetX = (getWidth() - cellSize * COLS) / 2f;
        float offsetY = 20f;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                float x = offsetX + c * cellSize;
                float y = offsetY + r * cellSize;
                float pad = 3f;
                RectF rect = new RectF(x+pad, y+pad, x+cellSize-pad, y+cellSize-pad);

                // Фон клетки
                cellPaint.setColor(COLORS[grid[r][c]]);
                cellPaint.setAlpha(180);
                canvas.drawRoundRect(rect, 10, 10, cellPaint);
                cellPaint.setAlpha(255);

                // Эмодзи товара
                textPaint.setTextSize(cellSize * 0.55f);
                canvas.drawText(EMOJIS[grid[r][c]],
                    x + cellSize/2, y + cellSize*0.7f, textPaint);

                // Выделение
                if (selectedRow == r && selectedCol == c) {
                    canvas.drawRoundRect(rect, 10, 10, selectPaint);
                }
            }
        }
    }

    private void drawAnimations(Canvas canvas) {
        Iterator<MatchAnim> it = animations.iterator();
        while (it.hasNext()) {
            MatchAnim a = it.next();
            a.alpha -= 8;
            a.scale += 0.05f;
            if (a.alpha <= 0) { it.remove(); continue; }
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFFFFD60A); p.setAlpha(a.alpha);
            p.setTextSize(32f); p.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("+" + a.points, a.x, a.y - (255-a.alpha)/3f, p);
        }
        if (!animations.isEmpty()) invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
        if (!running) { startGame(); return true; }

        float offsetX = (getWidth() - cellSize * COLS) / 2f;
        float offsetY = 20f;
        int col = (int)((e.getX() - offsetX) / cellSize);
        int row = (int)((e.getY() - offsetY) / cellSize);

        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return true;

        if (selectedRow == -1) {
            selectedRow = row; selectedCol = col;
        } else {
            // Проверить смежность
            if (isAdjacent(selectedRow, selectedCol, row, col)) {
                trySwap(selectedRow, selectedCol, row, col);
            }
            selectedRow = -1; selectedCol = -1;
        }
        invalidate();
        return true;
    }

    private boolean isAdjacent(int r1, int c1, int r2, int c2) {
        return (Math.abs(r1-r2) + Math.abs(c1-c2)) == 1;
    }

    private void trySwap(int r1, int c1, int r2, int c2) {
        swap(r1, c1, r2, c2);
        List<int[]> matches = findMatches();
        if (matches.isEmpty()) {
            swap(r1, c1, r2, c2); // откат
        } else {
            processMatches(matches);
        }
    }

    private void swap(int r1, int c1, int r2, int c2) {
        int tmp = grid[r1][c1]; grid[r1][c1] = grid[r2][c2]; grid[r2][c2] = tmp;
    }

    private List<int[]> findMatches() {
        Set<String> matchSet = new HashSet<>();

        // Горизонталь
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS-2; c++) {
                if (grid[r][c] == grid[r][c+1] && grid[r][c] == grid[r][c+2]) {
                    int len = 2;
                    while (c+len+1 < COLS && grid[r][c] == grid[r][c+len+1]) len++;
                    for (int k = 0; k <= len; k++) matchSet.add(r + "," + (c+k));
                }
            }
        }
        // Вертикаль
        for (int c = 0; c < COLS; c++) {
            for (int r = 0; r < ROWS-2; r++) {
                if (grid[r][c] == grid[r+1][c] && grid[r][c] == grid[r+2][c]) {
                    int len = 2;
                    while (r+len+1 < ROWS && grid[r][c] == grid[r+len+1][c]) len++;
                    for (int k = 0; k <= len; k++) matchSet.add((r+k) + "," + c);
                }
            }
        }

        List<int[]> result = new ArrayList<>();
        for (String key : matchSet) {
            String[] parts = key.split(",");
            result.add(new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])});
        }
        return result;
    }

    private void processMatches(List<int[]> matches) {
        int points = matches.size() * 10;
        if (matches.size() >= 5) points = (int)(points * 2.5);
        else if (matches.size() >= 4) points = (int)(points * 1.5);

        score += points;
        int coins = score / 100;
        if (listener != null) listener.onScoreChanged(score, coins);

        // Анимация
        float offsetX = (getWidth() - cellSize * COLS) / 2f;
        float offsetY = 20f;
        for (int[] m : matches) {
            float x = offsetX + m[1] * cellSize + cellSize/2;
            float y = offsetY + m[0] * cellSize + cellSize/2;
            animations.add(new MatchAnim(x, y, points / matches.size()));
            grid[m[0]][m[1]] = -1;
        }

        // Gravity — блоки падают вниз
        for (int c = 0; c < COLS; c++) {
            int empty = ROWS - 1;
            for (int r = ROWS-1; r >= 0; r--) {
                if (grid[r][c] != -1) { grid[empty][c] = grid[r][c]; empty--; }
            }
            for (int r = empty; r >= 0; r--) grid[r][c] = random.nextInt(TYPES);
        }

        // Проверить каскад
        handler.postDelayed(() -> {
            List<int[]> cascade = findMatches();
            if (!cascade.isEmpty()) processMatches(cascade);
            invalidate();
        }, 300);

        invalidate();
    }

    private void endGame() {
        running = false;
        if (timerTask != null) handler.removeCallbacks(timerTask);
        int coinsEarned = score / 100;
        if (listener != null) listener.onGameOver(score, coinsEarned);
    }

    public void stopGame() {
        running = false;
        if (timerTask != null) handler.removeCallbacks(timerTask);
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }

    static class MatchAnim { float x, y; int alpha, points; float scale;
        MatchAnim(float x, float y, int pts) { this.x=x; this.y=y; alpha=255; points=pts; scale=1f; } }
}
