package com.example.yachtdice;

import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class SaveLoadActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> saveLauncher;
    private ActivityResultLauncher<String[]> loadLauncher;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        saveLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/plain"),
                this::saveToFile
        );

        loadLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::loadFromFile
        );

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(20), dp(20), dp(20));
        layout.setBackgroundColor(0xFF000000);

        // 시스템 상태 표시줄 여백
        ViewCompat.setOnApplyWindowInsetsListener(layout, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            view.setPadding(
                    dp(20),
                    dp(20) + systemBars.top,
                    dp(20),
                    dp(20) + systemBars.bottom
            );

            return windowInsets;
        });

        // 작은 뒤로 버튼
        TextView backButton = new TextView(this);
        backButton.setText("뒤로");
        backButton.setTextColor(0xFFFFFFFF);
        backButton.setTextSize(16);
        backButton.setGravity(Gravity.CENTER);
        backButton.setBackgroundResource(R.drawable.button_outline);

        LinearLayout.LayoutParams backParams =
                new LinearLayout.LayoutParams(dp(75), dp(38));

        backParams.gravity = Gravity.START;
        layout.addView(backButton, backParams);

        backButton.setOnClickListener(v -> finish());

        // 제목
        TextView title = new TextView(this);
        title.setText("저장 / 불러오기");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(40), 0, dp(40));
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
                "게임 진행 상태와 최고 기록을 파일로 저장하거나 불러올 수 있습니다."
        );
        description.setTextColor(0xFFFFFFFF);
        description.setTextSize(16);
        description.setGravity(Gravity.CENTER);
        layout.addView(description);

        TextView saveButton = createButton("저장");
        layout.addView(saveButton);

        TextView loadButton = createButton("불러오기");
        layout.addView(loadButton);

        saveButton.setOnClickListener(v ->
                saveLauncher.launch("YachtDice_Backup.txt")
        );

        loadButton.setOnClickListener(v ->
                loadLauncher.launch(new String[]{
                        "text/plain",
                        "application/octet-stream"
                })
        );

        setContentView(layout);
    }

    private void saveToFile(Uri uri) {
        if (uri == null) return;

        try {
            String backupText = BackupManager.exportData(this);

            OutputStream outputStream =
                    getContentResolver().openOutputStream(uri);

            if (outputStream == null) {
                throw new Exception("파일을 열 수 없습니다.");
            }

            try (OutputStreamWriter writer = new OutputStreamWriter(
                    outputStream, StandardCharsets.UTF_8)) {
                writer.write(backupText);
            }

            Toast.makeText(
                    this,
                    "게임 데이터가 저장되었습니다.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "저장에 실패했습니다: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void loadFromFile(Uri uri) {
        if (uri == null) return;

        try {
            InputStream inputStream =
                    getContentResolver().openInputStream(uri);

            if (inputStream == null) {
                throw new Exception("파일을 읽을 수 없습니다.");
            }

            StringBuilder text = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            inputStream,
                            StandardCharsets.UTF_8
                    ))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    text.append(line).append("\n");
                }
            }

            BackupManager.importData(this, text.toString());

            Toast.makeText(
                    this,
                    "게임 데이터를 불러왔습니다.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "불러오기에 실패했습니다: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private TextView createButton(String text) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(18);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(15), dp(15), dp(15), dp(15));
        button.setBackgroundResource(R.drawable.button_outline);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(55)
                );

        params.setMargins(0, dp(10), 0, dp(10));
        button.setLayoutParams(params);

        return button;
    }
}