package com.example.myworld;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;

public class MyDrawingView extends View {
    private Paint paint;
    private Path path;
    private Random random;

    // Анимационные переменные
    private float sunPosition = 0f;
    private float moonPosition = 0f;
    private boolean isDay = true;
    private float cloudPosition1 = 0f;
    private float cloudPosition2 = 0f;
    private float cloudPosition3 = 0f;

    // Позиции звезд (статические)
    private float[][] stars;

    public MyDrawingView(Context context) {
        super(context);
        init();
    }

    public MyDrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        path = new Path();
        random = new Random();

        // Инициализация статических звезд
        initializeStars();

        // Запуск анимации
        startAnimation();
    }

    private void initializeStars() {
        stars = new float[80][2]; // 80 звезд по всему небу
        for (int i = 0; i < stars.length; i++) {
            stars[i][0] = random.nextFloat() * 800; // x координата
            stars[i][1] = 50 + random.nextFloat() * 300; // y координата (по всему небу)
        }
    }

    private void startAnimation() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    // Обновление позиций для анимации
                    sunPosition += 0.003f;
                    moonPosition += 0.003f;
                    cloudPosition1 += 1.5f;
                    cloudPosition2 += 1.2f;
                    cloudPosition3 += 1.8f;

                    // Ограничение движения солнца и луны (0-1 диапазон)
                    if (sunPosition > 1f) {
                        sunPosition = 0f;
                        isDay = !isDay;
                    }
                    if (moonPosition > 1f) {
                        moonPosition = 0f;
                    }

                    // Сброс позиций облаков
                    if (cloudPosition1 > getWidth() + 300) cloudPosition1 = -300;
                    if (cloudPosition2 > getWidth() + 300) cloudPosition2 = -400;
                    if (cloudPosition3 > getWidth() + 300) cloudPosition3 = -350;

                    postInvalidate();

                    try {
                        Thread.sleep(30);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Сохраняем состояние canvas
        canvas.save();

        // Масштабируем canvas для адаптации под разные экраны
        float scale = Math.min(getWidth() / 800f, getHeight() / 600f);
        canvas.scale(scale, scale);

        // Рисуем сцену в правильном порядке
        drawSky(canvas);
        drawMountains(canvas); // Горы позади дома
        drawSunAndMoon(canvas);
        if (isDay) { // Облака только днем
            drawClouds(canvas);
        }
        drawGround(canvas); // Зеленая земля
        drawHouse(canvas);
        drawTree(canvas);

        // Восстанавливаем состояние canvas
        canvas.restore();
    }

    private void drawSky(Canvas canvas) {
        // Градиент для неба
        int startColor, endColor;
        if (isDay) {
            startColor = Color.parseColor("#87CEEB"); // Голубой
            endColor = Color.parseColor("#E0F7FA");   // Светло-голубой
        } else {
            startColor = Color.parseColor("#2C3E50"); // Темно-синий
            endColor = Color.parseColor("#1A2530");   // Темнее синий
        }

        LinearGradient gradient = new LinearGradient(
                0, 0, 0, getHeight() / 2,
                startColor, endColor,
                Shader.TileMode.CLAMP
        );

        paint.setShader(gradient);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setShader(null);

        // Рисуем звезды только ночью
        if (!isDay) {
            drawStars(canvas);
        }
    }

    private void drawStars(Canvas canvas) {
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < stars.length; i++) {
            float x = stars[i][0];
            float y = stars[i][1];
            float size = 1 + random.nextFloat() * 2; // Размер от 1 до 3

            // Некоторые звезды делаем больше
            if (i % 5 == 0) {
                size += 1;
            }

            canvas.drawCircle(x, y, size, paint);
        }
    }

    private void drawSunAndMoon(Canvas canvas) {
        float radius = 35f; // Радиус солнца/луны
        float fixedHeight = getHeight() * 0.15f; // Фиксированная высота

        if (isDay) {
            // Солнце - движется по прямой слева направо
            float sunX = 100 + sunPosition * (getWidth() - 0);

            paint.setColor(Color.YELLOW);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(sunX, fixedHeight, radius, paint);

            // Лучи солнца
            paint.setColor(Color.YELLOW);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            for (int i = 0; i < 12; i++) {
                float angle = (float) (i * Math.PI / 6);
                float startX = sunX + (float) Math.cos(angle) * (radius + 5);
                float startY = fixedHeight + (float) Math.sin(angle) * (radius + 5);
                float endX = sunX + (float) Math.cos(angle) * (radius + 20);
                float endY = fixedHeight + (float) Math.sin(angle) * (radius + 20);
                canvas.drawLine(startX, startY, endX, endY, paint);
            }
        } else {
            // Луна - движется по прямой справа налево
            float moonX = getWidth() - 100 - moonPosition * (getWidth() - 0);

            // Полная луна (без фаз)
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(moonX, fixedHeight, 30, paint);
        }
    }

    private void drawClouds(Canvas canvas) {
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);

        // Первое облако
        float cloud1X = cloudPosition1;
        float cloud1Y = 350;
        drawSingleCloud(canvas, cloud1X, cloud1Y, 25);

        // Второе облако
        float cloud2X = cloudPosition2;
        float cloud2Y = 380;
        drawSingleCloud(canvas, cloud2X, cloud2Y, 20);

        // Третье облако
        float cloud3X = cloudPosition3;
        float cloud3Y = 400;
        drawSingleCloud(canvas, cloud3X, cloud3Y, 22);
    }

    private void drawSingleCloud(Canvas canvas, float x, float y, float size) {
        canvas.drawCircle(x, y, size, paint);
        canvas.drawCircle(x + size * 0.8f, y - size * 0.4f, size * 1.2f, paint);
        canvas.drawCircle(x + size * 1.8f, y, size, paint);
        canvas.drawCircle(x + size * 0.8f, y + size * 0.4f, size * 0.8f, paint);
    }

    private void drawGround(Canvas canvas) {
        // Градиент для земли
        LinearGradient gradient = new LinearGradient(
                0, getHeight() / 2, 0, getHeight(),
                Color.parseColor("#27AE60"), Color.parseColor("#229954"),
                Shader.TileMode.CLAMP
        );

        paint.setShader(gradient);
        canvas.drawRect(0, getHeight() / 2, getWidth(), getHeight(), paint);
        paint.setShader(null);
    }

    private void drawMountains(Canvas canvas) {
        // Горы на заднем плане - серый цвет и днем и ночью
        paint.setColor(Color.parseColor("#808080")); // Серый цвет
        paint.setStyle(Paint.Style.FILL);

        // Первая гора (слева)
        path.reset();
        path.moveTo(-50, getHeight() / 2 + 50);
        path.lineTo(150, getHeight() / 2 - 100);
        path.lineTo(350, getHeight() / 2 + 50);
        path.close();
        canvas.drawPath(path, paint);

        // Вторая гора (центр)
        path.reset();
        path.moveTo(250, getHeight() / 2 + 50);
        path.lineTo(450, getHeight() / 2 - 150);
        path.lineTo(650, getHeight() / 2 + 50);
        path.close();
        canvas.drawPath(path, paint);

        // Третья гора (справа)
        path.reset();
        path.moveTo(550, getHeight() / 2 + 50);
        path.lineTo(700, getHeight() / 2 - 80);
        path.lineTo(850, getHeight() / 2 + 50);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawHouse(Canvas canvas) {
        float houseX = 300;
        float houseY = getHeight() / 2 + 20;

        // Основной дом (прямоугольник)
        paint.setColor(Color.parseColor("#F39C12"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(houseX, houseY, houseX + 180, houseY + 120, paint);

        // Контур дома
        paint.setColor(Color.parseColor("#D35400"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4);
        canvas.drawRect(houseX, houseY, houseX + 180, houseY + 120, paint);

        // Крыша (треугольник)
        paint.setColor(Color.parseColor("#C0392B"));
        paint.setStyle(Paint.Style.FILL);
        path.reset();
        path.moveTo(houseX - 15, houseY);
        path.lineTo(houseX + 90, houseY - 70);
        path.lineTo(houseX + 195, houseY);
        path.close();
        canvas.drawPath(path, paint);

        // Контур крыши
        paint.setColor(Color.parseColor("#A93226"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4);
        canvas.drawPath(path, paint);

        // Окно
        paint.setColor(isDay ? Color.parseColor("#AED6F1") : Color.parseColor("#F7DC6F"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(houseX + 110, houseY + 30, houseX + 160, houseY + 70, paint);

        // Рама окна
        paint.setColor(Color.parseColor("#2C3E50"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        canvas.drawRect(houseX + 110, houseY + 30, houseX + 160, houseY + 70, paint);
        canvas.drawLine(houseX + 135, houseY + 30, houseX + 135, houseY + 70, paint);
        canvas.drawLine(houseX + 110, houseY + 50, houseX + 160, houseY + 50, paint);

        // Дверь
        paint.setColor(Color.parseColor("#8B4513"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(houseX + 40, houseY + 50, houseX + 80, houseY + 120, paint);

        // Ручка двери
        paint.setColor(Color.YELLOW);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(houseX + 70, houseY + 85, 3, paint);
    }

    private void drawTree(Canvas canvas) {
        float treeX = 550;
        float treeY = getHeight() / 2 + 40;

        // Ствол
        paint.setColor(Color.parseColor("#8B4513"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(treeX, treeY, treeX + 25, treeY + 100, paint);

        // Крона (овалы)
        paint.setColor(Color.parseColor("#229954"));
        canvas.drawOval(new RectF(treeX - 35, treeY - 70, treeX + 60, treeY + 10), paint);
        canvas.drawOval(new RectF(treeX - 25, treeY - 100, treeX + 50, treeY - 30), paint);
        canvas.drawOval(new RectF(treeX - 15, treeY - 120, treeX + 40, treeY - 50), paint);

        // Еще одно дерево поменьше
        float tree2X = 150;
        float tree2Y = getHeight() / 2 + 60;

        // Ствол второго дерева
        paint.setColor(Color.parseColor("#8B4513"));
        canvas.drawRect(tree2X, tree2Y, tree2X + 20, tree2Y + 80, paint);

        // Крона второго дерева
        paint.setColor(Color.parseColor("#229954"));
        canvas.drawOval(new RectF(tree2X - 25, tree2Y - 50, tree2X + 45, tree2Y + 10), paint);
        canvas.drawOval(new RectF(tree2X - 15, tree2Y - 70, tree2X + 35, tree2Y - 20), paint);
    }
}