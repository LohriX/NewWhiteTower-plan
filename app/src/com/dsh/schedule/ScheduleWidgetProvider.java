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

/** 桌面小组件：显示今日日课进度、奖励余额与前两条未完成事项。 */
public class ScheduleWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    /** 应用内数据变化时调用，刷新所有小组件。 */
    public static void refresh(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            ComponentName cn = new ComponentName(context, ScheduleWidgetProvider.class);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids != null) {
                for (int id : ids) {
                    updateWidget(context, mgr, id);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void updateWidget(Context context, AppWidgetManager mgr, int widgetId) {
        RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

        SharedPreferences sp = context.getSharedPreferences("schedule_store", Context.MODE_PRIVATE);
        String raw = sp.getString("schedule_v1", null);

        String coin = "星币";
        int balance = 0;
        int total = 0;
        int done = 0;
        String[] undone = new String[3];
        int undoneCount = 0;

        String todayKey = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String todayLabel = new SimpleDateFormat("M月d日 E", Locale.CHINA).format(new Date());

        if (raw != null) {
            try {
                JSONObject o = new JSONObject(raw);
                balance = o.optInt("balance", 0);
                coin = o.optString("coin", "星币");
                JSONObject plans = o.optJSONObject("plans");
                if (plans != null) {
                    JSONArray arr = plans.optJSONArray(todayKey);
                    if (arr != null) {
                        total = arr.length();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject p = arr.optJSONObject(i);
                            if (p == null) {
                                continue;
                            }
                            if (p.optBoolean("done", false)) {
                                done++;
                            } else if (undoneCount < 3) {
                                undone[undoneCount] = p.optString("text", "");
                                undoneCount++;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        int widthDp = 0;
        try {
            Bundle opts = mgr.getAppWidgetOptions(widgetId);
            widthDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        } catch (Exception ignored) {
        }
        boolean narrow = widthDp > 0 && widthDp < 180;

        String shortLabel = new SimpleDateFormat("M月d日", Locale.CHINA).format(new Date());
        rv.setTextViewText(R.id.widget_title, narrow ? shortLabel : "日课 · " + todayLabel);
        rv.setTextViewText(R.id.widget_prog, total == 0 ? "今日 · 0 条" : "完成 " + done + " / " + total);
        rv.setTextViewText(R.id.widget_balance, "◆ " + balance + " " + coin);
        if (narrow) {
            rv.setTextViewTextSize(R.id.widget_prog, TypedValue.COMPLEX_UNIT_SP, 14);
        }

        if (total == 0) {
            rv.setTextViewText(R.id.widget_item1, "点此写下今日计划");
            rv.setViewVisibility(R.id.widget_item2, View.GONE);
        } else if (undoneCount == 0) {
            rv.setTextViewText(R.id.widget_item1, "今日全部完成");
            rv.setViewVisibility(R.id.widget_item2, View.GONE);
        } else {
            rv.setTextViewText(R.id.widget_item1, "○ " + undone[0]);
            if (undoneCount > 1 && !narrow) {
                rv.setTextViewText(R.id.widget_item2, "○ " + undone[1]);
                rv.setViewVisibility(R.id.widget_item2, View.VISIBLE);
            } else {
                rv.setViewVisibility(R.id.widget_item2, View.GONE);
            }
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        Intent daily = new Intent(context, MainActivity.class);
        daily.putExtra("tab", "daily");
        daily.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent piDaily = PendingIntent.getActivity(context, 1, daily, flags);
        rv.setOnClickPendingIntent(R.id.widget_root, piDaily);
        rv.setOnClickPendingIntent(R.id.widget_prog, piDaily);
        rv.setOnClickPendingIntent(R.id.widget_item1, piDaily);

        Intent reward = new Intent(context, MainActivity.class);
        reward.putExtra("tab", "reward");
        reward.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent piReward = PendingIntent.getActivity(context, 2, reward, flags);
        rv.setOnClickPendingIntent(R.id.widget_balance, piReward);

        mgr.updateAppWidget(widgetId, rv);
    }
}
