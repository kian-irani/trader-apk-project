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
    private static final int KEEP = MtQueuePolicy.MAX_PENDING;
    private static final int KEEP_SEEN = 2000;

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("mt", Context.MODE_PRIVATE);
    }

    // Do not replay getActiveNotifications() on reconnect: those are already-visible historical
    // notifications, not proof of a new event. New notifications arrive through onNotificationPosted.
    @Override
    public void onNotificationPosted(StatusBarNotification n) {
        handle(n);
    }

    private void handle(StatusBarNotification sbn) {
        try {
            String packageName = sbn.getPackageName();
            if (!MtNotificationPackagePolicy.isSupported(packageName)) return;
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
            MtQueuePolicy.AppendResult result = add(this, packageName,
                    title == null ? "" : title.toString(), text.toString(), time,
                    sbn.getKey(), sbn.getId(), sbn.getTag());
            if (result == MtQueuePolicy.AppendResult.QUEUE_FULL) {
                Notes.show(this, "صف ژورنال پر است", "۵۰۰ اعلان ذخیره شده‌اند؛ برای جلوگیری از حذف داده، اعلان جدید ذخیره نشد. ابتدا صف را بررسی و تخلیه کن.");
            } else if (result == MtQueuePolicy.AppendResult.STORAGE_FAILURE) {
                Notes.show(this, "خطای ذخیره ژورنال", "اعلان MT5 در حافظه ذخیره نشد. فضای دستگاه و وضعیت برنامه را بررسی کن.");
            } else if (result == MtQueuePolicy.AppendResult.ADDED
                    && text.toString().contains("deal #") && text.toString().contains("profit:")) {
                Notes.show(this, "معامله بسته شد", "ژورنال را کامل کن: ستاپ، احساس و تصویر");
            }
        } catch (Exception failure) {
            Notes.show(this, "خطای دریافت ژورنال", "پردازش یا ذخیره اعلان MT5 ناموفق بود؛ صف قبلی حفظ شده است.");
        }
    }

    private static synchronized MtQueuePolicy.AppendResult addd(Context c, String packageName, String title, String text,
                                             long time, String notificationKey, int notificationId,
                                             String tag) throws Exception {
        SharedPreferences store = prefs(c);
        JSONArray queue = new JSONArray(store.getString("q", "[]"));
        JSONArray seen = new JSONArray(store.getString("seen", "[]"));
        String fingerprint = MtNotificationDeduplicator.fingerprint(packageName, title,
                notificationKey, notificationId, tag, time, text);

        // Migrate identities for already-queued deal/order events so an upgrade cannot re-add
        // those records when Android delivers a callback again after service reconnection.
        for (int i = 0; i < queue.length(); i++) {
            JSONObject item = queue.optJSONObject(i);
            if (item == null) continue;
            String prior = MtNotificationDeduplicator.fingerprint(packageName,
                    item.optString("title", ""), "", -1, "", item.optLong("time", 0L),
                    item.optString("text", ""));
            if (!contains(seen, prior)) seen.put(prior);
        }
        if (contains(seen, fingerprint)) return MtQueuePolicy.AppendResult.DUPLICATE;
        // Never discard an older pending journal record to admit a newer notification.
        if (MtQueuePolicy.isFull(queue.length())) return MtQueuePolicy.AppendResult.QUEUE_FULL;

        JSONArray nextQueue = new JSONArray();
        for (int i = 0; i < queue.length(); i++) {
            nextQueue.put(queue.get(i));
        }
        nextQueue.put(new JSONObject().put("title", title).put("text", text).put("time", time));

        seen.put(fingerprint);
        while (seen.length() > KEEP_SEEN) seen.remove(0);
        // Queue and dedupe ledger are committed together: a failed write must not mark an event
        // as seen while losing its journal payload.
        boolean committed = store.edit().putString("q", nextQueue.toString())
                .putString("seen", seen.toString()).commit();
        return committed ? MtQueuePolicy.AppendResult.ADDED : MtQueuePolicy.AppendResult.STORAGE_FAILURE;
    }

    private static boolean contains(JSONArray values, String expected) {
        for (int i = 0; i < values.length(); i++) {
            if (expected.equals(values.optString(i))) return true;
        }
        return false;
    }
}
