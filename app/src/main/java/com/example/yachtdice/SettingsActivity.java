package com.example.yachtdice;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences settings;

    private final int WHITE = Color.WHITE;
    private final int BLACK = Color.BLACK;
    private final int GRAY = 0xFF666666;
    private final int DARK_GRAY = 0xFF333333;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        settings = getSharedPreferences(
                "YachtDiceSettings",
                MODE_PRIVATE
        );

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(20));
        layout.setBackgroundColor(BLACK);

        // 시스템 상태 표시줄과 겹치지 않도록 설정
        ViewCompat.setOnApplyWindowInsetsListener(layout, (view, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            view.setPadding(
                    dp(20),
                    dp(10) + systemBars.top,
                    dp(20),
                    dp(20) + systemBars.bottom
            );

            return insets;
        });

        // 뒤로 버튼
        TextView backButton = new TextView(this);

        backButton.setText("뒤로");
        backButton.setTextColor(Color.WHITE);
        backButton.setTextSize(15);
        backButton.setGravity(Gravity.CENTER);
        backButton.setBackgroundResource(R.drawable.button_outline);

        LinearLayout.LayoutParams backParams =
                new LinearLayout.LayoutParams(
                        dp(75),
                        dp(38)
                );

        backParams.gravity = Gravity.LEFT;
        backButton.setLayoutParams(backParams);

        layout.addView(backButton);

        backButton.setOnClickListener(v -> finish());

        // 제목
        TextView title = new TextView(this);
        title.setText("설정");
        title.setTextColor(WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(35), 0, dp(35));

        layout.addView(title);

        // 설정 항목
        addSwitch(layout, "주사위 효과음", "sound", true);

        addSwitch(
                layout,
                "게임 시작 시 규칙 안내",
                "showRule",
                true
        );

        addSwitch(
                layout,
                "게임 종료 후 자동 저장",
                "alwaysSave",
                false
        );

        addSwitch(
                layout,
                "첫 주사위 자동 굴리기",
                "autoRoll",
                true
        );

        // 기록 초기화
        TextView resetButton = createButton("기록 초기화");

        LinearLayout.LayoutParams resetParams =
                (LinearLayout.LayoutParams) resetButton.getLayoutParams();

        resetParams.topMargin = dp(15);
        resetButton.setLayoutParams(resetParams);

        layout.addView(resetButton);

        resetButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("기록 초기화")
                    .setMessage("모든 기록을 삭제하시겠습니까?")
                    .setPositiveButton("초기화", (dialog, which) -> {
                        RecordManager.clearRecords(this);

                        Toast.makeText(
                                this,
                                "기록이 초기화되었습니다.",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("취소", null)
                    .show();
        });

        setContentView(layout);
    }

    // 설정 스위치 생성
    private void addSwitch(
            LinearLayout layout,
            String title,
            String key,
            boolean defaultValue
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(48)
                );

        rowParams.setMargins(0, dp(5), 0, dp(5));
        row.setLayoutParams(rowParams);

        TextView label = new TextView(this);
        label.setText(title);
        label.setTextColor(WHITE);
        label.setTextSize(16);

        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        row.addView(label, labelParams);

        Switch settingSwitch = new Switch(this);

        boolean savedValue = settings.getBoolean(key, defaultValue);
        settingSwitch.setChecked(savedValue);

        // ON/OFF 색상 구분
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };

        int[] thumbColors = new int[]{
                WHITE,
                GRAY
        };

        int[] trackColors = new int[]{
                0xFFAAAAAA,
                DARK_GRAY
        };

        settingSwitch.setThumbTintList(
                new ColorStateList(states, thumbColors)
        );

        settingSwitch.setTrackTintList(
                new ColorStateList(states, trackColors)
        );

        settingSwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settings.edit()
                            .putBoolean(key, isChecked)
                            .apply();
                }
        );

        row.addView(settingSwitch);

        layout.addView(row);
    }

    // 버튼 생성
    private TextView createButton(String text) {

        TextView button = new TextView(this);

        button.setText(text);
        button.setTextColor(WHITE);
        button.setTextSize(18);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundResource(R.drawable.button_outline);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(55)
                );

        params.setMargins(0, dp(5), 0, dp(5));

        button.setLayoutParams(params);

        return button;
    }
}