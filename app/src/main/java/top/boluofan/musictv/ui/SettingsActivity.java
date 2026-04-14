package top.boluofan.musictv.ui;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import com.google.common.util.concurrent.ListenableFuture;
import android.content.ComponentName;
import top.boluofan.musictv.ConfigActivity;
import top.boluofan.musictv.MusicService;
import top.boluofan.musictv.R;
import top.boluofan.musictv.FloatingPlayerWindow;
import top.boluofan.musictv.api.LxRetrofitClient;
import top.boluofan.musictv.util.ThemeHelper;
import top.boluofan.musictv.util.ThemeManager;

public class SettingsActivity extends AppCompatActivity {
    private FloatingPlayerWindow floatingPlayerWindow;
    private MediaController player;
    private ListenableFuture<MediaController> controllerFuture;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        floatingPlayerWindow = new FloatingPlayerWindow(this);
        floatingPlayerWindow.connectToService();
        
        initViews();
    }

    private static final String EXTRA_SERVER_URL = "server_url";
    private static final String EXTRA_USERNAME = "username";
    
    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        String serverUrl = LxRetrofitClient.getServerUrl(this);
        String username = LxRetrofitClient.getUsername(this);
        
        LinearLayout layoutServerConfig = findViewById(R.id.layoutServerConfig);
        layoutServerConfig.setOnClickListener(v -> {
            Intent intent = new Intent(this, ConfigActivity.class);
            intent.putExtra(EXTRA_SERVER_URL, serverUrl);
            intent.putExtra(EXTRA_USERNAME, username);
            startActivity(intent);
        });

        LinearLayout layoutUserInfo = findViewById(R.id.layoutUserInfo);
        layoutUserInfo.setOnClickListener(v -> {
            if (LxRetrofitClient.isLoggedIn(this)) {
                Intent intent = new Intent(this, LibraryActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, ConfigActivity.class);
                intent.putExtra(EXTRA_SERVER_URL, serverUrl);
                startActivity(intent);
            }
        });
        
        LinearLayout layoutLogout = findViewById(R.id.layoutLogout);
        layoutLogout.setOnClickListener(v -> clearConfigAndLogout());
        
        TextView tvServerUrl = findViewById(R.id.tvServerUrl);
        tvServerUrl.setText(serverUrl);
        
        TextView tvUsername = findViewById(R.id.tvUsername);
        tvUsername.setText(username.isEmpty() ? "未登录" : username);
        
        ImageButton btnBackgroundPlay = findViewById(R.id.btnBackgroundPlay);
        LinearLayout layoutBackgroundPlay = findViewById(R.id.layoutBackgroundPlay);
        updateBackgroundPlayButton(btnBackgroundPlay);
        
        layoutBackgroundPlay.setOnClickListener(v -> {
            boolean newState = !LxRetrofitClient.getBackgroundPlay(this);
            LxRetrofitClient.setBackgroundPlay(this, newState);
            Toast.makeText(this, "后台播放: " + (newState ? "开启" : "关闭"), Toast.LENGTH_SHORT).show();
            updateBackgroundPlayButton(btnBackgroundPlay);
        });

        initThemeColor();

        ThemeHelper.onActivityCreated(this);
    }

    private void initThemeColor() {
        View viewThemeColorPreview = findViewById(R.id.viewThemeColorPreview);
        LinearLayout layoutThemeColor = findViewById(R.id.layoutThemeColor);

        int currentColor = ThemeManager.getAccentColor(this);
        updateThemeColorPreview(viewThemeColorPreview, currentColor);

        layoutThemeColor.setOnClickListener(v -> showThemePickerDialog(viewThemeColorPreview));
    }

    private void updateThemeColorPreview(View view, int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setSize(48, 48);
        drawable.setColor(color);
        view.setBackground(drawable);
    }

    private PopupWindow themePopupWindow;

    private void showThemePickerDialog(View colorPreviewView) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_theme_picker, null);
        LinearLayout container = dialogView.findViewById(R.id.layoutThemeOptions);

        themePopupWindow = new PopupWindow(dialogView,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true);
        themePopupWindow.setBackgroundDrawable(new ColorDrawable(0xCC000000));
        themePopupWindow.setFocusable(true);
        themePopupWindow.setOutsideTouchable(false);
        themePopupWindow.setClippingEnabled(false);

        int currentColor = ThemeManager.getAccentColor(this);
        LinearLayout selectedItemLayout = null;

        for (int i = 0; i < ThemeManager.PRESETS.length; i++) {
            ThemeManager.ThemePreset preset = ThemeManager.PRESETS[i];

            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.HORIZONTAL);
            itemLayout.setGravity(Gravity.CENTER_VERTICAL);
            itemLayout.setPadding(dp(16), dp(16), dp(16), dp(16));
            itemLayout.setFocusable(true);
            itemLayout.setClickable(true);

            if (preset.color == currentColor) {
                itemLayout.setBackgroundResource(R.drawable.selector_item_bg);
                selectedItemLayout = itemLayout;
            }

            // 颜色圆圈
            View colorCircle = new View(this);
            int circleSize = dp(28);
            GradientDrawable circleDrawable = new GradientDrawable();
            circleDrawable.setShape(GradientDrawable.OVAL);
            circleDrawable.setColor(preset.color);
            colorCircle.setBackground(circleDrawable);
            LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(circleSize, circleSize);
            colorCircle.setLayoutParams(circleParams);

            // 名称文字
            TextView nameText = new TextView(this);
            nameText.setText(preset.name);
            nameText.setTextSize(16);
            nameText.setTextColor(getResources().getColor(R.color.colorTextPrimary, getTheme()));
            nameText.setPadding(dp(16), 0, 0, 0);

            itemLayout.addView(colorCircle);
            itemLayout.addView(nameText);

            final int selectedColor = preset.color;
            final String presetName = preset.name;
            itemLayout.setOnClickListener(v -> {
                ThemeHelper.setThemeColor(this, selectedColor);
                updateThemeColorPreview(colorPreviewView, selectedColor);
                Toast.makeText(this, "主题已切换为: " + presetName, Toast.LENGTH_SHORT).show();
                themePopupWindow.dismiss();
            });

            container.addView(itemLayout);
        }

        // 取消按钮
        TextView tvCancel = dialogView.findViewById(R.id.tvCancel);
        tvCancel.setOnClickListener(v -> themePopupWindow.dismiss());

        // PopupWindow 按键监听，支持返回键关闭
        dialogView.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_BACK) {
                themePopupWindow.dismiss();
                return true;
            }
            return false;
        });

        View decorView = getWindow().getDecorView();
        themePopupWindow.showAtLocation(decorView, Gravity.CENTER, 0, 0);

        // 显示后设置焦点到当前选中项
        final LinearLayout finalSelectedItemLayout = selectedItemLayout;
        mainHandler.postDelayed(() -> {
            if (finalSelectedItemLayout != null) {
                finalSelectedItemLayout.requestFocus();
            }
        }, 100);
    }

    private int dp(int dpValue) {
        return (int) (dpValue * getResources().getDisplayMetrics().density);
    }
    
    private void updateBackgroundPlayButton(ImageButton btn) {
        boolean isEnabled = LxRetrofitClient.getBackgroundPlay(this);
        btn.setBackgroundResource(isEnabled ? R.drawable.toggle_on_new : R.drawable.toggle_off_new);
    }

    private void clearConfigAndLogout() {
        boolean backgroundPlay = LxRetrofitClient.getBackgroundPlay(this);
        
        if (!backgroundPlay && player != null) {
            player.stop();
            player.clearMediaItems();
        }
        if (!backgroundPlay && floatingPlayerWindow != null) {
            floatingPlayerWindow.release();
            floatingPlayerWindow = null;
        }
        LxRetrofitClient.clearConfig(this);
        Toast.makeText(this, "配置已清除", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, ConfigActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        ThemeHelper.onActivityResumed(this);
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, MusicService.class));
        controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                player = controllerFuture.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(this));
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (controllerFuture != null) {
            MediaController.releaseFuture(controllerFuture);
        }
    }
    
    @Override
    protected void onDestroy() {
        ThemeHelper.onActivityDestroyed(this);
        super.onDestroy();
        if (floatingPlayerWindow != null) {
            floatingPlayerWindow.release();
            floatingPlayerWindow = null;
        }
        if (themePopupWindow != null) {
            themePopupWindow.dismiss();
            themePopupWindow = null;
        }
    }
    
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            View currentFocus = getCurrentFocus();
            if (currentFocus != null && floatingPlayerWindow != null) {
                if (floatingPlayerWindow.handleLeftKey(currentFocus)) {
                    return true;
                }
            }
        }
        return super.onKeyDown(keyCode, event);
    }
}
