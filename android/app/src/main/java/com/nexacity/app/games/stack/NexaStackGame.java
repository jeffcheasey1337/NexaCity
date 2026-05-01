package com.nexacity.app.games.stack;

import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;
import java.util.*;

/**
 * NexaStackGame — игра «Башня из коробок доставки».
 *
 * Геймплей (как в Dodo Stack / iOS игре Tower):
 *   1. Коробка маятником движется слева-направо
 *   2. Нажатие — коробка падает вниз
 *   3. Часть которая не попала на башню — отрезается
 *   4. Если попал точно (±5px) — «PERFECT!» и коробка не уменьшается
 *   5. Если коробка уменьшилась до 0 — игра заончена
 *   6. Чем выше башня — тем больше NexaCoins
 *
 * Награды:
 *   1-5 уровней: 5 монет
 *   6-10:        10 монет
 *   11-20:       20 монет
 *   21+:         50 монет
 *   Perfect run: x2 бонус
 */
public class NexaStackGame extends View {

    // ── Интерфейс событий ─────────────────────────────────
    public interface GameListener {
        void onScoreChanged(int score);
        void onGameOver(int finalScore, int coinsEarned);
        void onPerfect(int combo);
    }

    // ── Константы ─────────────────────────────────────────
    private static final int BLOCK_HEIGHT  = 60;
    private static final int INITIAL_WIDTH = 300;
    private static final float PERFECT_ZONE = 8f;
    private static final float BASE_SPEED   = 6f;
    private static final float SPEED_INC    = 0.15f;
    private static final long  FRAME_MS     = 16;

    // Цвета коробок (случайно чередуются — брендинг NexaCity)
    private static final int[] BLOCK_COLORS = {
        0xFF007AFF, 0xFF30D158, 0xFFFF9F0A,
        0xFF5E5CE6, 0xFFFF453A, 0xFF5AC8FA
    };

    // ── Состояние ─────────────────────────────────────────
    public enum State { IDLE, PLAYING, GAME_OVER }
    private State state = State.IDLE;

    private final List<Block> tower = new ArrayList<>();
    private Block movingBlock;
    private float movingX;
    private float movingDirection = 1;
    private float currentSpeed    = BASE_SPEED;
    private int   score           = 0;
    private int   perfectCombo    = 0;
    private float cameraY         = 0;   // смещение камеры вверх

    // Анимация текста (PERFECT! / GOOD! / MISS)
    private String feedbackText = "";
    private int    feedbackAlpha = 0;
    private float  feedbackY;

    // ── Paint ─────────────────────────────────────────────
    private final Paint blockPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint feedbackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint       = new Paint();

    // ── Handler для игрового цикла ────────────────────────
    private final Handler gameHandler = new Handler(Looper.getMainLooper());
    private Runnable gameLoop;

    private GameListener listener;
    private Random random = new Random();

    public NexaStackGame(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        initPaints();
    }

    private void initPaints() {
        shadowPaint.setColor(0x33000000);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(28f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);

        feedbackPaint.setTextSize(56f);
        feedbackPaint.setTextAlign(Paint.Align.CENTER);
        feedbackPaint.setTypeface(Typeface.DEFAULT_BOLD);

        bgPaint.setColor(0xFF1C1C1E);
    }

    public void setGameListener(GameListener l) { this.listener = l; }

    // ── Старт игры ────────────────────────────────────────
    public void startGame() {
        tower.clear();
        score        = 0;
        perfectCombo = 0;
        cameraY      = 0;
        currentSpeed = BASE_SPEED;
        state        = State.PLAYING;

        // Базовая платформа
        float baseX = (getWidth() - INITIAL_WIDTH) / 2f;
        float baseY = getHeight() - BLOCK_HEIGHT * 2;
        tower.add(new Block(baseX, baseY, INITIAL_WIDTH, BLOCK_COLORS[0]));

        spawnMovingBlock();
        startGameLoop();
    }

