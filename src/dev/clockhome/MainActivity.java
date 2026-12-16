package dev.clockhome;

import android.app.Activity;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

public class MainActivity extends Activity implements SurfaceHolder.Callback {
    private MediaPlayer player;
    private SurfaceHolder holder;
    private boolean surfaceReady;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        w.setDecorFitsSystemWindows(false);
        w.getAttributes().layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);

        float d = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        SurfaceView sv = new SurfaceView(this);
        sv.getHolder().addCallback(this);
        root.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0xE6050810, 0x99050810, 0x14050810, 0x00000000, 0x66050810, 0xCC050810});
        g.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        shade.setBackground(g);
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        TextClock time = new TextClock(this);
        time.setFormat24Hour("HH:mm");
        time.setFormat12Hour("HH:mm");
        time.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        time.setTextSize(104);
        time.setTextColor(0xF2FFFFFF);
        time.setLetterSpacing(0.04f);
        time.setIncludeFontPadding(false);
        time.setShadowLayer(24 * d, 0, 4 * d, 0x66000000);
        col.addView(time, new LinearLayout.LayoutParams(-2, -2));

        View rule = new View(this);
        rule.setBackgroundColor(0xB3FFFFFF);
        LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams((int) (36 * d), (int) (1 * d));
        rl.topMargin = (int) (14 * d);
        rl.bottomMargin = (int) (16 * d);
        col.addView(rule, rl);

        TextClock date = new TextClock(this);
        date.setFormat24Hour("EEEE  ·  d MMMM");
        date.setFormat12Hour("EEEE  ·  d MMMM");
        date.setAllCaps(true);
        date.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        date.setTextSize(14);
        date.setLetterSpacing(0.32f);
        date.setTextColor(0xF2FFFFFF);
        date.setShadowLayer(12 * d, 0, 2 * d, 0x66000000);
        date.setOnLongClickListener(v -> {
            startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        });
        col.addView(date, new LinearLayout.LayoutParams(-2, -2));

        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        cp.topMargin = (int) (104 * d);
        root.addView(col, cp);

        setContentView(root);
        hideBars();
    }

    private void hideBars() {
        WindowInsetsController c = getWindow().getInsetsController();
        if (c != null) {
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        hideBars();
    }

    @Override
    public void onBackPressed() { /* home screen: ignore */ }

    private void startVideo() {
        if (!surfaceReady || player != null) return;
        try {
            player = new MediaPlayer();
            AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.wall);
            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            player.setDisplay(holder);
            player.setVolume(0f, 0f);
            player.setLooping(true);
            player.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
            player.setOnPreparedListener(MediaPlayer::start);
            player.prepareAsync();
        } catch (Exception e) {
            player = null;
        }
    }

    private void stopVideo() {
        if (player != null) { player.release(); player = null; }
    }

    @Override protected void onResume() { super.onResume(); startVideo(); }
    @Override protected void onPause() { stopVideo(); super.onPause(); }
    @Override public void surfaceCreated(SurfaceHolder h) { holder = h; surfaceReady = true; startVideo(); }
    @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int hh) {}
    @Override public void surfaceDestroyed(SurfaceHolder h) { surfaceReady = false; stopVideo(); }
}
