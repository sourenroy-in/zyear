package app.zyear;

import android.content.*;
import android.graphics.*;
import android.view.View;

class Preview extends View {
  Bitmap b, old;
  boolean busy, dirty, fadeNext;
  float a = 1;

  Preview(Context c) {
    super(c);
  }

  void update() {
    update(true);
  }

  void update(boolean fade) {
    fadeNext = fade;
    if (busy) {
      dirty = true;
      return;
    }
    busy = true;
    dirty = false;
    new Thread() {
      public void run() {
        final Bitmap n = Wall.draw(getContext());
        post(
            new Runnable() {
              public void run() {
                old = b;
                b = n;
                busy = false;
                if (old != null && fadeNext) {
                  android.animation.ValueAnimator v = android.animation.ValueAnimator.ofFloat(0, 1);
                  v.setDuration(220);
                  v.addUpdateListener(
                      new android.animation.ValueAnimator.AnimatorUpdateListener() {
                        public void onAnimationUpdate(android.animation.ValueAnimator x) {
                          a = (Float) x.getAnimatedValue();
                          invalidate();
                        }
                      });
                  a = 0;
                  v.start();
                } else a = 1;
                invalidate();
                if (dirty) update(fadeNext);
              }
            });
      }
    }.start();
  }

  protected void onDraw(Canvas g) {
    if (b == null) return;
    if (old != null && a < 1) {
      paint(g, old, 255);
      paint(g, b, (int) (a * 255));
    } else paint(g, b, 255);
  }

  void paint(Canvas g, Bitmap b, int alpha) {
    float d = getResources().getDisplayMetrics().density,
        k = Math.min((getWidth() - 8 * d) / b.getWidth(), (getHeight() - 8 * d) / b.getHeight());
    float w = b.getWidth() * k,
        h = b.getHeight() * k,
        x = (getWidth() - w) / 2,
        y = (getHeight() - h) / 2,
        r = w * .09f;
    RectF f = new RectF(x, y, x + w, y + h);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    Matrix m = new Matrix();
    m.setScale(k, k);
    m.postTranslate(x, y);
    BitmapShader s = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
    s.setLocalMatrix(m);
    p.setShader(s);
    p.setAlpha(alpha);
    g.drawRoundRect(f, r, r, p);
    p.setShader(null);
    p.setColor(0x88999999);
    p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(w * .2f);
    g.drawText("12:00", x + w / 2, y + h * .2f, p);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(2 * d);
    p.setColor(0xFF6B604A);
    g.drawRoundRect(f, r, r, p);
  }
}
