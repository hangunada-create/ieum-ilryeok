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
import java.util.TimeZone;

/** 가로형 위젯. 한 장짜리(IlryeokCardWidget)도 이 코드로 그려요. */
public class IlryeokWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "kr.ieumfish.ilryeok.REFRESH";
    private static final int RED = Color.parseColor("#D9443A");
    private static final int INK = Color.parseColor("#222222");

    /** 이 위젯이 쓰는 모양 */
    int layout() {
        return R.layout.widget;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        RemoteViews v = build(c, layout());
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

    /** 가로형과 한 장짜리를 모두 새로 그려요 */
    static void updateAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        refresh(c, mgr, IlryeokWidget.class, R.layout.widget);
        refresh(c, mgr, IlryeokCardWidget.class, R.layout.widget_card);
        scheduleMidnight(c);
    }

    private static void refresh(Context c, AppWidgetManager mgr, Class<?> cls, int layoutId) {
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, cls));
        if (ids.length == 0) return;
        RemoteViews v = build(c, layoutId);
        for (int id : ids) mgr.updateAppWidget(id, v);
    }

    static RemoteViews build(Context c, int layoutId) {
        Calendar day = Days.today();
        String[] e = Days.entry(c, day);
        String who = e[0], hol = e[1], line = e[2];
        int dow = day.get(Calendar.DAY_OF_WEEK);
        boolean red = dow == Calendar.SUNDAY || !hol.isEmpty();

        RemoteViews v = new RemoteViews(c.getPackageName(), layoutId);
        v.setTextViewText(R.id.ym, Days.YEAR + " · " + (day.get(Calendar.MONTH) + 1) + "월");
        v.setTextViewText(R.id.day, String.valueOf(day.get(Calendar.DAY_OF_MONTH)));
        v.setTextViewText(R.id.dow, Days.DOW[dow] + (hol.isEmpty() ? "" : " · " + hol));
        v.setTextColor(R.id.day, red ? RED : INK);
        v.setTextColor(R.id.dow, red ? RED : INK);
        v.setImageViewResource(R.id.face, Days.face(who));
        v.setTextViewText(R.id.line, line);
        v.setTextViewText(R.id.who, "— " + who);
        if (layoutId == R.layout.widget_card) {
            v.setTextViewText(R.id.moon, moonName(day));
        }
        return v;
    }

    /** 그날 달 모양 (한국 시간 정오 기준, 대략 계산) */
    static String moonName(Calendar day) {
        Calendar noon = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        noon.clear();
        noon.set(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH), 3, 0);
        Calendar ref = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        ref.clear();
        ref.set(2000, Calendar.JANUARY, 6, 18, 14);
        double L = 29.530588853;
        double days = (noon.getTimeInMillis() - ref.getTimeInMillis()) / 86400000.0;
        double a = ((days % L) + L) % L;
        if (a < 1.5 || a > 28) return "삭";
        if (a < 6.5) return "초승달";
        if (a < 8.9) return "상현달";
        if (a < 13.8) return "차오르는 달";
        if (a < 15.8) return "보름달";
        if (a < 21.2) return "기우는 달";
        if (a < 23.6) return "하현달";
        return "그믐달";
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
