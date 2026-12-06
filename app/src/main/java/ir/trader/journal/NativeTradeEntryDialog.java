package ir.trader.journal;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import org.json.JSONObject;
import java.util.Arrays;
import java.util.List;

/** Native manual journal-entry dialog. It never sends orders to MetaTrader. */
public final class NativeTradeEntryDialog {
    public interface SaveCallback { void onResult(boolean saved); }
    public interface OnSaveListener { void onSave(JSONObject payload, SaveCallback callback); }

    private final Context context;
    private final OnSaveListener listener;
    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);

    public NativeTradeEntryDialog(Context context, OnSaveListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void show() {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        scroll.setBackgroundColor(Color.rgb(11, 20, 32));
        scroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        form.setPadding(dp(18), dp(12), dp(18), dp(18));
        scroll.addView(form, new ScrollView.LayoutParams(-1, -2));

        Spinner window = spinner(Arrays.asList("۱ لندن", "۲ اخبار آمریکا", "۳ بورس آمریکا", "خارج از پنجره"));
        Spinner symbol = spinner(Arrays.asList("XAUUSD", "US30", "EURUSD"));
        Spinner direction = spinner(Arrays.asList("Buy", "Sell"));
        Spinner emotion = spinner(Arrays.asList("آرام", "عجله", "ترس", "طمع", "انتقام", "خستگی"));
        Spinner mistake = spinner(Arrays.asList("بدون خطا", "ورود زودهنگام", "بدون تأیید تریگر",
                "خارج از پنجره", "جابه‌جایی حد ضرر", "خروج زودهنگام", "افزایش حجم",
                "نگه‌داشتن بیش از برنامه", "عبور از سقف روزانه", "عبور از سقف معامله جلسه"));

        addField(form, "پنجره معاملاتی", window);
        addField(form, "نماد", symbol);
        addField(form, "جهت", direction);

        EditText volume = numberField("حجم لات — ورود دستی؛ گام وابسته به بروکر", false);
        EditText entry = numberField("قیمت ورود — دقت وابسته به نماد/بروکر", false);
        EditText stop = numberField("حد ضرر — دقت وابسته به نماد/بروکر", false);
        EditText target = numberField("حد سود (اختیاری؛ خالی = بدون تارگت)", false);
        EditText risk = numberField("ریسک درصدی (اختیاری؛ خالی = تنظیم فعلی)", false);
        EditText planR = numberField("Plan R (اختیاری؛ خالی = خودکار)", false);
        EditText resultR = numberField("Result R (اختیاری؛ خالی = نتیجه در انتظار)", true);
        addField(form, "حجم", volume);
        addField(form, "قیمت ورود", entry);
        addField(form, "حد ضرر", stop);
        addField(form, "حد سود", target);
        addField(form, "ریسک", risk);
        addField(form, "Plan R", planR);
        addField(form, "Result R", resultR);
        addField(form, "احساس هنگام ورود", emotion);

        EditText setup = textField("نوع ستاپ (حداکثر ۶۰ نویسه)", 60, false);
        addField(form, "ستاپ", setup);
        addField(form, "خطای معاملاتی", mistake);

        CheckBox time = checkbox("زمان معتبر بود");
        CheckBox level = checkbox("سطح از قبل مشخص بود");
        CheckBox trigger = checkbox("تریگر ورود تأیید شد");
        addField(form, "تأییدهای ورود", time);
        form.addView(level, params(-1, -2));
        form.addView(trigger, params(-1, -2));

        EditText note = textField("توضیحات (حداکثر ۳۰۰ نویسه)", 300, true);
        addField(form, "یادداشت", note);

        TextView safety = label("این فرم فقط ژورنال دستی را ثبت می‌کند و هیچ سفارشی به MT5 نمی‌فرستد. Result R خالی یعنی نتیجه در انتظار؛ حجم و قیمت‌ها دستی‌اند و دقت بروکر اعمال نمی‌شود.", 12, accent, true);
        safety.setPadding(0, dp(12), 0, dp(8));
        form.addView(safety, params(-1, -2));
        TextView error = label("", 12, Color.rgb(255, 150, 130), true);
        form.addView(error, params(-1, -2));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("ثبت معامله در ژورنال")
                .setView(scroll)
                .setNegativeButton("انصراف", null)
                .setPositiveButton("ذخیره معامله", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(round(surface, 18));
            int titleId = context.getResources().getIdentifier("alertTitle", "id", "android");
            TextView titleView = dialog.findViewById(titleId);
            if (titleView != null) titleView.setTextColor(ink);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(muted);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accent);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                JSONObject payload = validateAndBuild(window, symbol, direction, volume, entry, stop,
                        target, risk, planR, resultR, emotion, setup, mistake, time, level, trigger, note, error);
                if (payload == null) return;
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                error.setText("در حال ذخیره ژورنال…");
                if (listener == null) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    error.setText("مسیر ذخیره‌سازی در دسترس نیست.");
                    return;
                }
                listener.onSave(payload, saved -> {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    if (saved) dialog.dismiss();
                    else error.setText("ذخیره معامله ناموفق بود؛ اطلاعات را بررسی کن و دوباره تلاش کن.");
                });
            });
        });
        dialog.show();
    }

    private JSONObject validateAndBuild(Spinner window, Spinner symbol, Spinner direction,
            EditText volume, EditText entry, EditText stop, EditText target, EditText risk,
            EditText planR, EditText resultR, Spinner emotion, EditText setup, Spinner mistake,
            CheckBox time, CheckBox level, CheckBox trigger, EditText note, TextView error) {
        Double v = number(volume), en = number(entry), sl = number(stop);
        String targetText = NativeNumberParser.normalize(target.getText().toString());
        String riskText = NativeNumberParser.normalize(risk.getText().toString());
        String planText = NativeNumberParser.normalize(planR.getText().toString());
        String resultText = NativeNumberParser.normalize(resultR.getText().toString());
        Double tp = targetText.isEmpty() ? null : NativeNumberParser.parse(target.getText().toString());
        Double rk = riskText.isEmpty() ? null : NativeNumberParser.parse(risk.getText().toString());
        Double p = planText.isEmpty() ? null : NativeNumberParser.parse(planR.getText().toString());
        Double r = resultText.isEmpty() ? null : NativeNumberParser.parse(resultR.getText().toString());
        if ((!targetText.isEmpty() && tp == null) || (!riskText.isEmpty() && rk == null)
                || (!planText.isEmpty() && p == null) || (!resultText.isEmpty() && r == null)) {
            error.setText("یکی از فیلدهای عددی اختیاری قالب معتبر ندارد.");
            return null;
        }
        if (setup.getText().length() > 60 || note.getText().length() > 300) {
            error.setText("طول ستاپ یا یادداشت بیش از حد مجاز است.");
            return null;
        }
        if (window.getSelectedItemPosition() < 0 || window.getSelectedItemPosition() > 3
                || symbol.getSelectedItem() == null || direction.getSelectedItem() == null) {
            error.setText("نماد، جهت و پنجره را بررسی کن.");
            return null;
        }
        String validationError = NativeTradeValidation.validate(v, en, sl, tp,
                String.valueOf(direction.getSelectedItem()), rk, p, r);
        if (validationError != null) {
            error.setText(validationError);
            return null;
        }
        try {
            JSONObject data = new JSONObject();
            data.put("window", window.getSelectedItemPosition());
            data.put("symbol", String.valueOf(symbol.getSelectedItem()));
            data.put("direction", String.valueOf(direction.getSelectedItem()));
            data.put("volume", v);
            data.put("entry", en);
            data.put("sl", sl);
            data.put("tp", tp == null ? 0d : tp);
            data.put("tpProvided", tp != null);
            data.put("risk", rk == null ? JSONObject.NULL : rk);
            data.put("planR", p == null ? JSONObject.NULL : p);
            data.put("resultR", r == null ? JSONObject.NULL : r);
            data.put("emotion", String.valueOf(emotion.getSelectedItem()));
            data.put("setup", setup.getText().toString().trim());
            data.put("mistake", String.valueOf(mistake.getSelectedItem()));
            data.put("evidence", new boolean[]{time.isChecked(), level.isChecked(), trigger.isChecked()});
            data.put("note", note.getText().toString().trim());
            error.setText("");
            return data;
        } catch (Exception ignored) {
            error.setText("ساخت اطلاعات معامله ممکن نشد.");
            return null;
        }
    }

    private Spinner spinner(List<String> values) {
        Spinner spinner = new Spinner(context);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(context,
                android.R.layout.simple_spinner_item, values) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(ink);
                view.setTextSize(13);
                view.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
                view.setTextDirection(View.TEXT_DIRECTION_RTL);
                return view;
            }
            @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(ink);
                view.setTextSize(13);
                view.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
                view.setTextDirection(View.TEXT_DIRECTION_RTL);
                view.setBackgroundColor(surface);
                view.setPadding(dp(12), dp(10), dp(12), dp(10));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setBackground(round(surface, 12));
        spinner.setPopupBackgroundDrawable(round(surface, 12));
        spinner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return spinner;
    }

    private EditText numberField(String hint, boolean signed) {
        EditText field = textField(hint, 40, false);
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | (signed ? InputType.TYPE_NUMBER_FLAG_SIGNED : 0));
        field.setTextDirection(View.TEXT_DIRECTION_LTR);
        return field;
    }

    private EditText textField(String hint, int maxLength, boolean multiline) {
        EditText field = new EditText(context);
        field.setHint(hint);
        field.setHintTextColor(muted);
        field.setTextColor(ink);
        field.setTextSize(13);
        field.setSingleLine(!multiline);
        field.setMaxLines(multiline ? 4 : 1);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(maxLength)});
        field.setPadding(dp(12), dp(8), dp(12), dp(8));
        field.setBackground(round(surface, 12));
        field.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return field;
    }

    private CheckBox checkbox(String text) {
        CheckBox box = new CheckBox(context);
        box.setText(text);
        box.setTextColor(ink);
        box.setTextSize(12);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setTextDirection(View.TEXT_DIRECTION_RTL);
        box.setButtonTintList(ColorStateList.valueOf(accent));
        return box;
    }

    private void addField(LinearLayout parent, String title, View field) {
        parent.addView(label(title, 12, muted, true), params(-1, dp(28)));
        parent.addView(field, params(-1, field instanceof Spinner ? dp(48) : dp(50)));
    }

    private TextView label(String value, float size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height);
        p.bottomMargin = dp(6);
        return p;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private Double number(EditText field) {
        return NativeNumberParser.parse(field.getText().toString());
    }

    private Double optionalNumber(EditText field) {
        return NativeNumberParser.parseOptionalNonNegative(field.getText().toString());
    }

    private int dp(float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
