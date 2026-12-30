package app.zyear;

import android.content.*;
import android.graphics.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class LiveWall extends WallpaperService {
  public Engine onCreateEngine() {
    return new Engine() {
      final BroadcastReceiver dateChanged =
          new BroadcastReceiver() {
            public void onReceive(Context c, Intent i) {
              render();
            }
          };

      public void onCreate(SurfaceHolder h) {
        super.onCreate(h);
        registerReceiver(dateChanged, new IntentFilter(Intent.ACTION_DATE_CHANGED));
      }

      public void onDestroy() {
        unregisterReceiver(dateChanged);
        super.onDestroy();
      }

      public void onVisibilityChanged(boolean visible) {
        if (visible) render();
      }

      public void onSurfaceChanged(SurfaceHolder h, int format, int width, int height) {
        render();
      }

      void render() {
        SurfaceHolder h = getSurfaceHolder();
        Canvas g = h.lockCanvas();
        if (g == null) return;
        try {
          Rect all = new Rect(0, 0, g.getWidth(), g.getHeight());
          g.drawBitmap(Wall.draw(LiveWall.this), null, all, new Paint(Paint.FILTER_BITMAP_FLAG));
        } finally {
          h.unlockCanvasAndPost(g);
        }
      }
    };
  }
}
