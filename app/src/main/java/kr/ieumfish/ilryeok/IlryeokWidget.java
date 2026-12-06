package kr.ieumfish.ilryeok;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * 가로형 위젯. 한 장짜리(IlryeokCardWidget)도 이 코드로 그려요.
 * ‹ › 로 앞뒤 장을 넘겨 보고, 가운데를 누르면 오늘 장으로 돌아와요.
 * 자정이 지나면 모두 오늘 장으로 돌아가요.
 */
public class IlryeokWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "kr.ieumfish.ilryeok.REFRESH";
    static final String ACTION_PREV = "kr.ieumfish.ilryeok.PREV";
    static final String ACTION_NEXT = "kr.ieumfish.ilryeok.NEXT";
    static final String ACTION_TODAY = "kr.ieumfish.ilryeok.TODAY";
    private static final int RED = Color.parseColor("#D9443A");
    private static final int INK = Color.parseColor("#222222");
    private static final String PREFS = "ilryeok";

    /** 이 위젯이 쓰는 모양 */
    int layout() {
        return R.layout.widget;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(c, getClass(), layout(), id));
        scheduleMidnight(c);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        String a = intent.getAction();
        if (a == null) return;
        if (ACTION_PREV.equals(a) || ACTION_NEXT.equals(a) || ACTION_TODAY.equals(a)) {
            int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return;
            int off = ACTION_TODAY.equals(a) ? 0 : offset(c, id) + (ACTION_PREV.equals(a) ? -1 : 1);
            setOffset(c, id, clampOffset(off));
            AppWidgetManager.getInstance(c).updateAppWidget(id, build(c, getClass(), layout(), id));
        } else if (ACTION_REFRESH.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            c.getSharedPreferences(PREFS, 0).edit().clear().apply();
            updateAll(c);
        }
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREFS, 0).edit();
        for (int id : ids) e.remove("off_" + id);
        e.apply();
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
        for (int id : ids) mgr.updateAppWidget(id, build(c, cls, layoutId, id));
    }

    private static int offset(Context c, int id) {
        return c.getSharedPreferences(PREFS, 0).getInt("off_" + id, 0);
    }

    private static void setOffset(Context c, int id, int off) {
        c.getSharedPreferences(PREFS, 0).edit().putInt("off_" + id, off).apply();
    }

    /** 2027년 1월 1일~12월 31일 안에서만 넘어가요 */
    private static int clampOffset(int off) {
        int base = Days.today().get(Calendar.DAY_OF_YEAR);
        int target = Math.max(1, Math.min(365, base + off));
        return target - base;
    }

    /** id가 0보다 작으면 미리보기용: 누르는 기능을 달지 않아요 */
    static RemoteViews build(Context c, Class<?> cls, int layoutId, int id) {
        int off = id >= 0 ? offset(c, id) : 0;
        Calendar day = Days.today();
        day.add(Calendar.DAY_OF_YEAR, off);
        String[] e = Days.entry(c, day);
        String who = e[0], hol = e[1], line = e[2];
        int dow = day.get(Calendar.DAY_OF_WEEK);
        boolean red = dow == Calendar.SUNDAY || !hol.isEmpty();

        RemoteViews v = new RemoteViews(c.getPackageName(), layoutId);
        String ym = Days.YEAR + " · " + (day.get(Calendar.MONTH) + 1) + "월";
        v.setTextViewText(R.id.ym, off == 0 ? ym : ym + " · 눌러서 오늘로");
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
        if (id >= 0) {
            v.setOnClickPendingIntent(R.id.prev, tap(c, cls, ACTION_PREV, id, 1));
            v.setOnClickPendingIntent(R.id.next, tap(c, cls, ACTION_NEXT, id, 2));
            v.setOnClickPendingIntent(R.id.root, tap(c, cls, ACTION_TODAY, id, 3));
        }
        return v;
    }

    private static PendingIntent tap(Context c, Class<?> cls, String action, int id, int kind) {
        Intent i = new Intent(c, cls).setAction(action)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        return PendingIntent.getBroadcast(c, id * 10 + kind, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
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
