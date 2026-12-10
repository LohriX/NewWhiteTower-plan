package com.dsh.schedule;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** 备忘小组件：2×2 显示最新一条，4×2 左右各一条。 */
public class ScheduleMemoWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id, null);
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        updateWidget(context, appWidgetManager, appWidgetId, newOptions);
    }

    public static void refresh(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            ComponentName cn = new ComponentName(context, ScheduleMemoWidget.class);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids != null) {
                for (int id : ids) {
                    updateWidget(context, mgr, id, null);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void updateWidget(Context context, AppWidgetManager mgr, int widgetId, Bundle options) {
        RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget_memo_layout);

        SharedPreferences sp = context.getSharedPreferences("schedule_store", Context.MODE_PRIVATE);
        String raw = sp.getString("schedule_v1", null);

        String m1 = "";
        String m2 = "";
        if (raw != null) {
            try {
                JSONObject o = new JSONObject(raw);
                JSONArray arr = o.optJSONArray("memos");
                if (arr != null) {
                    if (arr.length() > 0) {
                        m1 = arr.getJSONObject(0).optString("text", "");
                    }
                    if (arr.length() > 1) {
                        m2 = arr.getJSONObject(1).optString("text", "");
                    }
                }
            } catch (Exception ignored) {
            }
        }

        Bundle opts = options;
        if (opts == null) {
            try {
                opts = mgr.getAppWidgetOptions(widgetId);
            } catch (Exception ignored) {
            }
        }
        int widthDp = 0;
        if (opts != null) {
            widthDp = Math.max(opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0),
                    opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0));
        }
        boolean wide = widthDp >= 170;

        String todayLabel = new SimpleDateFormat("M月d日 E", Locale.CHINA).format(new Date());
        rv.setTextViewText(R.id.widget_memo_title, wide ? "备忘 · " + todayLabel : "备忘");
        rv.setTextViewText(R.id.widget_memo_1, m1.length() == 0 ? "还没有备忘" : m1);
        rv.setTextViewTextSize(R.id.widget_memo_1, TypedValue.COMPLEX_UNIT_SP, wide ? 12 : 13);

        boolean showSecond = wide && m2.length() > 0;
        rv.setViewVisibility(R.id.widget_memo_2, showSecond ? View.VISIBLE : View.GONE);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        Intent memo = new Intent(context, MainActivity.class);
        memo.putExtra("tab", "memo");
        memo.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 1, memo, flags);
        rv.setOnClickPendingIntent(R.id.widget_memo_root, pi);

        mgr.updateAppWidget(widgetId, rv);
    }
}
