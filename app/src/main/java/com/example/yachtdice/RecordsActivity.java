package com.example.yachtdice;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class RecordsActivity extends AppCompatActivity {

    private LinearLayout recordList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        View root = findViewById(android.R.id.content).getRootView();

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.btnRecordsHome),
                (view, windowInsets) -> {

                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setTranslationY(systemBars.top);

                    return windowInsets;
                }
        );

        recordList = findViewById(R.id.recordList);

        TextView btnHome = findViewById(R.id.btnRecordsHome);
        btnHome.setOnClickListener(v -> finish());

        displayRecords();
    }

    private void displayRecords() {

        recordList.removeAllViews();

        ArrayList<RecordManager.Record> records =
                RecordManager.getRecords(this);

        if (records.isEmpty()) {

            TextView emptyText = new TextView(this);

            emptyText.setText("저장된 기록이 없습니다.");
            emptyText.setTextColor(Color.GRAY);
            emptyText.setTextSize(16);
            emptyText.setGravity(Gravity.CENTER);

            emptyText.setPadding(0, 40, 0, 40);

            recordList.addView(emptyText);

            return;
        }

        for (int i = 0; i < records.size(); i++) {

            RecordManager.Record record = records.get(i);

            LinearLayout row = new LinearLayout(this);

            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            row.setMinimumHeight(dp(48));

            TextView rankText = createTextView(
                    String.valueOf(i + 1),
                    45,
                    13
            );

            TextView nameText = createTextView(
                    record.name,
                    0,
                    14
            );

            nameText.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            0,
                            dp(48),
                            1
                    )
            );

            nameText.setSingleLine(true);
            nameText.setEllipsize(
                    android.text.TextUtils.TruncateAt.END
            );

            TextView scoreText = createTextView(
                    String.valueOf(record.score),
                    65,
                    14
            );

            TextView dateText = createTextView(
                    record.getDateText(),
                    115,
                    11
            );

            row.addView(rankText);
            row.addView(nameText);
            row.addView(scoreText);
            row.addView(dateText);

            recordList.addView(row);

            View divider = new View(this);

            divider.setBackgroundColor(
                    Color.rgb(70, 70, 70)
            );

            recordList.addView(
                    divider,
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(1)
                    )
            );
        }
    }

    private TextView createTextView(
            String text,
            int width,
            int textSize
    ) {

        TextView view = new TextView(this);

        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(textSize);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(2), 0, dp(2), 0);

        if (width > 0) {
            view.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            dp(width),
                            dp(48)
                    )
            );
        }

        return view;
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}