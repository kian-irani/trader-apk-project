package ir.trader.journal;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.regex.Pattern;

/** Keeps only MetaTrader trade messages; every other notification is ignored and never stored. */
public class MtListener extends NotificationListenerService {
    private static final Pattern TRADE = Pattern.compile("^\\s*'\\d+'\\s*:.*", Pattern.DOTALL);
    private static final int KEEP = 500;

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("mt", Context.MODE_PRIVATE);
    }

    @Override
    public void onListenerConnected() {
        try {
            for (StatusBarNotification n : getActiveNotifications()) handle(n);
        } catch (Exception ignored) { }
    }

    @Override
    public void onNotificationPosted(StatusBarNotification n) {
        handle(n);
    }

    private void handle(StatusBarNotification sbn) {
        try {
            String pkg = sbn.getPackageName().toLowerCase();
            if (!pkg.contains("metaquotes") && !pkg.contains("metatrader")) return;
            SharedPreferences settings = prefs(this);
            // Android dispatches listener callbacks only while OS Notification Listener access is granted.
            if (!AutoJournalSettings.shouldCollectNotifications(true, settings::getBoolean)) return;
            Notification n = sbn.getNotification();
            if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
            Bundle x = n.extras;
            CharSequence text = x.getCharSequence(Notification.EXTRA_BIG_TEXT);
            if (text == null) text = x.getCharSequence(Notification.EXTRA_TEXT);
            if (text == null || !TRADE.matcher(text).matches()) return;
            CharSequence title = x.getCharSequence(Notification.EXTRA_TITLE);
            long time = n.when > 0 ? n.when : sbn.getPostTime();
            if (add(this, title == null ? "" : title.toString(), text.toString(), time)
                    && text.toString().contains("deal #") && text.toString().contains("profit:")) {
                Notes.show(this, "معامله بسته شد", "ژورنال را کامل کن: ستاپ، احساس و تصویر");
            }
        } catch (Exception ignored) { }
    }

    private static synchronized boolean add(Context c, String title, String text, long time) throws Exception {
        JSONArray old = new JSONArray(prefs(c).getString("q", "[]"));
        for (int i = 0; i < old.length(); i++) {
            JSONObject o = old.getJSONObject(i);
            if (o.getString("text").equals(text) && Math.abs(o.getLong("time") - time) < 60000) return false;
        }
        JSONArray next = new JSONArray();
        for (int i = Math.max(0, old.length() - KEEP + 1); i < old.length(); i++) next.put(old.get(i));
        next.put(new JSONObject().put("title", title).put("text", text).put("time", time));
        prefs(c).edit().putString("q", next.toString()).commit();
        return true;
    }
}
