package com.example.yachtdice;

import android.app.AlertDialog;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable autoRollRunnable;
    private boolean isInForeground = true;
    private final Random random = new Random();

    private ImageView[] diceViews;

    private int[] diceValues = {1, 2, 3, 4, 5};
    private boolean[] held = {false, false, false, false, false};

    private int remainingRolls = 3;
    private int currentTurn = 1;

    private boolean isAnimating = false;
    private boolean hasRolled = false;
    private boolean gameFinished = false;

    private TextView txtRollCount;
    private TextView btnRoll;
    private TextView txtTurn;

    private TextView[] upperScores;
    private TextView[] lowerScores;

    private boolean[] upperUsed = new boolean[6];
    private boolean[] lowerUsed = new boolean[6];

    private int[] confirmedUpperScores = new int[6];
    private int[] confirmedLowerScores = new int[6];

    private SoundPool soundPool;
    private int effectSoundId;
    private boolean soundLoaded = false;

    private boolean discardSavedGame = false;

    private final int[] animationValues = {4, 2, 6, 1, 5, 3};

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private static class Die {
        int value;
        boolean held;

        Die(int value, boolean held) {
            this.value = value;
            this.held = held;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_game);

        setupSystemInsets();
        setupSound();
        setupHomeButton();
        setupDice();
        setupRollButton();
        setupScoreViews();
        setupScreenSizes();
        setupScoreClickListeners();

        loadGameState();

        updateDiceImages();
        updateScoreDisplay();
        updateRollButton();
        scheduleAutoRoll();
    }

    private void setupSystemInsets() {
        ViewGroup content = findViewById(android.R.id.content);
        View root = content.getChildAt(0);

        int originalLeft = root.getPaddingLeft();
        int originalTop = root.getPaddingTop();
        int originalRight = root.getPaddingRight();
        int originalBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            view.setPadding(
                    originalLeft + systemBars.left,
                    originalTop + systemBars.top,
                    originalRight + systemBars.right,
                    originalBottom + systemBars.bottom
            );

            return windowInsets;
        });
    }

    private void setupSound() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                soundLoaded = true;
            }
        });

        effectSoundId = soundPool.load(this, R.raw.effect, 1);
    }

    private void playEffect() {

        android.content.SharedPreferences settings =
                getSharedPreferences(
                        "YachtDiceSettings",
                        MODE_PRIVATE
                );

        boolean soundEnabled = settings.getBoolean("sound", true);

        if (!soundEnabled) {
            return;
        }

        if (soundPool != null && soundLoaded) {
            soundPool.play(
                    effectSoundId,
                    1f,
                    1f,
                    1,
                    0,
                    1f
            );
        }
    }
    // 자동 굴리기 예약
    private void scheduleAutoRoll() {

        cancelAutoRoll();

        android.content.SharedPreferences settings =
                getSharedPreferences(
                        "YachtDiceSettings",
                        MODE_PRIVATE
                );

        boolean autoRollEnabled =
                settings.getBoolean("autoRoll", true);

        if (!autoRollEnabled ||
                !isInForeground ||
                isFinishing() ||
                gameFinished ||
                isAnimating ||
                hasRolled ||
                remainingRolls <= 0) {
            return;
        }

        autoRollRunnable = this::rollDice;

        handler.postDelayed(autoRollRunnable, 500);
    }

    // 자동 굴리기 취소
    private void cancelAutoRoll() {

        if (autoRollRunnable != null) {
            handler.removeCallbacks(autoRollRunnable);
            autoRollRunnable = null;
        }
    }
    private void setupHomeButton() {
        TextView btnHome = findViewById(R.id.btnHome);

        btnHome.setOnClickListener(v -> {
            if (!isAnimating) {
                showExitDialog();
            }
        });
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("게임 종료")
                .setMessage("진행 중인 게임을 종료하시겠습니까?")
                .setPositiveButton("종료", (dialog, which) -> {
                    playEffect();

                    discardSavedGame = true;
                    GameStateManager.clearGame(this);

                    finish();
                })
                .setNegativeButton("게임 계속하기", (dialog, which) -> {
                    playEffect();
                    dialog.dismiss();
                })
                .show();
    }

    private void setupDice() {
        diceViews = new ImageView[]{
                findViewById(R.id.dice1),
                findViewById(R.id.dice2),
                findViewById(R.id.dice3),
                findViewById(R.id.dice4),
                findViewById(R.id.dice5)
        };

        for (int i = 0; i < diceViews.length; i++) {
            final int index = i;

            diceViews[i].setOnClickListener(v -> {
                if (isAnimating || !hasRolled || remainingRolls == 3) {
                    return;
                }

                held[index] = !held[index];

                playEffect();
                updateDiceImages();
                updateRollButton();
                saveGameState();
            });
        }
    }

    private void setupRollButton() {
        txtRollCount = findViewById(R.id.txtRollCount);
        btnRoll = findViewById(R.id.btnRoll);
        txtTurn = findViewById(R.id.txtTurn);

        btnRoll.setOnClickListener(v -> {
            if (isAnimating || remainingRolls <= 0) {
                return;
            }

            cancelAutoRoll();
            rollDice();
        });
    }

    private void setupScoreViews() {
        upperScores = new TextView[]{
                findViewById(R.id.upperScore1),
                findViewById(R.id.upperScore2),
                findViewById(R.id.upperScore3),
                findViewById(R.id.upperScore4),
                findViewById(R.id.upperScore5),
                findViewById(R.id.upperScore6)
        };

        lowerScores = new TextView[]{
                findViewById(R.id.lowerScore1),
                findViewById(R.id.lowerScore2),
                findViewById(R.id.lowerScore3),
                findViewById(R.id.lowerScore4),
                findViewById(R.id.lowerScore5),
                findViewById(R.id.lowerScore6)
        };
    }

    private void setupScoreClickListeners() {
        for (int i = 0; i < 6; i++) {
            final int index = i;

            upperScores[i].setOnClickListener(v -> {
                confirmScore(true, index);
            });

            lowerScores[i].setOnClickListener(v -> {
                confirmScore(false, index);
            });
        }
    }

    private void setupScreenSizes() {
        int[] categoryIds = {
                R.id.lowerName1,
                R.id.lowerName2,
                R.id.lowerName3,
                R.id.lowerName4,
                R.id.lowerName5,
                R.id.lowerName6
        };

        for (int id : categoryIds) {
            TextView category = findViewById(id);

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) category.getLayoutParams();

            params.setMargins(0, 0, 0, 0);
            category.setLayoutParams(params);

            category.setBackgroundResource(R.drawable.category_cell);
            category.setTextSize(15);
        }

        LinearLayout scoreBoard = findViewById(R.id.scoreBoard);

        for (int i = 0; i < scoreBoard.getChildCount(); i++) {
            View row = scoreBoard.getChildAt(i);

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) row.getLayoutParams();

            params.height = dp(78);
            row.setLayoutParams(params);
        }

        for (TextView score : upperScores) {
            score.setTextSize(28);
        }

        for (TextView score : lowerScores) {
            score.setTextSize(28);
        }

        TextView txtBonus = findViewById(R.id.txtBonus);
        TextView txtTotal = findViewById(R.id.txtTotal);

        txtBonus.setTextSize(23);
        txtTotal.setTextSize(23);

        LinearLayout diceContainer = findViewById(R.id.diceContainer);

        ViewGroup.LayoutParams containerParams =
                diceContainer.getLayoutParams();

        containerParams.height = dp(100);
        diceContainer.setLayoutParams(containerParams);

        for (ImageView dice : diceViews) {
            ViewGroup.LayoutParams params = dice.getLayoutParams();
            params.height = dp(78);
            dice.setLayoutParams(params);
        }

        ViewGroup.LayoutParams rollParams = btnRoll.getLayoutParams();

        rollParams.width = dp(110);
        rollParams.height = dp(60);

        btnRoll.setLayoutParams(rollParams);
        btnRoll.setTextSize(24);
    }

    private void rollDice() {
        isAnimating = true;
        playEffect();

        int[] rolledValues = new int[5];

        for (int i = 0; i < 5; i++) {
            if (held[i]) {
                rolledValues[i] = diceValues[i];
            } else {
                rolledValues[i] = random.nextInt(6) + 1;
            }
        }

        remainingRolls--;
        updateRollButton();

        for (int i = 0; i < 5; i++) {
            final int index = i;

            if (held[index]) {
                continue;
            }

            final int finalValue = rolledValues[index];

            for (int step = 0; step <= animationValues.length; step++) {
                final int animationStep = step;

                handler.postDelayed(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    int displayValue;

                    if (animationStep == animationValues.length) {
                        displayValue = finalValue;
                    } else {
                        displayValue = animationValues[animationStep];
                    }

                    diceViews[index].setImageResource(
                            getDiceResource(displayValue)
                    );

                    if (animationStep < animationValues.length) {
                        playEffect();
                    }

                }, index * 50L + step * 100L);
            }
        }

        long finishDelay = 5 * 50L + 7 * 100L + 150L;

        handler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }

            ArrayList<Die> finalDice = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                finalDice.add(new Die(rolledValues[i], held[i]));
            }

            Collections.sort(finalDice, new Comparator<Die>() {
                @Override
                public int compare(Die first, Die second) {
                    return Integer.compare(first.value, second.value);
                }
            });

            for (int i = 0; i < 5; i++) {
                diceValues[i] = finalDice.get(i).value;
                held[i] = finalDice.get(i).held;
            }

            hasRolled = true;

            updateDiceImages();
            updateScoreDisplay();

            isAnimating = false;
            updateRollButton();

            saveGameState();

        }, finishDelay);
    }

    private int[] calculateScores() {
        int[] scores = new int[12];

        int[] counts = new int[7];
        int total = 0;

        for (int value : diceValues) {
            counts[value]++;
            total += value;
        }

        for (int value = 1; value <= 6; value++) {
            scores[value - 1] = counts[value] * value;
        }

        for (int value = 1; value <= 6; value++) {
            if (counts[value] >= 4) {
                scores[6] = total;
                break;
            }
        }

        boolean hasThree = false;
        boolean hasTwo = false;

        for (int value = 1; value <= 6; value++) {
            if (counts[value] == 3) {
                hasThree = true;
            } else if (counts[value] == 2) {
                hasTwo = true;
            }
        }

        scores[7] = (hasThree && hasTwo) ? total : 0;

        boolean smallStraight =
                (counts[1] > 0 && counts[2] > 0 &&
                        counts[3] > 0 && counts[4] > 0) ||
                        (counts[2] > 0 && counts[3] > 0 &&
                                counts[4] > 0 && counts[5] > 0) ||
                        (counts[3] > 0 && counts[4] > 0 &&
                                counts[5] > 0 && counts[6] > 0);

        scores[8] = smallStraight ? 15 : 0;

        boolean largeStraight =
                (counts[1] == 1 && counts[2] == 1 &&
                        counts[3] == 1 && counts[4] == 1 &&
                        counts[5] == 1) ||
                        (counts[2] == 1 && counts[3] == 1 &&
                                counts[4] == 1 && counts[5] == 1 &&
                                counts[6] == 1);

        scores[9] = largeStraight ? 30 : 0;

        for (int value = 1; value <= 6; value++) {
            if (counts[value] == 5) {
                scores[10] = 50;
                break;
            }
        }

        scores[11] = total;

        return scores;
    }

    private void updateScoreDisplay() {
        int[] previewScores = calculateScores();

        for (int i = 0; i < 6; i++) {
            if (upperUsed[i]) {
                upperScores[i].setText(
                        String.valueOf(confirmedUpperScores[i])
                );
                upperScores[i].setTextColor(Color.WHITE);
            } else if (hasRolled) {
                upperScores[i].setText(
                        String.valueOf(previewScores[i])
                );
                upperScores[i].setTextColor(Color.GRAY);
            } else {
                upperScores[i].setText("");
            }
        }

        for (int i = 0; i < 6; i++) {
            if (lowerUsed[i]) {
                lowerScores[i].setText(
                        String.valueOf(confirmedLowerScores[i])
                );
                lowerScores[i].setTextColor(Color.WHITE);
            } else if (hasRolled) {
                lowerScores[i].setText(
                        String.valueOf(previewScores[i + 6])
                );
                lowerScores[i].setTextColor(Color.GRAY);
            } else {
                lowerScores[i].setText("");
            }
        }

        updateBonus();
        updateTotal();
    }

    private void confirmScore(boolean isUpper, int index) {
        if (!hasRolled || isAnimating) {
            Toast.makeText(
                    this,
                    "주사위를 먼저 굴려 주십시오.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (isUpper && upperUsed[index]) {
            return;
        }

        if (!isUpper && lowerUsed[index]) {
            return;
        }

        playEffect();

        int[] previewScores = calculateScores();

        if (isUpper) {
            upperUsed[index] = true;
            confirmedUpperScores[index] = previewScores[index];
        } else {
            lowerUsed[index] = true;
            confirmedLowerScores[index] = previewScores[index + 6];
        }

        updateScoreDisplay();

        int completedCount = 0;

        for (boolean used : upperUsed) {
            if (used) {
                completedCount++;
            }
        }

        for (boolean used : lowerUsed) {
            if (used) {
                completedCount++;
            }
        }

        if (completedCount >= 12) {
            gameFinished = true;
            GameStateManager.clearGame(this);
            showGameFinishedDialog();
            return;
        }

        startNextTurn();
        saveGameState();
    }

    private void startNextTurn() {
        currentTurn++;

        remainingRolls = 3;
        hasRolled = false;

        for (int i = 0; i < 5; i++) {
            diceValues[i] = i + 1;
            held[i] = false;
        }

        txtTurn.setText("Turn " + currentTurn + "/12");

        updateDiceImages();
        updateScoreDisplay();
        updateRollButton();
        scheduleAutoRoll();
    }

    private void updateBonus() {
        int confirmedTotal = 0;

        for (int score : confirmedUpperScores) {
            confirmedTotal += score;
        }

        TextView txtBonus = findViewById(R.id.txtBonus);

        if (confirmedTotal >= 63) {
            txtBonus.setText("+35");
        } else {
            txtBonus.setText(confirmedTotal + " / 63");
        }
    }

    private void updateTotal() {
        TextView txtTotal = findViewById(R.id.txtTotal);
        txtTotal.setText(String.valueOf(getFinalTotal()));
    }

    private int getFinalTotal() {
        int total = 0;

        for (int score : confirmedUpperScores) {
            total += score;
        }

        for (int score : confirmedLowerScores) {
            total += score;
        }

        int upperTotal = 0;

        for (int score : confirmedUpperScores) {
            upperTotal += score;
        }

        if (upperTotal >= 63) {
            total += 35;
        }

        return total;
    }

    // 게임 종료 후 기록 저장 여부 확인
    private void showGameFinishedDialog() {
        updateScoreDisplay();

        int finalScore = getFinalTotal();

        if (!RecordManager.canAddRecord(this, finalScore)) {
            new AlertDialog.Builder(this)
                    .setTitle("게임 종료")
                    .setMessage(
                            "모든 족보의 점수 기록이 완료되었습니다.\n" +
                                    "최종 점수: " + finalScore + "점\n\n" +
                                    "현재 기록 순위에 진입하지 못했습니다."
                    )
                    .setCancelable(false)
                    .setPositiveButton("확인", (dialog, which) -> {
                        playEffect();
                        finish();
                    })
                    .show();

            return;
        }

        android.content.SharedPreferences settings =
                getSharedPreferences("YachtDiceSettings", MODE_PRIVATE);

        boolean alwaysSave = settings.getBoolean("alwaysSave", false);

        if (alwaysSave) {
            showNameInputDialog(finalScore);
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("게임 종료")
                .setMessage(
                        "모든 족보의 점수 기록이 완료되었습니다.\n" +
                                "최종 점수: " + finalScore + "점"
                )
                .setCancelable(false)
                .setPositiveButton("저장", (dialog, which) -> {
                    playEffect();
                    showNameInputDialog(finalScore);
                })
                .setNegativeButton("건너뛰기", (dialog, which) -> {
                    playEffect();
                    finish();
                })
                .show();
    }

    // 이름 입력창
    private void showNameInputDialog(int finalScore) {
        EditText nameInput = new EditText(this);

        nameInput.setSingleLine(true);
        nameInput.setHint("이름을 입력해 주십시오.");
        nameInput.setInputType(InputType.TYPE_CLASS_TEXT);
        nameInput.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(10)
        });

        int padding = dp(20);
        nameInput.setPadding(padding, padding, padding, padding);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("기록 저장")
                .setMessage("기록에 표시할 이름을 입력해 주십시오.")
                .setView(nameInput)
                .setCancelable(false)
                .setPositiveButton("저장", null)
                .setNegativeButton("취소", (d, which) -> {
                    playEffect();
                    finish();
                })
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        String name = nameInput.getText()
                                .toString()
                                .trim();

                        if (name.isEmpty()) {
                            nameInput.setError(
                                    "이름을 입력해 주십시오."
                            );
                            return;
                        }

                        boolean saved = RecordManager.addRecord(
                                this,
                                name,
                                finalScore
                        );

                        if (!saved) {
                            Toast.makeText(
                                    this,
                                    "기록을 저장하지 못했습니다.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        playEffect();
                        dialog.dismiss();
                        openRecordsScreen();
                    });
        });

        dialog.show();
    }

    // 기록 화면으로 이동
    private void openRecordsScreen() {
        Intent intent = new Intent(
                GameActivity.this,
                RecordsActivity.class
        );

        startActivity(intent);
        finish();
    }

    private void updateDiceImages() {
        for (int i = 0; i < 5; i++) {
            diceViews[i].setImageResource(
                    getDiceResource(diceValues[i])
            );

            if (held[i]) {
                diceViews[i].setBackgroundResource(
                        R.drawable.dice_held
                );
            } else {
                diceViews[i].setBackgroundResource(0);
            }
        }
    }

    private int getDiceResource(int value) {
        switch (value) {
            case 1:
                return R.drawable.dice1;
            case 2:
                return R.drawable.dice2;
            case 3:
                return R.drawable.dice3;
            case 4:
                return R.drawable.dice4;
            case 5:
                return R.drawable.dice5;
            default:
                return R.drawable.dice6;
        }
    }

    private void updateRollButton() {
        txtRollCount.setText(remainingRolls + " / 3");

        txtTurn.setText("Turn " + currentTurn + "/12");

        boolean allHeld = true;

        for (boolean value : held) {
            if (!value) {
                allHeld = false;
                break;
            }
        }

        boolean enabled =
                remainingRolls > 0 && !allHeld && !isAnimating;

        btnRoll.setEnabled(enabled);
        btnRoll.setAlpha(enabled ? 1f : 0.4f);
    }

    // 게임 상태 저장
    private void saveGameState() {
        if (gameFinished || discardSavedGame) {
            return;
        }

        GameStateManager.saveGame(
                this,
                diceValues,
                held,
                remainingRolls,
                currentTurn,
                hasRolled,
                upperUsed,
                lowerUsed,
                confirmedUpperScores,
                confirmedLowerScores
        );
    }

    // 저장된 게임 상태 불러오기
    private void loadGameState() {
        int[] savedRemainingRolls = new int[1];
        int[] savedCurrentTurn = new int[1];
        boolean[] savedHasRolled = new boolean[1];

        boolean loaded = GameStateManager.loadGame(
                this,
                diceValues,
                held,
                savedRemainingRolls,
                savedCurrentTurn,
                savedHasRolled,
                upperUsed,
                lowerUsed,
                confirmedUpperScores,
                confirmedLowerScores
        );

        if (loaded) {
            remainingRolls = savedRemainingRolls[0];
            currentTurn = savedCurrentTurn[0];
            hasRolled = savedHasRolled[0];

            Toast.makeText(
                    this,
                    "저장된 게임을 불러왔습니다.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();

        isInForeground = true;

        scheduleAutoRoll();
    }
    @Override
    protected void onPause() {
        isInForeground = false;

        cancelAutoRoll();

        super.onPause();

        if (!isAnimating) {
            saveGameState();
        }
    }

    @Override
    public void onBackPressed() {
        if (!isAnimating) {
            showExitDialog();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);

        if (!isAnimating) {
            saveGameState();
        }

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        super.onDestroy();
    }
}