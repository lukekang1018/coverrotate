package com.example.coverrotate;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView status;
    private LinearLayout box;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        box.setFitsSystemWindows(true);
        status = new TextView(this);
        status.setTextSize(16);
        box.addView(status);

        button("① 다른 앱 위에 표시 허용", new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            }
        });
        mode("② 자동 회전 (네 방향)", null, "휴대폰을 접고 외부 화면에서 확인하세요.");
        mode("③ 5초 뒤 지금 방향 고정", RotateService.LOCK_LATER,
                "5초 안에 접고, 외부 화면을 켠 채 원하는 방향으로 들고 계세요. 진동하면 고정됩니다.");
        button("끄기", new View.OnClickListener() {
            public void onClick(View v) {
                getSharedPreferences("p", MODE_PRIVATE).edit().remove("mode").apply();
                stopService(new Intent(MainActivity.this, RotateService.class));
                status.setText("꺼짐");
            }
        });
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Activity.class.getMethod("requestPermissions", String[].class, int.class)
                        .invoke(this, new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            } catch (Exception ignored) { }
        }
    }

    private void button(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        box.addView(b);
    }

    private void mode(final String text, final String action, final String guide) {
        button(text, new View.OnClickListener() {
            public void onClick(View v) {
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    status.setText("먼저 ①번 권한을 허용해 주세요.");
                    return;
                }
                Intent i = new Intent(MainActivity.this, RotateService.class).setAction(action);
                try {
                    Context.class.getMethod("startForegroundService", Intent.class).invoke(MainActivity.this, i);
                    status.setText(text + "\n" + guide);
                } catch (Exception e) {
                    status.setText("시작 실패: " + e);
                }
            }
        });
    }

    @Override protected void onResume() {
        super.onResume();
        status.setText(Settings.canDrawOverlays(this) ? "권한 허용됨. 방향을 선택하세요." : "①번부터 눌러 주세요.");
    }
}
