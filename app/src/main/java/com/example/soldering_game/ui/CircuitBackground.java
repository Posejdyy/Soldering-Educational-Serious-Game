package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Random;

/** Dekoracyjne tło w stylu płytki drukowanej (losowe ścieżki i przelotki, stałe dla danego seed). */
public final class CircuitBackground {

    private static final int TRACE_COUNT = 28;
    private static final float GRID = 60f;

    private final float[] segments = new float[TRACE_COUNT * 4];
    private final float[] vias = new float[TRACE_COUNT * 2];
    private final Paint tracePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint viaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CircuitBackground(float width, float height, long seed) {
        Random random = new Random(seed);
        int cols = (int) (width / GRID);
        int rows = (int) (height / GRID);
        for (int i = 0; i < TRACE_COUNT; i++) {
            float x = random.nextInt(cols + 1) * GRID;
            float y = random.nextInt(rows + 1) * GRID;
            float length = (1 + random.nextInt(4)) * GRID * (random.nextBoolean() ? 1f : -1f);
            boolean horizontal = random.nextBoolean();
            segments[i * 4] = x;
            segments[i * 4 + 1] = y;
            segments[i * 4 + 2] = horizontal ? x + length : x;
            segments[i * 4 + 3] = horizontal ? y : y + length;
            vias[i * 2] = segments[i * 4 + 2];
            vias[i * 2 + 1] = segments[i * 4 + 3];
        }
        tracePaint.setStyle(Paint.Style.STROKE);
        tracePaint.setStrokeWidth(8f);
        tracePaint.setStrokeCap(Paint.Cap.ROUND);
        tracePaint.setColor(0x33C9A24B);
        viaPaint.setStyle(Paint.Style.FILL);
        viaPaint.setColor(0x44C9A24B);
    }

    public void draw(Canvas canvas) {
        canvas.drawColor(Palette.BACKGROUND);
        canvas.drawLines(segments, tracePaint);
        for (int i = 0; i < TRACE_COUNT; i++) {
            canvas.drawCircle(vias[i * 2], vias[i * 2 + 1], 14f, viaPaint);
        }
    }
}
