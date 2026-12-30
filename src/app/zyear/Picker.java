package app.zyear;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.text.*;
import android.view.*;
import android.widget.*;

class Picker {
  interface Done {
    void pick(int c);
  }

  static void show(Context c, int start, final Done done) {
    final float[] h = new float[3];
    Color.colorToHSV(start, h);
    final int[] cur = {start | 0xFF000000};
    final boolean[] busy = {false};
    final EditText hex = new EditText(c), rgb = new EditText(c);
    hex.setSingleLine();
    rgb.setSingleLine();
    final View swatch = new View(c);
    final View pad =
        new View(c) {
          Paint p = new Paint();

          protected void onDraw(Canvas g) {
            float w = getWidth(), ht = getHeight() * .8f;
            p.setShader(
                new ComposeShader(
                    new LinearGradient(
                        0, 0, 0, ht, Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP),
                    new LinearGradient(
                        0,
                        0,
                        w,
                        0,
                        Color.WHITE,
                        Color.HSVToColor(new float[] {h[0], 1, 1}),
                        Shader.TileMode.CLAMP),
                    PorterDuff.Mode.MULTIPLY));
            g.drawRect(0, 0, w, ht, p);
            int[] r = new int[7];
            for (int i = 0; i < 7; i++) r[i] = Color.HSVToColor(new float[] {i * 60 % 360, 1, 1});
            p.setShader(new LinearGradient(0, 0, w, 0, r, null, Shader.TileMode.CLAMP));
            g.drawRect(0, getHeight() * .86f, w, getHeight(), p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5);
            p.setColor(Color.GRAY);
            g.drawCircle(h[1] * w, (1 - h[2]) * ht, 18, p);
            g.drawCircle(h[0] / 360 * w, getHeight() * .93f, 18, p);
            p.setStyle(Paint.Style.FILL);
          }
        };
    final Runnable fields =
        new Runnable() {
          public void run() {
            busy[0] = true;
            int k = cur[0];
            swatch.setBackgroundColor(k);
            if (!hex.hasFocus()) hex.setText(String.format("#%06X", k & 0xFFFFFF));
            if (!rgb.hasFocus())
              rgb.setText(Color.red(k) + "," + Color.green(k) + "," + Color.blue(k));
            pad.invalidate();
            busy[0] = false;
          }
        };
    pad.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    pad.setOnTouchListener(
        new View.OnTouchListener() {
          boolean bar;

          public boolean onTouch(View v, MotionEvent e) {
            if (e.getAction() == 0) {
              bar = e.getY() > v.getHeight() * .82f;
              v.getParent().requestDisallowInterceptTouchEvent(true);
              hex.clearFocus();
              rgb.clearFocus();
            }
            float x = Math.max(0, Math.min(1, e.getX() / v.getWidth()));
            if (bar) h[0] = x * 359.9f;
            else {
              h[1] = x;
              h[2] = 1 - Math.max(0, Math.min(1, e.getY() / (v.getHeight() * .8f)));
            }
            cur[0] = Color.HSVToColor(h);
            fields.run();
            return true;
          }
        });
    class Typed implements TextWatcher {
      final boolean isHex;

      Typed(boolean x) {
        isHex = x;
      }

      public void beforeTextChanged(CharSequence a, int b, int d, int e) {}

      public void onTextChanged(CharSequence a, int b, int d, int e) {}

      public void afterTextChanged(Editable t) {
        if (busy[0]) return;
        String s = t.toString().trim();
        int k;
        if (isHex) {
          if (!s.matches("#?[0-9a-fA-F]{6}")) return;
          k = 0xFF000000 | Integer.parseInt(s.replace("#", ""), 16);
        } else {
          if (!s.matches("\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*\\d{1,3}")) return;
          String[] a = s.split("\\s*,\\s*");
          k =
              Color.rgb(
                  Math.min(255, Integer.parseInt(a[0])),
                  Math.min(255, Integer.parseInt(a[1])),
                  Math.min(255, Integer.parseInt(a[2])));
        }
        cur[0] = k;
        Color.colorToHSV(k, h);
        fields.run();
      }
    }
    hex.addTextChangedListener(new Typed(true));
    rgb.addTextChangedListener(new Typed(false));
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(1);
    l.setPadding(40, 20, 40, 0);
    l.addView(pad, -1, (int) (220 * c.getResources().getDisplayMetrics().density));
    l.addView(swatch, -1, 60);
    TextView a = new TextView(c);
    a.setText("HEX");
    l.addView(a);
    l.addView(hex);
    TextView b = new TextView(c);
    b.setText("RGB (red,green,blue)");
    l.addView(b);
    l.addView(rgb);
    fields.run();
    ScrollView sv = new ScrollView(c);
    sv.addView(l);
    new AlertDialog.Builder(c)
        .setTitle("Pick a colour")
        .setView(sv)
        .setNegativeButton("Cancel", null)
        .setPositiveButton(
            "Use",
            new DialogInterface.OnClickListener() {
              public void onClick(DialogInterface d, int w) {
                done.pick(cur[0]);
              }
            })
        .show();
  }
}
