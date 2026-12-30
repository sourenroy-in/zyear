package app.zyear;

import android.content.*;

public class Refresh extends BroadcastReceiver {
  public void onReceive(final Context c, Intent i) {
    if (!c.getSharedPreferences("s", 0).getBoolean("on", false)) return;
    Wall.schedule(c);
    final PendingResult r = goAsync();
    new Thread() {
      public void run() {
        Wall.set(c);
        r.finish();
      }
    }.start();
  }
}
