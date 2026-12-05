package ir.trader.journal;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Weekly routine reminders in Iran time, whatever the phone's own time zone is. */
public class Alarms extends BroadcastReceiver {
    private static final String FIRE = "ir.trader.journal.FIRE";

    @Override
    public void onReceive(Context c, Intent i) {
        try {
            if (FIRE.equals(i.getAction())) {
                if (i.getBooleanExtra("test", false)) {
                    Notes.show(c, "آلارم آزمایشی", "آلارم با برنامه بسته کار کرد");
                    return;
                }
                long at = i.getLongExtra("at", 0);
                long now = System.currentTimeMillis();
                android.content.SharedPreferences prefs = MtListener.prefs(c);
                JSONArray list = new JSONArray(prefs.getString("al", "[]"));
                JSONArray keep = new JSONArray();
                Set<String> firedKeys = new HashSet<>();
                Set<String> savedKeys = prefs.getStringSet("al_fired", Collections.emptySet());
                if (savedKeys != null) firedKeys.addAll(savedKeys);
                for (int k = 0; k < list.length(); k++) {
                    JSONObject a = list.getJSONObject(k);
                    boolean once = a.optBoolean("once", false);
                    boolean fired = next(a, at - 1000) == at;
                    if (once) {
                        if (fired || a.optLong("at", 0) <= now) {
                            // Persist one-time delivery so a WebView reload cannot recreate it.
                            String key = a.optString("key", "");
                            if (!key.isEmpty()) firedKeys.add(key);
                            if (fired && now - at < 15 * 60000) Notes.show(c, a.getString("t"), a.optString("n"));
                        } else {
                            keep.put(a);
                        }
                    } else {
                        if (fired && now - at < 15 * 60000) Notes.show(c, a.getString("t"), a.optString("n"));
                        keep.put(a);
                    }
                }
                // One-time reminders are removed after firing; weekly reminders remain.
                prefs.edit().putString("al", keep.toString()).putStringSet("al_fired", firedKeys).apply();
                schedule(c, Math.max(at, now));
            } else {
                schedule(c, System.currentTimeMillis());
            }
        } catch (Exception ignored) { }
    }

    /** First moment after `after` for day d (0 = Saturday) and minute m, Tehran time. */
    private static long next(JSONObject a, long after) throws Exception {
        if (a.optBoolean("once", false)) {
            long at = a.optLong("at", 0);
            return at > after ? at : Long.MAX_VALUE;
        }
        Calendar t = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"));
        t.setTimeInMillis(after);
        int m = a.getInt("m");
        t.set(Calendar.HOUR_OF_DAY, m / 60);
        t.set(Calendar.MINUTE, m % 60);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        for (int i = 0; i < 9; i++) {
            if (t.get(Calendar.DAY_OF_WEEK) % 7 == a.getInt("d") && t.getTimeInMillis() > after) return t.getTimeInMillis();
            t.add(Calendar.DAY_OF_MONTH, 1);
        }
        return Long.MAX_VALUE;
    }

    static void schedule(Context c, long after) throws Exception {
        android.content.SharedPreferences prefs = MtListener.prefs(c);
        JSONArray list = new JSONArray(prefs.getString("al", "[]"));
        Set<String> fired = prefs.getStringSet("al_fired", Collections.emptySet());
        JSONArray active = new JSONArray();
        long best = Long.MAX_VALUE;
        for (int i = 0; i < list.length(); i++) {
            JSONObject a = list.getJSONObject(i);
            if (a.optBoolean("once", false) && fired != null && fired.contains(a.optString("key", ""))) continue;
            active.put(a);
            best = Math.min(best, next(a, after));
        }
        if (active.length() != list.length()) prefs.edit().putString("al", active.toString()).apply();
        if (best != Long.MAX_VALUE) {
            set(c, 1, best, new Intent(c, Alarms.class).setAction(FIRE).putExtra("at", best));
        } else {
            PendingIntent pending = PendingIntent.getBroadcast(c, 1, new Intent(c, Alarms.class).setAction(FIRE), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager manager = c.getSystemService(AlarmManager.class);
            if (manager != null) manager.cancel(pending);
            pending.cancel();
        }
    }

    static void test(Context c) {
        set(c, 2, System.currentTimeMillis() + 120000, new Intent(c, Alarms.class).setAction(FIRE).putExtra("test", true));
    }

    private static void set(Context c, int id, long at, Intent i) {
        PendingIntent p = PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
    }
}
