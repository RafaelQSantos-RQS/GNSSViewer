package com.example.gnssviewer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Random;

public class StarryBackgroundView extends View {
    private Paint starPaint;
    private LinearGradient backgroundGradient;
    private PointF[] stars;
    private float[] starSizes;
    private static final int NUM_STARS = 150;

    public StarryBackgroundView(Context context) {
        super(context);
        init();
    }

    public StarryBackgroundView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StarryBackgroundView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        starPaint.setColor(Color.WHITE);
        starPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        int[] colors = {0xFF0d0d2b, 0xFF191947, 0xFF000000};
        backgroundGradient = new LinearGradient(0, 0, 0, h, colors, null, Shader.TileMode.CLAMP);

        Random random = new Random();
        stars = new PointF[NUM_STARS];
        starSizes = new float[NUM_STARS];
        for (int i = 0; i < NUM_STARS; i++) {
            stars[i] = new PointF(random.nextInt(w), random.nextInt(h));
            starSizes[i] = random.nextFloat() * 2.5f + 1;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (backgroundGradient != null) {
            Paint bgPaint = new Paint();
            bgPaint.setShader(backgroundGradient);
            canvas.drawRect(0, 0, getWidth(), getHeight(), bgPaint);
        }

        if (stars != null) {
            for (int i = 0; i < NUM_STARS; i++) {
                canvas.drawCircle(stars[i].x, stars[i].y, starSizes[i], starPaint);
            }
        }
    }
}
