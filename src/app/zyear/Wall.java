package app.zyear;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.util.Calendar;

class Wall {
  static final String[] SHAPES = {
    "Dot",
    "Square",
    "Star",
    "Plus",
    "Heart",
    "Diamond",
    "Triangle",
    "Hexagon",
    "X cross",
    "Rounded square"
  };
  static final String[] KEYS = {"past", "today", "future", "quote"};
  static final int[] DEF = {0xFFFFFFFF, 0xFFFF4136, 0xFF333333, 0xFFDDDDDD};

  static int color(Context c, int i) {
    return c.getSharedPreferences("s", 0).getInt(KEYS[i], DEF[i]);
  }

  static void shape(Canvas g, Paint p, int s, float x, float y, float r) {
    if (s == 0) g.drawCircle(x, y, r, p);
    else if (s == 1) g.drawRect(x - r * .9f, y - r * .9f, x + r * .9f, y + r * .9f, p);
    else if (s == 9) g.drawRoundRect(x - r, y - r, x + r, y + r, r * .45f, r * .45f, p);
    else {
      Path q = new Path();
      if (s == 4) {
        q.moveTo(x, y + r);
        q.cubicTo(x - r * 1.7f, y - r * .1f, x - r * .8f, y - r * 1.4f, x, y - r * .45f);
        q.cubicTo(x + r * .8f, y - r * 1.4f, x + r * 1.7f, y - r * .1f, x, y + r);
        q.close();
        g.drawPath(q, p);
        return;
      }
      if (s >= 5 && s <= 7) {
        int n = s == 5 ? 4 : s == 6 ? 3 : 6;
        for (int i = 0; i < n; i++) {
          double t = 2 * Math.PI * i / n - Math.PI / 2;
          float px = x + r * 1.15f * (float) Math.cos(t), py = y + r * 1.15f * (float) Math.sin(t);
          if (i == 0) q.moveTo(px, py);
          else q.lineTo(px, py);
        }
        q.close();
        g.drawPath(q, p);
        return;
      }
      if (s == 2) {
        for (int i = 0; i < 10; i++) {
          double a = Math.PI * (i / 5.0 - .5);
          float d = i % 2 == 0 ? r * 1.2f : r * .55f;
          float px = x + d * (float) Math.cos(a), py = y + d * (float) Math.sin(a);
          if (i == 0) q.moveTo(px, py);
          else q.lineTo(px, py);
        }
      } else {
        float a = r * .35f;
        float[] v = {
          -a, -r, a, -r, a, -a, r, -a, r, a, a, a, a, r, -a, r, -a, a, -r, a, -r, -a, -a, -a
        };
        q.moveTo(x + v[0], y + v[1]);
        for (int i = 2; i < v.length; i += 2) q.lineTo(x + v[i], y + v[i + 1]);
      }
      q.close();
      if (s == 8) {
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setRotate(45, x, y);
        q.transform(m);
      }
      g.drawPath(q, p);
    }
  }

  static int num(int y, int m, int d) {
    Calendar c = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
    c.clear();
    c.set(y, m, d);
    return (int) (c.getTimeInMillis() / 86400000L);
  }

