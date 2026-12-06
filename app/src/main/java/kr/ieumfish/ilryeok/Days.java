package kr.ieumfish.ilryeok;

import android.content.Context;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;

/** 2027 괜찮아 일력 365장. assets/days.json = [[화자, 공휴일, 한 마디], ...] */
final class Days {
    static final int YEAR = 2027;
    private static JSONArray cache;

    /** 오늘 장. 2027년이 아니면 1월 1일 장. */
    static Calendar today() {
        Calendar now = Calendar.getInstance();
        Calendar d = Calendar.getInstance();
        d.clear();
        if (now.get(Calendar.YEAR) == YEAR) {
            d.set(YEAR, now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        } else {
            d.set(YEAR, Calendar.JANUARY, 1);
        }
        return d;
    }

    /** {화자, 공휴일, 한 마디} */
    static String[] entry(Context c, Calendar day) {
        try {
            JSONArray all = load(c);
            JSONArray e = all.getJSONArray(day.get(Calendar.DAY_OF_YEAR) - 1);
            return new String[]{e.getString(0), e.getString(1), e.getString(2)};
        } catch (Exception ex) {
            return new String[]{"쌩쌩", "", "오늘도 괜찮아요."};
        }
    }

    static int face(String who) {
        switch (who) {
            case "생강": return R.drawable.face_saenggang;
            case "선도님": return R.drawable.face_seondo;
            case "치즈와 네오": return R.drawable.face_cheese;
            default: return R.drawable.face_ssaeng;
        }
    }

    static final String[] DOW = {"", "일요일", "월요일", "화요일", "수요일", "목요일", "금요일", "토요일"};

    private static synchronized JSONArray load(Context c) throws Exception {
        if (cache != null) return cache;
        try (InputStream in = c.getAssets().open("days.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            cache = new JSONArray(new String(out.toByteArray(), StandardCharsets.UTF_8));
        }
        return cache;
    }

    private Days() {}
}
