package kr.ieumfish.ilryeok;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.Calendar;

public class IlryeokWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "kr.ieumfish.ilryeok.REFRESH";
    private static final int RED = Color.parseColor("#D9443A");
    private static final int INK = Color.parseColor("#222222");

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        RemoteViews v = build(c);
        for (int id : ids) mgr.updateAppWidget(id, v);
        scheduleMidnight(c);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        String a = intent.getAction();
        if (ACTION_REFRESH.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            updateAll(c);
        }
    }

    @Override
    public void onEnabled(Context c) {
        scheduleMidnight(c);
    }

    static void updateAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, IlryeokWidget.class));
        if (ids.length > 0) {
            RemoteViews v = build(c);
            for (int id : ids) mgr.updateAppWidget(id, v);
        }
        scheduleMidnight(c);
    }

    static RemoteViews build(Context c) {
        Calendar day = Days.today();
        String[] e = Days.entry(c, day);
        String who = e[0], hol = e[1], line = e[2];
        int dow = day.get(Calendar.DAY_OF_WEEK);
        boolean red = dow == Calendar.SUNDAY || !hol.isEmpty();

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.ym, Days.YEAR + " · " + (day.get(Calendar.MONTH) + 1) + "월");
        v.setTextViewText(R.id.day, String.valueOf(day.get(Calendar.DAY_OF_MONTH)));
        v.setTextViewText(R.id.dow, Days.DOW[dow] + (hol.isEmpty() ? "" : " · " + hol));
        v.setTextColor(R.id.day, red ? RED : INK);
        v.setTextColor(R.id.dow, red ? RED : INK);
        v.setImageViewResource(R.id.face, Days.face(who));
        v.setTextViewText(R.id.line, line);
        v.setTextViewText(R.id.who, "— " + who);

        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root, pi);
        return v;
    }

    /** 다음 자정 조금 뒤에 새 장으로 바꾸기 (정확하지 않아도 되는 알람이라 권한이 필요 없어요) */
    static void scheduleMidnight(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_MONTH, 1);
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 1);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        Intent i = new Intent(c, IlryeokWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(c, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.set(AlarmManager.RTC, next.getTimeInMillis(), pi);
    }
}