    private void spawnMovingBlock() {
        Block last   = tower.get(tower.size() - 1);
        float spawnY = last.y - BLOCK_HEIGHT - 10;
        int   color  = BLOCK_COLORS[tower.size() % BLOCK_COLORS.length];

        movingBlock    = new Block(0, spawnY, last.width, color);
        movingX        = 0;
        movingDirection= 1;

        // Камера двигается вверх
        if (tower.size() > 5) {
            cameraY = (tower.size() - 5) * (BLOCK_HEIGHT + 10);
        }
    }

    // ── Игровой цикл ──────────────────────────────────────
    private void startGameLoop() {
        gameLoop = new Runnable() {
            @Override public void run() {
                if (state != State.PLAYING) return;
                updateGame();
                invalidate();
                gameHandler.postDelayed(this, FRAME_MS);
            }
        };
        gameHandler.post(gameLoop);
    }

    private void updateGame() {
        // Движение блока
        movingX += currentSpeed * movingDirection;
        if (movingX + movingBlock.width >= getWidth()) {
            movingX       = getWidth() - movingBlock.width;
            movingDirection= -1;
        } else if (movingX <= 0) {
            movingX       = 0;
            movingDirection= 1;
        }
        movingBlock.x = movingX;

        // Fade feedback текста
        if (feedbackAlpha > 0) {
            feedbackAlpha -= 5;
            feedbackY     -= 1f;
        }
    }

