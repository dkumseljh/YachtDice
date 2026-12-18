package com.example.yachtdice;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private boolean savedGameDialogShown = false;
    private boolean returnToRulePrompt = false;

    private SharedPreferences settings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        settings = getSharedPreferences(
                "YachtDiceSettings",
                MODE_PRIVATE
        );

        TextView btnGameStart = findViewById(R.id.btnGameStart);
        TextView btnRecords = findViewById(R.id.btnRecords);
        TextView btnHowToPlay = findViewById(R.id.btnHowToPlay);
        TextView btnSaveLoad = findViewById(R.id.btnSaveLoad);
        TextView btnSettings = findViewById(R.id.btnSettings);

        // 게임 시작
        btnGameStart.setOnClickListener(v -> {
            if (GameStateManager.hasSavedGame(this)) {
                showSavedGameDialog();
            } else {
                startNewGame();
            }
        });

        // 기록 확인
        btnRecords.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RecordsActivity.class
            );
            startActivity(intent);
        });

        // 게임 방법
        btnHowToPlay.setOnClickListener(v -> {
            returnToRulePrompt = false;

            Intent intent = new Intent(
                    MainActivity.this,
                    HowToPlayActivity.class
            );

            startActivity(intent);
        });

        // 저장 / 불러오기
        btnSaveLoad.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    SaveLoadActivity.class
            );
            startActivity(intent);
        });

        // 설정
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            );
            startActivity(intent);
        });

        // 앱 실행 시 저장된 게임 확인
        getWindow().getDecorView().post(() -> {
            if (GameStateManager.hasSavedGame(this)) {
                showSavedGameDialog();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // 게임 방법 화면에서 돌아온 경우
        if (returnToRulePrompt) {
            returnToRulePrompt = false;
            showRulePrompt(true);
        }
    }

    // 저장된 게임 확인
    private void showSavedGameDialog() {

        if (savedGameDialogShown) {
            return;
        }

        savedGameDialogShown = true;

        new AlertDialog.Builder(this)
                .setTitle("저장된 게임이 있습니다")
                .setMessage(
                        "이전에 진행하던 게임이 있습니다.\n" +
                                "원하는 작업을 선택해 주세요."
                )
                .setPositiveButton("이어하기", (dialog, which) -> {
                    startGameActivity();
                })
                .setNegativeButton("새 게임", (dialog, which) -> {
                    showNewGameConfirmDialog();
                })
                .setNeutralButton("취소", (dialog, which) -> {
                    savedGameDialogShown = false;
                })
                .setOnCancelListener(dialog -> {
                    savedGameDialogShown = false;
                })
                .show();
    }

    // 새 게임 시작 확인
    private void showNewGameConfirmDialog() {

        new AlertDialog.Builder(this)
                .setTitle("새 게임 시작")
                .setMessage(
                        "기존 진행 상황이 삭제됩니다.\n" +
                                "새 게임을 시작하시겠습니까?"
                )
                .setPositiveButton("시작", (dialog, which) -> {
                    GameStateManager.clearGame(this);
                    showRulePrompt(false);
                })
                .setNegativeButton("취소", (dialog, which) -> {
                    savedGameDialogShown = false;
                })
                .show();
    }

    // 새 게임 시작
    private void startNewGame() {
        GameStateManager.clearGame(this);
        showRulePrompt(false);
    }

    // 규칙 안내 표시 여부 확인
    private void showRulePrompt(boolean forceShow) {

        boolean showRule = settings.getBoolean(
                "showRule",
                true
        );

        if (!showRule && !forceShow) {
            startGameActivity();
            return;
        }

        showRuleDialog();
    }

    // 규칙 안내 팝업
    private void showRuleDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(20, 10, 20, 5);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setText("다시 표시하지 않기");
        checkBox.setTextColor(0xFF000000);

        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(
                        0xFF000000
                )
        );

        checkBox.setGravity(Gravity.CENTER_VERTICAL);

        layout.addView(checkBox);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Yacht Dice")
                .setMessage("규칙을 알고 계십니까?")
                .setView(layout)
                .setPositiveButton("규칙 보기", null)
                .setNegativeButton("건너뛰기", null)
                .setCancelable(false)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        saveRuleSetting(checkBox.isChecked());

                        returnToRulePrompt = true;

                        dialog.dismiss();

                        Intent intent = new Intent(
                                MainActivity.this,
                                HowToPlayActivity.class
                        );

                        startActivity(intent);
                    });

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setOnClickListener(v -> {

                        saveRuleSetting(checkBox.isChecked());

                        dialog.dismiss();

                        startGameActivity();
                    });
        });

        dialog.show();
    }

    // 규칙 안내 설정 저장
    private void saveRuleSetting(boolean doNotShowAgain) {

        settings.edit()
                .putBoolean("showRule", !doNotShowAgain)
                .apply();
    }

    // 게임 화면 이동
    private void startGameActivity() {

        Intent intent = new Intent(
                MainActivity.this,
                GameActivity.class
        );

        startActivity(intent);
    }
}