  static synchronized Bitmap draw(Context c) {
    DisplayMetrics m = new DisplayMetrics();
    ((WindowManager) c.getSystemService(Context.WINDOW_SERVICE))
        .getDefaultDisplay()
        .getRealMetrics(m);
    int w = Math.min(m.widthPixels, m.heightPixels), h = Math.max(m.widthPixels, m.heightPixels);
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas g = new Canvas(b);
    g.drawColor(Color.BLACK);
    Calendar now = Calendar.getInstance();
    SharedPreferences sp = c.getSharedPreferences("s", 0);
    int sh = sp.getInt("shape", 0);
    boolean hollow = sp.getInt("hollow", 0) == 1;
    int mode = sp.getInt("mode", 0);
    int y0 = now.get(Calendar.YEAR),
        mo = now.get(Calendar.MONTH),
        dm = now.get(Calendar.DAY_OF_MONTH);
    int today = num(y0, mo, dm);
    int cols = 14,
        total = now.getActualMaximum(Calendar.DAY_OF_YEAR),
        day = now.get(Calendar.DAY_OF_YEAR),
        skip = 0;
    String text = null;
    if (mode == 1) {
      cols = 7;
      total = now.getActualMaximum(Calendar.DAY_OF_MONTH);
      day = dm;
      skip = (num(y0, mo, 1) + 3) % 7;
    } else if (mode == 2) {
      int from = sp.getInt("gs", today), to = sp.getInt("ge", today + 29);
      total = to - from + 1;
      day = today - from + 1;
      String n = sp.getString("gn", "Goal");
      text =
          n
              + "  \u00b7  "
              + (day < 1
                  ? "starts in " + (1 - day) + "d"
                  : day > total ? "finished" : (total - day + 1) + "d left");
    } else if (mode == 3) {
      int ev = sp.getInt("ev", today + 30);
      String n = sp.getString("en", "Event");
      if (ev >= today) {
        int from = Math.min(sp.getInt("es", today), today);
        total = ev - from + 1;
        day = today - from + 1;
        text = n + (ev == today ? " is today" : " in " + (ev - today) + "d");
      } else {
        Calendar e = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        e.setTimeInMillis(ev * 86400000L);
        int em = e.get(Calendar.MONTH), ed = e.get(Calendar.DAY_OF_MONTH), next = num(y0, em, ed);
        if (next < today) next = num(y0 + 1, em, ed);
        int last = num(next == num(y0, em, ed) ? y0 - 1 : y0, em, ed);
        if (next == today) last = num(y0 - 1, em, ed);
        total = next - last;
        day = today - last;
        if (next == today) day = total;
        text = n + "  \u00b7  " + (today - ev) + "d since, next in " + (next - today) + "d";
      }
    } else if (mode == 4) {
      cols = 52;
      total = 80 * 52;
      int born = sp.getInt("born", num(2000, 0, 1));
      day = Math.max(1, (today - born) / 7 + 1);
      text = "Week " + day + " of " + total + " (80 years)";
    }
    int bt = sp.getInt("bgtype", 0),
        b1 = sp.getInt("bg1", 0xFF000000),
        b2 = sp.getInt("bg2", 0xFF1B1530);
    g.drawColor(b1);
    if (bt == 1) {
      Paint gp = new Paint();
      gp.setShader(new LinearGradient(0, 0, w, h, b1, b2, Shader.TileMode.CLAMP));
      g.drawRect(0, 0, w, h, gp);
    }
    if (bt == 2) {
      Bitmap ph = photo(c, h);
      if (ph != null) {
        Matrix mx = new Matrix();
        try {
          int o =
              new android.media.ExifInterface(c.getFilesDir() + "/bg")
                  .getAttributeInt("Orientation", 1);
          mx.postRotate(o == 6 ? 90 : o == 3 ? 180 : o == 8 ? 270 : 0);
        } catch (java.io.IOException e) {
        }
        RectF rf = new RectF(0, 0, ph.getWidth(), ph.getHeight());
        mx.mapRect(rf);
        float k2 = Math.max(w / rf.width(), h / rf.height());
        mx.postTranslate(-rf.left, -rf.top);
        mx.postScale(k2, k2);
        mx.postTranslate((w - rf.width() * k2) / 2, (h - rf.height() * k2) / 2);
        g.drawBitmap(ph, mx, new Paint(Paint.FILTER_BITMAP_FLAG));
        g.drawColor((sp.getInt("dim", 45) * 255 / 100) << 24);
      }
    }
    String stats =
        text != null
            ? text
            : Math.max(0, total - day + 1) + "d left  \u00b7  " + (day * 100 / total) + "%";
    int hc = sp.getInt("hc", 1), fc = sp.getInt("fc", 3);
    String auto =
        mode == 0
            ? "" + y0
            : mode == 1
                ? new java.text.SimpleDateFormat("MMMM yyyy").format(now.getTime())
                : mode == 2
                    ? sp.getString("gn", "Goal")
                    : mode == 3 ? sp.getString("en", "Event") : "My life in weeks";
    float ts = (50 + sp.getInt("tsize", 50)) / 100f,
        gap = w * (.01f + .0008f * sp.getInt("space", 40));
    java.util.List<android.text.StaticLayout>
        up = new java.util.ArrayList<android.text.StaticLayout>(),
        down = new java.util.ArrayList<android.text.StaticLayout>();
    if (hc != 0)
      (sp.getInt("hpos", 0) == 0 ? up : down)
          .add(
              block(
                  c, hc == 2 ? sp.getString("htext", "Make today count") : auto, w * .06f * ts, w));
    java.util.List<android.text.StaticLayout> foot = sp.getInt("fpos", 1) == 0 ? up : down;
    if (fc == 1 || fc == 3) foot.add(block(c, stats, w * .038f * ts, w));
    if (fc >= 2) {
      String[] q = Quotes.get(c, sp.getInt("qlen", 2));
      foot.add(block(c, "\u201c" + q[0] + "\u201d\n\u2014 " + q[1], w * .034f * ts, w));
    }
    float th = 0;
    for (android.text.StaticLayout f : up) th += f.getHeight() + gap;
    for (android.text.StaticLayout f : down) th += f.getHeight() + gap;
    int rows = (total + skip + cols - 1) / cols;
    float cell = Math.max(2, Math.min(w * (cols == 7 ? .7f : .76f) / cols, (h * .60f - th) / rows));
    float lo = h * .10f, hi = Math.max(lo, h * .95f - th - rows * cell);
    float x = (w - cell * cols) / 2, y = lo + (hi - lo) * sp.getInt("pos", 70) / 100f;
    for (android.text.StaticLayout f : up) {
      g.save();
      g.translate(w * .08f, y);
      f.draw(g);
      g.restore();
      y += f.getHeight() + gap;
    }
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    for (int i = 0; i < total; i++) {
      int st = i + 1 < day ? 0 : i + 1 == day ? 1 : 2, j = i + skip;
      float cx = x + (j % cols + .5f) * cell, cy = y + (j / cols + .5f) * cell;
      String em = sp.getString("e" + st, "");
      p.setColor(color(c, st));
      p.setStrokeWidth(cell * .09f);
      if (em.length() > 0) {
        p.setStyle(Paint.Style.FILL);
        p.setAlpha(st == 2 ? 90 : 255);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(cell * .68f);
        g.drawText(em, cx, cy - (p.ascent() + p.descent()) / 2, p);
      } else {
        p.setStyle(hollow && st != 1 ? Paint.Style.STROKE : Paint.Style.FILL);
        shape(g, p, sh, cx, cy, cell * .38f);
      }
    }
    y += rows * cell + gap;
    for (android.text.StaticLayout f : down) {
      g.save();
      g.translate(w * .08f, y);
      f.draw(g);
      g.restore();
      y += f.getHeight() + gap;
    }
    return b;
  }

