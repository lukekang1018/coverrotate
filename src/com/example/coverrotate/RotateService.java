package com.example.coverrotate;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;

/** 외부 화면(display 1)에 보이지 않는 창을 띄워 화면 방향을 요청한다. */
public class RotateService extends Service implements DisplayManager.DisplayListener {
    static final int COVER_ID = 1;
    static final String STOP = "stop";
    static final String LOCK_LATER = "lock_later";
    static final int LOCK_DELAY_MS = 5000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** 창을 다시 만들지 않고 값만 바꿔야 지금 방향이 유지된다. */
    private final Runnable lock = new Runnable() {
        public void run() {
            if (overlay == null) return;
            WindowManager.LayoutParams p = (WindowManager.LayoutParams) overlay.getLayoutParams();
            orientation = p.screenOrientation = 14 /* SCREEN_ORIENTATION_LOCKED */;
            windows.updateViewLayout(overlay, p);
            ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(200);
        }
    };
    private DisplayManager displays;
    private WindowManager windows;
    private View overlay;
    private int orientation;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        displays = (DisplayManager) getSystemService(DISPLAY_SERVICE);
        displays.registerDisplayListener(this, new Handler(Looper.getMainLooper()));
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, notification());
        if (intent != null && STOP.equals(intent.getAction())) {
            prefs().edit().remove("mode").apply();
            stopSelf();
            return START_NOT_STICKY;
        }
        handler.removeCallbacks(lock);
        orientation = 10 /* FULL_SENSOR */;
        if (intent != null && LOCK_LATER.equals(intent.getAction())) {
            if (overlay == null) attach();
            else {
                WindowManager.LayoutParams p = (WindowManager.LayoutParams) overlay.getLayoutParams();
                p.screenOrientation = orientation;
                windows.updateViewLayout(overlay, p);
            }
            handler.postDelayed(lock, LOCK_DELAY_MS);
        } else {
            attach();
        }
        return START_STICKY;
    }

    private SharedPreferences prefs() { return getSharedPreferences("p", MODE_PRIVATE); }

    private void attach() {
        detach();
        Display cover = displays.getDisplay(COVER_ID);
        if (cover == null || !Settings.canDrawOverlays(this)) return;
        try {
            Context c = createDisplayContext(cover);
            windows = (WindowManager) c.getSystemService(WINDOW_SERVICE);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(1, 1,
                    2038 /* TYPE_APPLICATION_OVERLAY */,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.LEFT;
            p.screenOrientation = orientation;
            View v = new View(c);
            windows.addView(v, p);
            overlay = v;
        } catch (RuntimeException e) {
            Toast.makeText(this, "외부 화면에 적용 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void detach() {
        if (overlay == null) return;
        try { windows.removeViewImmediate(overlay); } catch (RuntimeException ignored) { }
        overlay = null;
    }

    /** 알림 채널은 API 26부터라서 리플렉션으로 만든다(빌드 SDK가 23). */
    private Notification notification() {
        Notification.Builder b = new Notification.Builder(this);
        try {
            Class<?> ch = Class.forName("android.app.NotificationChannel");
            Object channel = ch.getConstructor(String.class, CharSequence.class, int.class)
                    .newInstance("run", "회전 실행 중", 2);
            NotificationManager.class.getMethod("createNotificationChannel", ch)
                    .invoke(getSystemService(NOTIFICATION_SERVICE), channel);
            Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, "run");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        PendingIntent stop = PendingIntent.getService(this, 0,
                new Intent(this, RotateService.class).setAction(STOP), 0x04000000 /* IMMUTABLE */);
        return b.setSmallIcon(R.drawable.icon).setContentTitle("외부 화면 회전 켜짐")
                .setContentText("눌러서 끄기").setContentIntent(stop).setOngoing(true).build();
    }

    @Override public void onDisplayAdded(int id) { if (id == COVER_ID) attach(); }
    @Override public void onDisplayRemoved(int id) { if (id == COVER_ID) detach(); }
    @Override public void onDisplayChanged(int id) {
        if (id == COVER_ID && overlay == null) attach();
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(lock);
        displays.unregisterDisplayListener(this);
        detach();
        super.onDestroy();
    }
}
