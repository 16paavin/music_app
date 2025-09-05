package com.example.music_wangfengcheng.playmusic;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.music_wangfengcheng.R;

public class MyView extends View {
    private Bitmap mBitmap;
    private Paint mPaint;
    private Matrix mMatrix;
    private float mRotation = 0;
    private long mLastUpdateTime = 0;
    private static final float ROTATION_SPEED = 60f;
    private float mScale = 1.0f;

    public MyView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setFilterBitmap(true);
        mPaint.setDither(true);

        mBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.recordbackground);

        mMatrix = new Matrix();

        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    public void setBitmap(Bitmap bitmap) {
        this.mBitmap = bitmap;
        calculateScale();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        calculateScale();
    }

    private void calculateScale() {
        if (mBitmap == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }

        int viewWidth = getWidth();
        int viewHeight = getHeight();
        int bitmapWidth = mBitmap.getWidth();
        int bitmapHeight = mBitmap.getHeight();

        float widthRatio = (float) viewWidth / bitmapWidth;
        float heightRatio = (float) viewHeight / bitmapHeight;
        mScale = Math.min(widthRatio, heightRatio);

    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        long currentTime = System.currentTimeMillis();
        if (mLastUpdateTime != 0) {
            float deltaTime = (currentTime - mLastUpdateTime) / 1000f;
            mRotation += ROTATION_SPEED * deltaTime;
            mRotation %= 360;
        }
        mLastUpdateTime = currentTime;

        int width = getWidth();
        int height = getHeight();
        float radius = Math.min(width, height) / 2f;

        Path path = new Path();
        path.addCircle(width / 2f, height / 2f, radius, Path.Direction.CW);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            canvas.setDrawFilter(new android.graphics.PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
        }

        canvas.clipPath(path);

        mMatrix.reset();
        mMatrix.postScale(mScale, mScale);
        float scaledWidth = mBitmap.getWidth() * mScale;
        float scaledHeight = mBitmap.getHeight() * mScale;
        mMatrix.postTranslate(-scaledWidth / 2f, -scaledHeight / 2f);
        mMatrix.postRotate(mRotation);
        mMatrix.postTranslate(width / 2f, height / 2f);

        canvas.drawBitmap(mBitmap, mMatrix, mPaint);

        invalidate();
    }
}