  static Bitmap cached;
  static long stamp;

  static Bitmap photo(Context c, int h) {
    java.io.File f = new java.io.File(c.getFilesDir(), "bg");
    if (!f.exists()) return null;
    if (cached == null || stamp != f.lastModified()) {
      BitmapFactory.Options o = new BitmapFactory.Options();
      o.inJustDecodeBounds = true;
      BitmapFactory.decodeFile(f.getPath(), o);
      int n = 1;
      while (Math.max(o.outWidth, o.outHeight) / n > h * 2) n *= 2;
      o = new BitmapFactory.Options();
      o.inSampleSize = n;
      cached = BitmapFactory.decodeFile(f.getPath(), o);
      stamp = f.lastModified();
    }
    return cached;
  }

  static android.text.StaticLayout block(Context c, String s, float size, int w) {
    SharedPreferences sp = c.getSharedPreferences("s", 0);
    android.text.TextPaint t = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
    t.setColor(color(c, 3));
    t.setTextSize(size);
    String[] f = {"sans-serif-light", "sans-serif", "serif", "monospace"};
    t.setTypeface(
        Typeface.create(
            f[sp.getInt("font", 0)],
            (sp.getBoolean("bold", false) ? 1 : 0) + (sp.getBoolean("italic", false) ? 2 : 0)));
    if (sp.getBoolean("shadow", false)) t.setShadowLayer(size * .2f, 0, size * .08f, 0xFF000000);
    if (sp.getBoolean("caps", false)) s = s.toUpperCase();
    android.text.Layout.Alignment[] al = {
      android.text.Layout.Alignment.ALIGN_NORMAL,
      android.text.Layout.Alignment.ALIGN_CENTER,
      android.text.Layout.Alignment.ALIGN_OPPOSITE
    };
    return new android.text.StaticLayout(
        s, t, (int) (w * .84f), al[sp.getInt("align", 1)], 1.15f, 0, false);
  }

  /** Stops daily updates and, if asked, puts the phone's default wallpaper back. */
  static boolean restoreDefault(Context c) {
    try {
      int where = c.getSharedPreferences("s", 0).getInt("where", 0);
      WallpaperManager.class
          .getMethod("clear", int.class)
          .invoke(WallpaperManager.getInstance(c), liveIsOurs(c) ? 3 : new int[] {2, 1, 3}[where]);
      return true;
    } catch (Exception e) {
      android.util.Log.e("zyear", "restore failed", e);
      return false;
    }
  }

  static boolean liveIsOurs(Context c) {
    android.app.WallpaperInfo info = WallpaperManager.getInstance(c).getWallpaperInfo();
    return info != null && info.getPackageName().equals(c.getPackageName());
  }

  static void stopUpdates(Context c) {
    PendingIntent pi =
        PendingIntent.getBroadcast(
            c,
            0,
            new Intent(c, Refresh.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pi);
    c.getSharedPreferences("s", 0).edit().putBoolean("on", false).apply();
  }

  static boolean set(Context c) {
    try {
      Object wm = WallpaperManager.getInstance(c);
      WallpaperManager.class
          .getMethod("setBitmap", Bitmap.class, Rect.class, boolean.class, int.class)
          .invoke(
              wm,
              draw(c),
              null,
              false,
              new int[] {2, 1, 3}[c.getSharedPreferences("s", 0).getInt("where", 0)]);
      return true;
    } catch (Exception e) {
      android.util.Log.e("zyear", "set failed", e);
      return false;
    }
  }

  static void schedule(Context c) {
    Calendar n = Calendar.getInstance();
    n.add(Calendar.DAY_OF_YEAR, 1);
    n.set(Calendar.HOUR_OF_DAY, 0);
    n.set(Calendar.MINUTE, 0);
    n.set(Calendar.SECOND, 5);
    long at = n.getTimeInMillis();
    PendingIntent pi =
        PendingIntent.getBroadcast(
            c,
            0,
            new Intent(c, Refresh.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    AlarmManager a = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    try {
      a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
    } catch (SecurityException e) {
      a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
    }
  }
}
