package com.example.clashofflinegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.SurfaceHolder;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameView extends SurfaceView implements Runnable {
    private Thread gameThread;
    private boolean playing = false;
    private Paint paint;
    private Player player;
    private ResourceManager resourceManager;
    private SoundManager soundManager;
    private ArrayList<GameObject> obstacles;
    private Random random;

    // أبعاد الشبكة 24x24
    private int gridSize = 24;
    private float cellWidth, cellHeight;

    public GameView(Context context) {
        super(context);
        getHolder().setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        paint = new Paint();
        player = new Player();
        resourceManager = new ResourceManager(context);
        soundManager = new SoundManager(context);
        obstacles = new ArrayList<>();
        random = new Random();
        generateObstacles();
    }

    private void generateObstacles() {
        obstacles.clear();
        // توزيع 30 شجرة و 30 صخرة عشوائياً
        for (int i = 0; i < 30; i++) {
            obstacles.add(new GameObject(random.nextInt(gridSize), random.nextInt(gridSize), true));
            obstacles.add(new GameObject(random.nextInt(gridSize), random.nextInt(gridSize), false));
        }
    }

    @Override
    public void run() {
        while (playing) {
            draw();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void draw() {
        if (getHolder().getSurface().isValid()) {
            Canvas canvas = getHolder().lockCanvas();
            if (canvas == null) return;

            // رسم الخلفية
            canvas.drawColor(Color.parseColor("#8BC34A")); // لون أخضر للعشب

            // حساب أبعاد الخلية
            cellWidth = (float) getWidth() / gridSize;
            cellHeight = (float) getHeight() / gridSize;

            // رسم الأشجار والصخور
            for (GameObject obj : obstacles) {
                if (obj.isTree) {
                    canvas.drawBitmap(resourceManager.getTreeBitmap(), null, 
                        new android.graphics.RectF(obj.x * cellWidth, obj.y * cellHeight, 
                        (obj.x + 1) * cellWidth, (obj.y + 1) * cellHeight), paint);
                } else {
                    canvas.drawBitmap(resourceManager.getRockBitmap(), null, 
                        new android.graphics.RectF(obj.x * cellWidth, obj.y * cellHeight, 
                        (obj.x + 1) * cellWidth, (obj.y + 1) * cellHeight), paint);
                }
            }

            getHolder().unlockCanvasAndPost(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float touchX = event.getX();
            float touchY = event.getY();

            int gridX = (int) (touchX / cellWidth);
            int gridY = (int) (touchY / cellHeight);

            Iterator<GameObject> iterator = obstacles.iterator();
            while (iterator.hasNext()) {
                GameObject obj = iterator.next();
                if (obj.x == gridX && obj.y == gridY) {
                    // محاولة إزالة العائق
                    if (player.removeElixir(100)) {
                        iterator.remove();
                        soundManager.playClick();
                        giveRandomReward();
                    } else {
                        soundManager.playError();
                        Toast.makeText(getContext(), "الإكسير غير كافٍ! تحتاج 100 إكسير", Toast.LENGTH_SHORT).show();
                    }
                    break;
                }
            }
        }
        return true;
    }

    private void giveRandomReward() {
        int rewardType = random.nextInt(3); // 0: ذهب, 1: إكسير, 2: جواهر
        int amount = random.nextInt(200) + 50; // مكافأة عشوائية بين 50 و 250

        String message = "";
        switch (rewardType) {
            case 0:
                player.addGold(amount);
                message = "حصلت على " + amount + " ذهب!";
                break;
            case 1:
                player.addElixir(amount);
                message = "حصلت على " + amount + " إكسير!";
                break;
            case 2:
                player.addGems(amount);
                message = "حصلت على " + amount + " جواهر!";
                break;
        }
        soundManager.playReward();
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    public void resume() {
        playing = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pause() {
        playing = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public Player getPlayer() { return player; }

    // كلاس داخلي لتمثيل الأشجار والصخور
    class GameObject {
        int x, y;
        boolean isTree;

        GameObject(int x, int y, boolean isTree) {
            this.x = x;
            this.y = y;
            this.isTree = isTree;
        }
    }
}
