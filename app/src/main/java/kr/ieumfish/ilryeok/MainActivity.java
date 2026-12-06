package kr.ieumfish.ilryeok;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.ScrollView;
import android.widget.TextView;

/** 앱을 열면: 오늘 장 미리보기 + "홈 화면에 위젯 놓기" 단추 + 안내 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        int pad = dp(20);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#EAF3F8"));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, dp(36), pad, pad);
        scroll.addView(col);

        TextView title = text("괜찮아 일력 2027", 26, true);
        col.addView(title);
        TextView sub = text("이상한 생선가게 이음수산 · 날마다 캐릭터가 괜찮다고 말해 줘요", 14, false);
        sub.setTextColor(Color.parseColor("#5F6B73"));
        sub.setPadding(0, dp(4), 0, dp(16));
        col.addView(sub);

        // 오늘 장 미리보기 (위젯과 같은 모양)
        RemoteViews rv = IlryeokWidget.build(this, IlryeokWidget.class, R.layout.widget, -1);
        View preview = rv.apply(this, col);
        preview.setOnClickListener(null);
        FrameLayout frame = new FrameLayout(this);
        frame.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(130)));
        col.addView(frame);

        Button add = new Button(this);
        add.setText("가로형 위젯 놓기");
        add.setTextSize(17);
        add.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.topMargin = dp(20);
        col.addView(add, lp);

        Button addCard = new Button(this);
        addCard.setText("일력 한 장 위젯 놓기");
        addCard.setTextSize(17);
        addCard.setAllCaps(false);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp2.topMargin = dp(10);
        col.addView(addCard, lp2);

        TextView help = text(
                "단추가 안 되면 이렇게 놓아 주세요.\n\n"
                        + "1. 홈 화면 빈 곳을 길게 눌러요.\n"
                        + "2. '위젯'을 눌러요.\n"
                        + "3. '괜찮아 일력'을 찾아 가로형이나 한 장을 길게 눌러 홈 화면에 놓아요.\n\n"
                        + "날이 바뀌면 그날 장으로 넘어가요. 2027년 전에는 1월 1일 장이 보여요.\n"
                        + "인터넷 없이도 돌아가요.\n\n"
                        + "make life yummy · ieumfish.co.kr", 15, false);
        help.setPadding(0, dp(20), 0, 0);
        help.setLineSpacing(0, 1.3f);
        col.addView(help);

        add.setOnClickListener(x -> pin(IlryeokWidget.class, help));
        addCard.setOnClickListener(x -> pin(IlryeokCardWidget.class, help));

        // 화면 맨 위(상태 표시줄)와 맨 아래(내비게이션 막대)에 가리지 않게 여백 주기
        final int padTop = dp(28);
        scroll.setOnApplyWindowInsetsListener((v, ins) -> {
            col.setPadding(pad, ins.getSystemWindowInsetTop() + padTop, pad,
                    ins.getSystemWindowInsetBottom() + pad);
            return ins;
        });
        scroll.setClipToPadding(false);
        // 밝은 배경 위에서 상태 표시줄 글자를 어둡게
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        getWindow().setStatusBarColor(Color.parseColor("#EAF3F8"));

        setContentView(scroll);
        IlryeokWidget.updateAll(this);
    }

    private void pin(Class<?> cls, TextView help) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AppWidgetManager mgr = getSystemService(AppWidgetManager.class);
            if (mgr != null && mgr.isRequestPinAppWidgetSupported()) {
                mgr.requestPinAppWidget(new ComponentName(this, cls), null, null);
                return;
            }
        }
        help.setTextColor(Color.parseColor("#D9443A"));
    }

    private TextView text(String s, int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Color.parseColor("#222222"));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.START);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
