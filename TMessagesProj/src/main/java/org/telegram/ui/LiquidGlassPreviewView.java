package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * Live preview for Liquid Glass settings. The colourful chat-like pattern is
 * drawn first, then redrawn blurred inside the glass capsule, search circle
 * and message bubble, so the blur visibly captures the content behind it.
 * Every setter invalidates immediately: blur, search toggle, bubble radius
 * and message text size all change on screen while the control moves.
 */
public class LiquidGlassPreviewView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int blur = 50;
    private int bubbleRadius = 18;
    private int fontSize = 17;
    private boolean searchShown = true;

    public LiquidGlassPreviewView(Context context) {
        super(context);
    }

    public void setBlur(int value) { blur = value; invalidate(); }
    public void setBubbleRadius(int value) { bubbleRadius = value; invalidate(); }
    public void setFontSize(int value) { fontSize = value; invalidate(); }
    public void setSearchShown(boolean shown) { searchShown = shown; invalidate(); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(dp(190), MeasureSpec.EXACTLY));
    }

    private void drawPattern(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF2AABEE);
        canvas.drawRect(0, 0, w, h, paint);
        int[] colors = {0xFFFF5A8A, 0xFFFFB020, 0xFF34C759, 0xFFAF52DE, 0xFFFF6B35};
        for (int i = 0; i < colors.length; i++) {
            paint.setColor(colors[i]);
            canvas.drawCircle(dp(36 + i * 72), dp(44 + (i % 3) * 52), dp(34), paint);
        }
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(dp(15));
        for (int i = 0; i < 5; i++) {
            canvas.drawText("KiwGram  Obrolan  Halo!", dp(18), dp(34 + i * 36), paint);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        drawPattern(canvas);
        RectF bubble = new RectF(dp(16), dp(14), w * 0.72f, dp(72));
        RectF capsule = new RectF(dp(16), h - dp(76), searchShown ? w - dp(88) : w - dp(16), h - dp(16));
        float cx = w - dp(46);
        float cy = capsule.centerY();
        Path clip = new Path();
        clip.addRoundRect(bubble, dp(bubbleRadius), dp(bubbleRadius), Path.Direction.CW);
        clip.addRoundRect(capsule, dp(30), dp(30), Path.Direction.CW);
        if (searchShown) {
            clip.addCircle(cx, cy, dp(30), Path.Direction.CW);
        }
        canvas.save();
        canvas.clipPath(clip);
        float radius = Math.max(1f, blur * getResources().getDisplayMetrics().density / 3f);
        paint.setMaskFilter(new BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL));
        drawPattern(canvas);
        paint.setMaskFilter(null);
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(50 + blur);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setAlpha(255);
        canvas.restore();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(0x66FFFFFF);
        canvas.drawRoundRect(bubble, dp(bubbleRadius), dp(bubbleRadius), paint);
        canvas.drawRoundRect(capsule, dp(30), dp(30), paint);
        if (searchShown) {
            canvas.drawCircle(cx, cy, dp(30), paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF111111);
        paint.setTextSize(dp(fontSize));
        canvas.drawText("Halo KiwGram", bubble.left + dp(14), bubble.centerY() + dp(6), paint);
        String[] tabs = {"Obrolan", "Kontak", "Pengaturan", "Profil"};
        paint.setTextSize(dp(11));
        paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < tabs.length; i++) {
            float x = capsule.left + capsule.width() * (i + 0.5f) / tabs.length;
            canvas.drawText(tabs[i], x, capsule.centerY() + dp(4), paint);
        }
        paint.setTextAlign(Paint.Align.LEFT);
        if (searchShown) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            canvas.drawCircle(cx - dp(3), cy - dp(3), dp(9), paint);
            canvas.drawLine(cx + dp(4), cy + dp(4), cx + dp(12), cy + dp(12), paint);
        }
    }
}
