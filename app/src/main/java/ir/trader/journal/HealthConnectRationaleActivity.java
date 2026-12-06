package ir.trader.journal;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/** Health Connect permission rationale: the app reads sleep sessions only and never writes health data. */
public final class HealthConnectRationaleActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView message = new TextView(this);
        message.setText("دستیار زندگی و ترید فقط برای نمایش زمان شروع و پایان خواب، اطلاعات Sleep ثبت‌شده در Health Connect را می‌خواند. هیچ اطلاعاتی در Health Connect نوشته یا به سرور ارسال نمی‌شود. کیفیت خواب و یادداشت‌ها فقط با ثبت خودت مشخص می‌شوند.");
        message.setTextSize(16);
        message.setGravity(Gravity.CENTER);
        message.setPadding(28, 32, 28, 32);
        setContentView(message);
    }
}
