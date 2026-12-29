package com.hellobrother.demo;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * HelloBrother non-Device-Owner kiosk demonstration.
 * Android's public startLockTask() API invokes user-approved screen pinning
 * when this package is not allowlisted by a Device/Profile Owner.
 * Screen pinning is NOT permanent device-owner kiosk mode: Android always
 * retains the system unpin gesture and emergency recovery controls.
 */
public class MainActivity extends Activity {
    private boolean pinRequestMade = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        enableImmersiveMode();
        showLockedScreen();
        // Let the first frame render before requesting Android's pin-app UI.
        getWindow().getDecorView().post(this::requestScreenPinning);
    }

    private void requestScreenPinning() {
        if (pinRequestMade || isFinishing()) return;
        pinRequestMade = true;
        try {
            // Without Device Owner, Android shows its own screen-pinning
            // confirmation (or starts pinning if the device setting permits).
            startLockTask();
        } catch (SecurityException | IllegalStateException e) {
            Toast.makeText(this,
                    "Android could not start screen pinning. Use the Android screen-pinning setting and try again.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showLockedScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = page();
        root.setPadding(dp(22), dp(22), dp(22), dp(24));

        TextView eyebrow = text("CYBERSECURITY TRAINING DEMO", 12, CYAN, true);
        eyebrow.setGravity(Gravity.CENTER);
        root.addView(eyebrow, fullWrap(0, dp(10)));

        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.cyber_guardian);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setBackground(round(0xff0b1b31, 20));
        art.setClipToOutline(true);
        root.addView(art, new LinearLayout.LayoutParams(-1, dp(300)));

        TextView title = text("HELLO BROTHER", 30, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, fullWrap(dp(20), dp(8)));

        TextView message = text("SCREEN PINNING MODE", 17, CYAN, true);
        message.setGravity(Gravity.CENTER);
        root.addView(message, fullWrap(0, dp(10)));

        TextView details = text(
                "HelloBrother will ask Android to pin this app. Accept the system prompt to keep this app in the foreground and prevent ordinary Home or app switching.\n\nAndroid still allows the device user to exit screen pinning with the system unpin gesture. Permanent lockdown is not available to a normal APK without managed-device enrollment.",
                14, 0xffc4d2e3, false);
        details.setGravity(Gravity.CENTER);
        root.addView(details, fullWrap(0, dp(22)));

        Button retry = button("REQUEST SCREEN PINNING");
        retry.setOnClickListener(v -> {
            pinRequestMade = false;
            requestScreenPinning();
        });
        root.addView(retry, fullWrap(0, dp(12)));

        TextView footer = text("ANDROID SYSTEM PINNING • USER APPROVAL REQUIRED", 10, 0xff7f93aa, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, fullWrap(0, 0));

        scroll.addView(root);
        setContentView(scroll);
        enableImmersiveMode();
    }

    private LinearLayout page() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff071321, 0xff101f35, 0xff071321}));
        return l;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xff061321);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(round(CYAN, 14));
        b.setAllCaps(false);
        return b;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout.LayoutParams fullWrap(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = top;
        p.bottomMargin = bottom;
        return p;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private static final int CYAN = 0xff43d9ff;

    private void enableImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enableImmersiveMode();
    }
}