    // ── Нажатие ───────────────────────────────────────────
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_DOWN) return true;

        if (state == State.IDLE) { startGame(); return true; }
        if (state == State.GAME_OVER) { startGame(); return true; }

        dropBlock();
        return true;
    }

    private void dropBlock() {
        Block last    = tower.get(tower.size() - 1);
        float leftDiff  = movingBlock.x - last.x;
        float overhang;

        if (Math.abs(leftDiff) < PERFECT_ZONE) {
            // PERFECT — блок точно на башне, не уменьшаем
            movingBlock.x = last.x;
            overhang      = 0;
            perfectCombo++;
            showFeedback("PERFECT! ⭐", 0xFF30D158);
            if (listener != null) listener.onPerfect(perfectCombo);
        } else {
            perfectCombo = 0;
            if (leftDiff > 0) {
                // Правый свес
                overhang           = leftDiff;
                movingBlock.width -= overhang;
            } else {
                // Левый свес
                overhang           = -leftDiff;
                movingBlock.x      = last.x;
                movingBlock.width -= overhang;
            }
            if (overhang < 30) showFeedback("GOOD!", 0xFFFF9F0A);
            else                showFeedback("NICE", 0xFF5E5CE6);
        }

        if (movingBlock.width <= 10) {
            // Блок слишком узкий — игра окончена
            gameOver();
            return;
        }

        // Добавить в башню
        movingBlock.y = last.y - BLOCK_HEIGHT - 2;
        tower.add(movingBlock);

        score++;
        currentSpeed += SPEED_INC;
        if (listener != null) listener.onScoreChanged(score);

        spawnMovingBlock();
    }

    private void gameOver() {
        state = State.GAME_OVER;
        gameHandler.removeCallbacks(gameLoop);

        int coins = calculateCoins(score);
        if (listener != null) listener.onGameOver(score, coins);
    }

    private int calculateCoins(int score) {
        int base;
        if (score >= 21) base = 50;
        else if (score >= 11) base = 20;
        else if (score >= 6)  base = 10;
        else                  base = 5;
        // Бонус за perfect combo
        return perfectCombo > 5 ? base * 2 : base;
    }

    private void showFeedback(String text, int color) {
        feedbackText  = text;
        feedbackAlpha = 255;
        feedbackY     = getHeight() * 0.4f;
        feedbackPaint.setColor(color);
    }

    // ── Отрисовка ─────────────────────────────────────────
    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        // Фон
        canvas.drawRect(0, 0, getWidth(), getHeight(), bgPaint);

        // Красивый градиентный фон
        Paint gradPaint = new Paint();
        gradPaint.setShader(new LinearGradient(0, 0, 0, getHeight(),
            0xFF1C1C1E, 0xFF2C2C2E, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, getWidth(), getHeight(), gradPaint);

        canvas.save();
        canvas.translate(0, cameraY);

        // Башня
        for (Block block : tower) {
            drawBlock(canvas, block);
        }

        // Движущийся блок
        if (movingBlock != null && state == State.PLAYING) {
            drawBlock(canvas, movingBlock);

            // Пунктирная линия-прицел
            Paint dottedPaint = new Paint();
            dottedPaint.setColor(0x44FFFFFF);
            dottedPaint.setStyle(Paint.Style.STROKE);
            dottedPaint.setPathEffect(new DashPathEffect(new float[]{10, 10}, 0));
            dottedPaint.setStrokeWidth(2f);
            Block last = tower.get(tower.size() - 1);
            canvas.drawLine(last.x, last.y,
                last.x + last.width, last.y, dottedPaint);
        }

        canvas.restore();

        // Счёт
        textPaint.setTextSize(36f);
        canvas.drawText("" + score, getWidth() / 2f, 80, textPaint);
        textPaint.setTextSize(18f);
        canvas.drawText("уровень", getWidth() / 2f, 108, textPaint);

        // Feedback текст (PERFECT! / GOOD!)
        if (feedbackAlpha > 0) {
            feedbackPaint.setAlpha(Math.min(feedbackAlpha, 255));
            canvas.drawText(feedbackText, getWidth() / 2f, feedbackY, feedbackPaint);
        }

        // Экран конца игры
        if (state == State.GAME_OVER) {
            drawGameOver(canvas);
        }

        // Экран старта
        if (state == State.IDLE) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Color.WHITE); p.setTextSize(32f);
            p.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Нажми для старта!", getWidth()/2f, getHeight()/2f, p);
        }
    }

    private void drawBlock(Canvas canvas, Block b) {
        // Тень
        RectF shadow = new RectF(b.x + 4, b.y + 4,
            b.x + b.width + 4, b.y + BLOCK_HEIGHT + 4);
        canvas.drawRoundRect(shadow, 8, 8, shadowPaint);

        // Блок
        blockPaint.setColor(b.color);
        RectF rect = new RectF(b.x, b.y, b.x + b.width, b.y + BLOCK_HEIGHT);
        canvas.drawRoundRect(rect, 8, 8, blockPaint);

        // Блик
        Paint lightPaint = new Paint();
        lightPaint.setColor(0x30FFFFFF);
        RectF light = new RectF(b.x + 4, b.y + 4,
            b.x + b.width - 4, b.y + BLOCK_HEIGHT / 2f);
        canvas.drawRoundRect(light, 6, 6, lightPaint);

        // Текст "📦" на коробке
        if (b.width > 40) {
            Paint ep = new Paint(Paint.ANTI_ALIAS_FLAG);
            ep.setTextSize(24f);
            ep.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("📦", b.x + b.width / 2, b.y + BLOCK_HEIGHT - 12, ep);
        }
    }

    private void drawGameOver(Canvas canvas) {
        Paint overlay = new Paint();
        overlay.setColor(0xAA000000);
        canvas.drawRect(0, 0, getWidth(), getHeight(), overlay);

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(Color.WHITE);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTypeface(Typeface.DEFAULT_BOLD);

        tp.setTextSize(44f);
        canvas.drawText("GAME OVER", getWidth()/2f, getHeight()/2f - 60, tp);

        tp.setTextSize(30f);
        canvas.drawText("Уровень: " + score, getWidth()/2f, getHeight()/2f, tp);

        tp.setTextSize(22f);
        tp.setColor(0xFFFFD60A);
        canvas.drawText("Заработано: " + calculateCoins(score) + " монет",
            getWidth()/2f, getHeight()/2f + 50, tp);

        tp.setTextSize(18f);
        tp.setColor(0xFFAAAAAA);
        canvas.drawText("Нажми для новой игры", getWidth()/2f, getHeight()/2f + 100, tp);
    }

    public void stopGame() {
        gameHandler.removeCallbacks(gameLoop);
        state = State.IDLE;
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        gameHandler.removeCallbacksAndMessages(null);
    }

    // ── Block ─────────────────────────────────────────────
    static class Block {
        float x, y, width;
        int color;
        Block(float x, float y, float width, int color) {
            this.x = x; this.y = y; this.width = width; this.color = color;
        }
    }
}
