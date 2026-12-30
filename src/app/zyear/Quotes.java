package app.zyear;

import android.content.*;
import java.io.*;
import java.util.*;

// Offline only: quotes ship inside the app. Nothing is downloaded or sent.
class Quotes {
  static List<String[]> all;

  static int today() {
    Calendar n = Calendar.getInstance();
    return Wall.num(n.get(1), n.get(2), n.get(5));
  }

  static synchronized List<String[]> load(Context c) {
    if (all != null) return all;
    List<String[]> l = new ArrayList<String[]>();
    try {
      BufferedReader r =
          new BufferedReader(new InputStreamReader(c.getAssets().open("quotes.tsv"), "UTF-8"));
      String s;
      while ((s = r.readLine()) != null) {
        int i = s.indexOf('\t');
        if (i > 0) l.add(new String[] {s.substring(i + 1), s.substring(0, i)});
      }
      r.close();
    } catch (IOException e) {
    }
    if (l.isEmpty()) l.add(new String[] {"Well begun is half done.", "Proverb"});
    return all = l;
  }

  static String[] get(Context c, int length) {
    int max = length == 1 ? 60 : length == 2 ? 110 : 220;
    List<String[]> ok = new ArrayList<String[]>();
    for (String[] q : load(c)) if (q[0].length() <= max) ok.add(q);
    if (ok.isEmpty()) ok = load(c);
    return ok.get(today() % ok.size());
  }
}
