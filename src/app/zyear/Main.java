package app.zyear;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class Main extends Activity {
  int BG, CARD, GOLD, INK;
  boolean light;
  static final String[] ACCENTS = {"Gold", "Onyx", "Ivory", "Lime", "Sapphire", "Rose"};
  static final int[][] TONE = {
    {0xFFD8B978, 0xFF8A6A22},
    {0xFFC9CCD3, 0xFF222226},
    {0xFFF1E8D4, 0xFF75654A},
    {0xFFC6F135, 0xFF4E6B00},
    {0xFF7FA8FF, 0xFF2457C5},
    {0xFFF2A0B0, 0xFFAD3352}
  };
  // name, background, past, today, future, text
  static final Object[][] THEMES = {
    {"Default", 0xFF000000, 0xFFFFFFFF, 0xFFFF4136, 0xFF333333, 0xFFDDDDDD},
    {"Onyx", 0xFF000000, 0xFFEDEDED, 0xFFD8B978, 0xFF2A2A2A, 0xFFF2EEE6},
    {"Ivory", 0xFFF6F2EA, 0xFF4A4540, 0xFFB4532A, 0xFFD9D2C5, 0xFF2B2723},
    {"Champagne", 0xFF15120D, 0xFFD8B978, 0xFFFFF3D6, 0xFF332B1E, 0xFFEADBB8},
    {"Sapphire", 0xFF07101F, 0xFF5B8DEF, 0xFFBFD6FF, 0xFF17243D, 0xFFDCE7FF},
    {"Emerald", 0xFF06140F, 0xFF2FA878, 0xFFA6F4CF, 0xFF12301F, 0xFFD7F5E6},
    {"Ruby", 0xFF17070A, 0xFFC0394B, 0xFFFF9AA6, 0xFF37131A, 0xFFFFE0E4},
    {"Amethyst", 0xFF100A1C, 0xFF8F6ADB, 0xFFE0CCFF, 0xFF261B3E, 0xFFEDE3FF},
    {"Rose gold", 0xFF1A1012, 0xFFD99A8B, 0xFFFFD9CF, 0xFF3A2428, 0xFFFFE9E4},
    {"Graphite", 0xFF1C1C1F, 0xFF77777D, 0xFFFFFFFF, 0xFF333338, 0xFFD0D0D4},
    {"Amber", 0xFF191000, 0xFFFF9F1C, 0xFFFFD166, 0xFF382800, 0xFFFFE8B8},
    {"Midnight", 0xFF090B1C, 0xFF4453C9, 0xFFAAB4FF, 0xFF1B1F3D, 0xFFDDE1FF},
    {"Forest", 0xFF0A1308, 0xFF5E8C3A, 0xFFC8F08F, 0xFF1D2B16, 0xFFE6F5D5},
    {"Copper", 0xFF170D07, 0xFFB87333, 0xFFFFC48A, 0xFF33200F, 0xFFFFE6CF},
    {"Lavender", 0xFFF3ECFA, 0xFF9B7BC4, 0xFF5B2A8C, 0xFFDDD0EC, 0xFF3B2557},
    {"Snow", 0xFFF7F7F9, 0xFF8A8F99, 0xFFE5484D, 0xFFDCDDE2, 0xFF25272D},
    {"Sand", 0xFFFFF5E1, 0xFFD99A3D, 0xFF9A4D00, 0xFFEBDCBB, 0xFF4A3213},
    {"Mint", 0xFFEEF9F3, 0xFF5DBB8A, 0xFF12724A, 0xFFCFE9DC, 0xFF134330},
    {"Sky", 0xFFEDF6FF, 0xFF6FAEE8, 0xFF0B62B5, 0xFFCDE1F4, 0xFF0E3557},
    {"Blush", 0xFFFFF0F1, 0xFFE58C98, 0xFFC0243F, 0xFFF5D3D7, 0xFF5A1F2A},
    {"Noir", 0xFF000000, 0xFFFFFFFF, 0xFF8E8E93, 0xFF222222, 0xFFFFFFFF},
    {"Neon", 0xFF07000F, 0xFF00F5D4, 0xFFFF2BD6, 0xFF201035, 0xFFEFFFFC},
    {"Lime", 0xFF101200, 0xFFA8B820, 0xFFE8FF4D, 0xFF262A08, 0xFFF4FFC0},
    {"Teal", 0xFF021413, 0xFF159A93, 0xFF75F0E6, 0xFF0C302E, 0xFFD0F7F4},
    {"Sunset", 0xFF1D0B17, 0xFFFF7A59, 0xFFFFE16A, 0xFF402033, 0xFFFFE3D8}
  };
  static final String[] MODES = {"Year", "Month", "Goal", "Life event", "Life in weeks"},
      TABS = {"Calendar", "Theme", "Backdrop", "Symbols", "Text", "Settings"};
  static final int[] SWATCH = {
    0xFFFFFFFF,
    0xFFD8B978,
    0xFFFF453A,
    0xFFFF9F0A,
    0xFF32D74B,
    0xFF64D2FF,
    0xFF0A84FF,
    0xFFBF5AF2,
    0xFF3A3A3C
  };
  SharedPreferences sp;
  Preview v;
  LinearLayout panel, bar;
  int tab, target;
  ScrollView scroll;

  int dp(int n) {
    return (int) (n * getResources().getDisplayMetrics().density);
  }

  GradientDrawable shape(int fill, int stroke) {
    GradientDrawable d = new GradientDrawable();
    d.setColor(fill);
    d.setCornerRadius(dp(22));
    d.setStroke(dp(1) + 1, stroke);
    return d;
  }

  void refresh() {
    java.util.List<Integer> xs = new ArrayList<Integer>();
    for (int i = 0; i < panel.getChildCount(); i++)
      if (panel.getChildAt(i) instanceof HorizontalScrollView)
        xs.add(panel.getChildAt(i).getScrollX());
    v.update();
    panel();
    int k = 0;
    for (int i = 0; i < panel.getChildCount() && k < xs.size(); i++)
      if (panel.getChildAt(i) instanceof HorizontalScrollView) {
        final View h = panel.getChildAt(i);
        final int x = xs.get(k++);
        h.post(
            new Runnable() {
              public void run() {
                h.scrollTo(x, 0);
              }
            });
      }
  }

  void go(int n) {
    if (n == tab || n < 0 || n >= TABS.length) return;
    int dir = n > tab ? 1 : -1;
    tab = n;
    panel();
    scroll.scrollTo(0, 0);
    panel.animate().cancel();
    panel.setTranslationX(dir * panel.getWidth() * .6f);
    panel.setAlpha(0);
    panel
        .animate()
        .translationX(0)
        .alpha(1)
        .setDuration(280)
        .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
  }

  void put(String k, int n) {
    sp.edit().putInt(k, n).apply();
    refresh();
  }

  LinearLayout row() {
    HorizontalScrollView h = new HorizontalScrollView(this);
    h.setHorizontalScrollBarEnabled(false);
    LinearLayout l = new LinearLayout(this);
    h.addView(l);
    panel.addView(h);
    return l;
  }

  void label(String s) {
    TextView t = new TextView(this);
    t.setText(s.toUpperCase());
    t.setTextColor(GOLD);
    t.setTextSize(11);
    t.setLetterSpacing(.2f);
    t.setPadding(dp(4), dp(14), 0, dp(8));
    panel.addView(t);
  }

  void press(View view) {
    view.setOnTouchListener(
        new View.OnTouchListener() {
          public boolean onTouch(View v, MotionEvent e) {
            boolean down =
                e.getAction() == MotionEvent.ACTION_DOWN
                    || e.getAction() == MotionEvent.ACTION_MOVE;
            v.animate().scaleX(down ? .95f : 1).scaleY(down ? .95f : 1).setDuration(90);
            return false;
          }
        });
  }

  TextView chip(ViewGroup to, String s, boolean on, final Runnable r) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextColor(on ? INK : 0xFF8A867E);
    t.setGravity(17);
    t.setBackground(shape(CARD, on ? GOLD : CARD));
    t.setPadding(dp(18), dp(11), dp(18), dp(11));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
    p.setMargins(0, 0, dp(8), 0);
    to.addView(t, p);
    press(t);
    t.setOnClickListener(
        new View.OnClickListener() {
          public void onClick(View x) {
            r.run();
          }
        });
    return t;
  }

  void options(String title, final String key, String[] names, int def) {
    label(title);
    LinearLayout l = row();
    for (int i = 0; i < names.length; i++) {
      final int n = i;
      chip(
          l,
          names[i],
          sp.getInt(key, def) == i,
          new Runnable() {
            public void run() {
              put(key, n);
            }
          });
    }
  }

  void flag(ViewGroup l, String name, final String key) {
    chip(
        l,
        name,
        sp.getBoolean(key, false),
        new Runnable() {
          public void run() {
            sp.edit().putBoolean(key, !sp.getBoolean(key, false)).apply();
            refresh();
          }
        });
  }

  void cell(LinearLayout grid, int i, View t) {
    if (i % 5 == 0) grid.addView(new LinearLayout(this));
    LinearLayout r = (LinearLayout) grid.getChildAt(grid.getChildCount() - 1);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(46), 1);
    p.setMargins(dp(3), dp(3), dp(3), dp(3));
    r.addView(t, p);
  }

  LinearLayout grid() {
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(1);
    panel.addView(l);
    return l;
  }

  void swatches(final String key, final int cur) {
    LinearLayout l = grid();
    for (int i = 0; i <= SWATCH.length; i++) {
      final boolean plus = i == SWATCH.length;
      final int col = plus ? CARD : SWATCH[i];
      TextView t = new TextView(this);
      t.setText(plus ? "+" : "");
      t.setTextColor(INK);
      t.setTextSize(20);
      t.setGravity(17);
      t.setBackground(shape(col, col == cur ? GOLD : 0xFF77736D));
      cell(l, i, t);
      t.setOnClickListener(
          new View.OnClickListener() {
            public void onClick(View x) {
              if (!plus) put(key, col);
              else
                Picker.show(
                    Main.this,
                    cur,
                    new Picker.Done() {
                      public void pick(int c) {
                        put(key, c);
                      }
                    });
            }
          });
    }
  }

  void shapes() {
    LinearLayout l = grid();
    for (int i = 0; i < Wall.SHAPES.length; i++) {
      final int n = i;
      View t =
          new View(this) {
            protected void onDraw(Canvas g) {
              Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
              p.setColor(INK);
              p.setStrokeWidth(dp(2));
              p.setStyle(sp.getInt("hollow", 0) == 1 ? Paint.Style.STROKE : Paint.Style.FILL);
              Wall.shape(g, p, n, getWidth() / 2f, getHeight() / 2f, dp(11));
            }
          };
      t.setBackground(shape(CARD, sp.getInt("shape", 0) == i ? GOLD : CARD));
      t.setContentDescription(Wall.SHAPES[i]);
      cell(l, i, t);
      t.setOnClickListener(
          new View.OnClickListener() {
            public void onClick(View x) {
              sp.edit().remove("e" + target).apply();
              put("shape", n);
            }
          });
    }
  }

  void emoji(String s) {
    java.text.BreakIterator it = java.text.BreakIterator.getCharacterInstance();
    it.setText(s = s.trim());
    int end = it.next();
    sp.edit()
        .putString("e" + target, s.length() <= 8 ? s : s.substring(0, Math.max(0, end)))
        .apply();
    refresh();
  }

  void slider(String title, final String key, int def) {
    label(title);
    SeekBar s = new SeekBar(this);
    s.setMax(100);
    s.setProgress(sp.getInt(key, def));
    panel.addView(s);
    s.getProgressDrawable().setColorFilter(GOLD, PorterDuff.Mode.SRC_IN);
    s.getThumb().setColorFilter(GOLD, PorterDuff.Mode.SRC_IN);
    s.setOnSeekBarChangeListener(
        new SeekBar.OnSeekBarChangeListener() {
          public void onProgressChanged(SeekBar a, int p, boolean u) {
            if (u) {
              sp.edit().putInt(key, p).apply();
              v.update(false);
            }
          }

          public void onStartTrackingTouch(SeekBar a) {}

          public void onStopTrackingTouch(SeekBar a) {}
        });
  }

  interface Got {
    void got(String s);
  }

  void ask(String title, String old, final Got g) {
    final EditText e = new EditText(this);
    e.setSingleLine();
    e.setText(old);
    new AlertDialog.Builder(this)
        .setTitle(title)
        .setView(e)
        .setNegativeButton("Cancel", null)
        .setPositiveButton(
            "Save",
            new DialogInterface.OnClickListener() {
              public void onClick(DialogInterface d, int w) {
                g.got(e.getText().toString());
              }
            })
        .show();
  }

  void date(String title, final String key, int def, final Runnable then) {
    Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    c.setTimeInMillis(sp.getInt(key, def) * 86400000L);
    DatePickerDialog d =
        new DatePickerDialog(
            this,
            new DatePickerDialog.OnDateSetListener() {
              public void onDateSet(DatePicker p, int y, int m, int day) {
                sp.edit().putInt(key, Wall.num(y, m, day)).apply();
                refresh();
                if (then != null) then.run();
              }
            },
            c.get(1),
            c.get(2),
            c.get(5));
    d.setMessage(title);
    d.show();
  }

  void rename(final String key, String def) {
    ask(
        "Name",
        sp.getString(key, def),
        new Got() {
          public void got(String s) {
            sp.edit().putString(key, s).apply();
            refresh();
          }
        });
  }

  void edit() {
    final int today = Quotes.today(), m = sp.getInt("mode", 0);
    if (m == 2)
      date(
          "Goal start",
          "gs",
          today,
          new Runnable() {
            public void run() {
              date(
                  "Goal end",
                  "ge",
                  today + 29,
                  new Runnable() {
                    public void run() {
                      if (sp.getInt("ge", today + 29) < sp.getInt("gs", today)) {
                        sp.edit().putInt("ge", sp.getInt("gs", today)).apply();
                        refresh();
                      }
                      rename("gn", "Goal");
                    }
                  });
            }
          });
    else if (m == 3)
      date(
          "Event date",
          "ev",
          today + 30,
          new Runnable() {
            public void run() {
              sp.edit().putInt("es", today).apply();
              refresh();
              rename("en", "Event");
            }
          });
    else date("Birth date", "born", Wall.num(2000, 0, 1), null);
  }

  void use(Object[] t) {
    sp.edit()
        .putString("theme", (String) t[0])
        .remove("e0")
        .remove("e1")
        .remove("e2")
        .putInt("bgtype", 0)
        .putInt("bg1", (Integer) t[1])
        .putInt("past", (Integer) t[2])
        .putInt("today", (Integer) t[3])
        .putInt("future", (Integer) t[4])
        .putInt("quote", (Integer) t[5])
        .apply();
    refresh();
  }

  void action(String text, Runnable r) {
    TextView t = chip(panel, text, true, r);
    LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) t.getLayoutParams();
    p.width = -1;
    p.setMargins(0, 0, 0, dp(8));
  }

  void confirm(String title, String message, final Runnable yes) {
    new AlertDialog.Builder(this)
        .setTitle(title)
        .setMessage(message)
        .setNegativeButton("Cancel", null)
        .setPositiveButton(
            "Yes",
            new DialogInterface.OnClickListener() {
              public void onClick(DialogInterface d, int w) {
                yes.run();
              }
            })
        .show();
  }

  void settings() {
    label("Appearance");
    LinearLayout a = row();
    String[] m = {"System", "Dark", "Light"};
    for (int i = 0; i < 3; i++) {
      final int n = i;
      chip(
          a,
          m[i],
          sp.getInt("appmode", 0) == i,
          new Runnable() {
            public void run() {
              sp.edit().putInt("appmode", n).apply();
              restyle();
            }
          });
    }
    label("App colour");
    LinearLayout l = grid();
    for (int i = 0; i < ACCENTS.length; i++) {
      final int n = i;
      TextView t = new TextView(this);
      t.setText(ACCENTS[i]);
      t.setTextSize(11);
      t.setGravity(17);
      t.setTextColor(TONE[i][light ? 1 : 0]);
      t.setBackground(shape(CARD, sp.getInt("accent", 0) == i ? GOLD : CARD));
      if (i % 3 == 0) l.addView(new LinearLayout(this));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
      p.setMargins(dp(3), dp(3), dp(3), dp(3));
      ((LinearLayout) l.getChildAt(l.getChildCount() - 1)).addView(t, p);
      t.setOnClickListener(
          new View.OnClickListener() {
            public void onClick(View x) {
              sp.edit().putInt("accent", n).apply();
              restyle();
            }
          });
    }
    options("Apply wallpaper to", "where", new String[] {"Lock screen", "Home screen", "Both"}, 0);
    label("Reset");
    action(
        "Reset theme to default",
        new Runnable() {
          public void run() {
            use(THEMES[0]);
          }
        });
    action(
        "Reset all app settings",
        new Runnable() {
          public void run() {
            confirm(
                "Reset the app?",
                "All settings and your photo are cleared. Daily updates stop until you set the"
                    + " wallpaper again.",
                new Runnable() {
                  public void run() {
                    int where = sp.getInt("where", 0);
                    Wall.stopUpdates(Main.this);
                    new java.io.File(getFilesDir(), "bg").delete();
                    sp.edit().clear().putInt("where", where).apply();
                    restyle();
                  }
                });
          }
        });
    action(
        "Restore default phone wallpaper",
        new Runnable() {
          public void run() {
            confirm(
                "Restore default wallpaper?",
                "zyear stops updating and your phone's default wallpaper returns.",
                new Runnable() {
                  public void run() {
                    Wall.stopUpdates(Main.this);
                    if (!Wall.restoreDefault(Main.this))
                      Toast.makeText(Main.this, "Please change the wallpaper in phone settings.", 1)
                          .show();
                  }
                });
          }
        });
    label("Removed automatically on uninstall");
    action(
        "Use live wallpaper",
        new Runnable() {
          public void run() {
            confirm(
                "Use live wallpaper?",
                "It disappears when you uninstall zyear. Lock screen support depends on your phone."
                    + " Choose Home and lock screen if offered.",
                new Runnable() {
                  public void run() {
                    Wall.stopUpdates(Main.this);
                    Wall.restoreDefault(Main.this);
                    startActivity(
                        new Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                            .putExtra(
                                android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                                new ComponentName(Main.this, LiveWall.class)));
                  }
                });
          }
        });
    label("Help");
    TextView h = new TextView(this);
    h.setTextColor(INK);
    h.setLineSpacing(0, 1.3f);
    h.setText(
        "1. Pick a calendar and a theme.\n"
            + "2. Fine-tune symbols and text.\n"
            + "3. Tap the button below to apply.\n"
            + "If it stops updating, set this app\u2019s battery use to Unrestricted.");
    panel.addView(h);
  }

  static final int[] ICONS = {
    app.zyear.R.drawable.cal,
    app.zyear.R.drawable.pal,
    app.zyear.R.drawable.img,
    app.zyear.R.drawable.sym,
    app.zyear.R.drawable.txt,
    app.zyear.R.drawable.set
  };

  void tabs() {
    for (int i = 0; i < bar.getChildCount(); i++) {
      TextView t = (TextView) bar.getChildAt(i);
      int c = i == tab ? GOLD : 0xFF85817A;
      t.setTextColor(c);
      t.getCompoundDrawables()[1].mutate().setTint(c);
    }
  }

  void panel() {
    panel.removeAllViews();
    if (tab == 5) {
      tabs();
      settings();
      return;
    }
    tabs();
    if (tab == 0) {
      options("Calendar", "mode", MODES, 0);
      int m = sp.getInt("mode", 0);
      if (m > 1) {
        label("Details");
        chip(
            row(),
            "Edit dates and name",
            true,
            new Runnable() {
              public void run() {
                edit();
              }
            });
      }
    }
    if (tab == 1) {
      label("Signature themes");
      LinearLayout l = null;
      for (int i = 0; i < THEMES.length; i++) {
        if (i % 3 == 0) {
          l = new LinearLayout(this);
          panel.addView(l);
        }
        final Object[] t = THEMES[i];
        TextView b = new TextView(this);
        b.setText("\u25cf \u25cf \u25cf\n" + t[0]);
        b.setGravity(17);
        b.setTextColor((Integer) t[2]);
        b.setBackground(
            shape((Integer) t[1], sp.getString("theme", "").equals(t[0]) ? GOLD : 0xFF333338));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(70), 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        l.addView(b, p);
        press(b);
        b.setOnClickListener(
            new View.OnClickListener() {
              public void onClick(View x) {
                use(t);
              }
            });
      }
    }
    if (tab == 2) {
      options("Backdrop", "bgtype", new String[] {"Solid", "Gradient", "Photo"}, 0);
      int bt = sp.getInt("bgtype", 0);
      if (bt < 2) {
        label("Colour");
        swatches("bg1", sp.getInt("bg1", 0xFF000000));
      }
      if (bt == 1) {
        label("Second colour");
        swatches("bg2", sp.getInt("bg2", 0xFF1B1530));
      }
      if (bt == 2) {
        label("Photo");
        chip(
            row(),
            "Choose photo",
            true,
            new Runnable() {
              public void run() {
                startActivityForResult(
                    new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("image/*"),
                    1);
              }
            });
        slider("Dim", "dim", 45);
      }
    }
    if (tab == 3) {
      label("Customise");
      LinearLayout l = row();
      String[] n = {"Past", "Today", "Future"};
      for (int i = 0; i < 3; i++) {
        final int k = i;
        chip(
            l,
            n[i],
            target == i,
            new Runnable() {
              public void run() {
                target = k;
                panel();
              }
            });
      }
      label("Shape (all days)");
      shapes();
      options("Style", "hollow", new String[] {"Filled", "Hollow"}, 0);
      label("Symbol colour");
      swatches(Wall.KEYS[target], Wall.color(this, target));
      label("Emoji for " + n[target].toLowerCase() + " (optional)");
      LinearLayout e = grid();
      String[] pick = {
        "\u2b50",
        "\ud83d\udd25",
        "\u2764\ufe0f",
        "\u2705",
        "\ud83c\udf31",
        "\ud83c\udfaf",
        "\ud83c\udf19",
        "\ud83d\udc8e"
      };
      for (int i = 0; i < 10; i++) {
        final String s = i < 8 ? pick[i] : i == 8 ? "+" : "\u2715";
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(20);
        t.setTextColor(INK);
        t.setGravity(17);
        t.setBackground(shape(CARD, sp.getString("e" + target, "").equals(s) ? GOLD : CARD));
        cell(e, i, t);
        final int k = i;
        t.setOnClickListener(
            new View.OnClickListener() {
              public void onClick(View x) {
                if (k < 8) emoji(s);
                else if (k == 9) emoji("");
                else
                  ask(
                      "Type one emoji",
                      "",
                      new Got() {
                        public void got(String z) {
                          emoji(z);
                        }
                      });
              }
            });
      }
    }
    if (tab == 4) {
      slider("Position: up to down", "pos", 70);
      slider("Text size", "tsize", 50);
      slider("Text spacing", "space", 40);
      options("Heading", "hc", new String[] {"None", "Title", "My words"}, 1);
      if (sp.getInt("hc", 1) == 2)
        chip(
            row(),
            "Write heading",
            true,
            new Runnable() {
              public void run() {
                rename("htext", "Make today count");
              }
            });
      options("Footer", "fc", new String[] {"None", "Stats", "Quote", "Both"}, 3);
      options("Heading place", "hpos", new String[] {"Above grid", "Below grid"}, 0);
      options("Footer place", "fpos", new String[] {"Above grid", "Below grid"}, 1);
      options("Alignment", "align", new String[] {"Left", "Centre", "Right"}, 1);
      if (sp.getInt("fc", 3) > 1) {
        options("Quote length", "qlen", new String[] {"Any", "Short", "Medium", "Long"}, 2);
      }
      options("Font", "font", new String[] {"Light", "Classic", "Serif", "Mono"}, 0);
      label("Finish");
      LinearLayout l = row();
      flag(l, "Bold", "bold");
      flag(l, "Italic", "italic");
      flag(l, "Shadow", "shadow");
      flag(l, "CAPS", "caps");
      label("Text colour");
      swatches("quote", Wall.color(this, 3));
    }
  }

  protected void onActivityResult(int req, int res, Intent d) {
    if (res != RESULT_OK || d == null) return;
    final android.net.Uri uri = d.getData();
    new Thread() {
      public void run() {
        File tmp = new File(getFilesDir(), "bg.tmp");
        boolean ok = false;
        try (InputStream in = getContentResolver().openInputStream(uri);
            OutputStream out = new FileOutputStream(tmp)) {
          byte[] buf = new byte[65536];
          int n;
          while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
          ok = true;
        } catch (Exception e) {
          android.util.Log.w("zyear", "photo copy failed", e);
        }
        final boolean done = ok && tmp.renameTo(new File(getFilesDir(), "bg"));
        if (!done) tmp.delete();
        runOnUiThread(
            new Runnable() {
              public void run() {
                if (done) refresh();
                else Toast.makeText(Main.this, "Could not open that photo.", 1).show();
              }
            });
      }
    }.start();
  }

  void theme() {
    int am = sp.getInt("appmode", 0);
    light = am == 2 || am == 0 && (getResources().getConfiguration().uiMode & 0x30) != 0x20;
    setTheme(light ? R.style.AppLight : R.style.AppDark);
    BG = light ? 0xFFF7F5F0 : 0xFF0C0C0F;
    CARD = light ? 0xFFFFFFFF : 0xFF18181D;
    INK = light ? 0xFF1D1B18 : 0xFFF2EEE6;
    GOLD = TONE[sp.getInt("accent", 0)][light ? 1 : 0];
  }

  // Change the look in place: keep a picture of the old screen on top and fade it away.
  void restyle() {
    final ViewGroup decor = (ViewGroup) getWindow().getDecorView();
    final int y = scroll.getScrollY();
    if (decor.getWidth() == 0) {
      theme();
      build();
      return;
    }
    Bitmap shot = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
    decor.draw(new Canvas(shot));
    final ImageView cover = new ImageView(this);
    cover.setImageBitmap(shot);
    cover.setClickable(true);
    theme();
    build();
    scroll.post(
        new Runnable() {
          public void run() {
            scroll.scrollTo(0, y);
          }
        });
    decor.addView(cover, new FrameLayout.LayoutParams(-1, -1));
    cover
        .animate()
        .alpha(0)
        .setStartDelay(120)
        .setDuration(260)
        .withEndAction(
            new Runnable() {
              public void run() {
                decor.removeView(cover);
              }
            });
  }

  protected void onCreate(Bundle state) {
    sp = getSharedPreferences("s", 0);
    theme();
    super.onCreate(state);
    if (state != null) tab = state.getInt("tab", 0);
    build();
    if (sp.getBoolean("on", false)) Wall.schedule(this);
    new Thread() {
      public void run() {
        sp.edit().remove("qjson").remove("qday").apply();
        if (sp.getBoolean("on", false)) Wall.set(Main.this);
        runOnUiThread(
            new Runnable() {
              public void run() {
                v.update();
              }
            });
      }
    }.start();
  }

  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    out.putInt("tab", tab);
  }

  void build() {
    getWindow().setStatusBarColor(BG);
    getWindow().setNavigationBarColor(BG);
    getWindow().getDecorView().setSystemUiVisibility(light ? 0x2010 : 0);
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(1);
    root.setBackgroundColor(BG);
    root.setFitsSystemWindows(true);
    TextView title = new TextView(this);
    title.setText("zyear");
    title.setTextSize(20);
    title.setTextColor(GOLD);
    title.setLetterSpacing(.45f);
    title.setGravity(17);
    title.setPadding(0, dp(12), 0, dp(8));
    title.setOnClickListener(
        new View.OnClickListener() {
          public void onClick(View x) {
            new AlertDialog.Builder(Main.this)
                .setTitle("About zyear")
                .setMessage(
                    "Works fully offline. No internet permission, ads or tracking.\n"
                        + "Quotes: a selection from JamesFT/Database-Quotes-JSON on GitHub.")
                .setPositiveButton("OK", null)
                .show();
          }
        });
    root.addView(title);
    v = new Preview(this);
    root.addView(v, new LinearLayout.LayoutParams(-1, 0, 1.2f));
    Calendar now = Calendar.getInstance();
    int day = now.get(Calendar.DAY_OF_YEAR), all = now.getActualMaximum(Calendar.DAY_OF_YEAR);
    TextView today = new TextView(this);
    today.setText(
        "Day " + day + " of " + all + "  \u00b7  " + (all - day + 1) + " left incl. today");
    today.setTextColor(0xFF8A867E);
    today.setTextSize(12);
    today.setGravity(17);
    root.addView(today, 1);
    panel = new LinearLayout(this);
    panel.setOrientation(1);
    panel.setPadding(dp(16), 0, dp(16), dp(12));
    final GestureDetector swipe =
        new GestureDetector(
            this,
            new GestureDetector.SimpleOnGestureListener() {
              public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null || b == null) return false;
                float dx = b.getX() - a.getX();
                if (Math.abs(dx) < dp(90) || Math.abs(dx) < 2 * Math.abs(b.getY() - a.getY()))
                  return false;
                for (int i = 0; i < panel.getChildCount(); i++) {
                  View c = panel.getChildAt(i);
                  if ((c instanceof SeekBar
                          || c instanceof HorizontalScrollView
                              && ((ViewGroup) c).getChildAt(0).getWidth() > c.getWidth())
                      && a.getY() + scroll.getScrollY() >= c.getTop()
                      && a.getY() + scroll.getScrollY() <= c.getBottom()) return false;
                }
                go(tab + (dx < 0 ? 1 : -1));
                return true;
              }
            });
    ScrollView s =
        new ScrollView(this) {
          public boolean dispatchTouchEvent(MotionEvent e) {
            if (swipe.onTouchEvent(e)) {
              MotionEvent x = MotionEvent.obtain(e);
              x.setAction(3);
              super.dispatchTouchEvent(x);
              x.recycle();
              return true;
            }
            super.dispatchTouchEvent(e);
            return true;
          }
        };
    scroll = s;
    s.addView(panel);
    root.addView(s, new LinearLayout.LayoutParams(-1, 0, 1));
    bar = new LinearLayout(this);
    bar.setBackground(shape(CARD, CARD));
    root.addView(bar);
    for (int i = 0; i < TABS.length; i++) {
      final int n = i;
      TextView t = new TextView(this);
      t.setText(TABS[i]);
      t.setTextSize(10);
      t.setCompoundDrawablesWithIntrinsicBounds(0, ICONS[i], 0, 0);
      t.setCompoundDrawablePadding(dp(3));
      t.setGravity(17);
      t.setPadding(0, dp(14), 0, dp(14));
      bar.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
      t.setOnClickListener(
          new View.OnClickListener() {
            public void onClick(View x) {
              go(n);
            }
          });
    }
    TextView set = new TextView(this);
    set.setText("SET WALLPAPER");
    set.setTextColor(BG);
    set.setLetterSpacing(.15f);
    set.setGravity(17);
    set.setBackground(shape(GOLD, GOLD));
    set.setPadding(0, dp(15), 0, dp(15));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.setMargins(dp(16), dp(10), dp(16), dp(10));
    root.addView(set, p);
    press(set);
    set.setOnClickListener(
        new View.OnClickListener() {
          public void onClick(final View x) {
            x.setEnabled(false);
            new Thread() {
              public void run() {
                final boolean ok = Wall.set(Main.this);
                if (ok) {
                  sp.edit().putBoolean("on", true).apply();
                  Wall.schedule(Main.this);
                }
                runOnUiThread(
                    new Runnable() {
                      public void run() {
                        x.setEnabled(true);
                        Toast.makeText(
                                Main.this,
                                ok
                                    ? "Wallpaper set. It updates after midnight."
                                    : "Your phone blocked the wallpaper change.",
                                1)
                            .show();
                      }
                    });
              }
            }.start();
          }
        });
    setContentView(root);
    refresh();
  }
}
