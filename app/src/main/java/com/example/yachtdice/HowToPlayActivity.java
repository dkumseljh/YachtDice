package com.example.yachtdice;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.datasource.RawResourceDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class HowToPlayActivity extends AppCompatActivity {

    private ExoPlayer player;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(0xFF000000);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(20), dp(20), dp(20));
        layout.setBackgroundColor(0xFF000000);

        // 상태 표시줄과 화면 내용이 겹치지 않도록 설정
        ViewCompat.setOnApplyWindowInsetsListener(
                scrollView,
                (view, windowInsets) -> {

                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            0,
                            systemBars.top,
                            0,
                            systemBars.bottom
                    );

                    return windowInsets;
                }
        );

        scrollView.addView(layout);

        // 왼쪽 위 작은 뒤로 버튼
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
        title.setText("게임 방법");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(25), 0, dp(20));

        layout.addView(title);

        // 동영상 플레이어
        PlayerView playerView = new PlayerView(this);

        LinearLayout.LayoutParams videoParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(210)
                );

        videoParams.bottomMargin = dp(20);
        layout.addView(playerView, videoParams);

        // 동영상 재생
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        player.setMediaItem(
                MediaItem.fromUri(
                        RawResourceDataSource.buildRawResourceUri(R.raw.rule)
                )
        );

        player.prepare();
        player.setPlayWhenReady(true);

        // 게임 설명
        TextView content = new TextView(this);

        content.setText(
                "야찌 다이스 게임 방법\n\n" +

                        "1. 주사위 5개를 굴립니다.\n\n" +

                        "2. 한 턴에 최대 3번까지 주사위를 굴릴 수 있습니다.\n\n" +

                        "3. 다시 굴리고 싶지 않은 주사위는 눌러서 고정합니다.\n\n" +

                        "4. 원하는 족보의 점수를 선택하여 기록합니다.\n\n" +

                        "5. 총 12개의 족보를 모두 기록하면 게임이 종료됩니다.\n\n" +

                        "좌측 족보\n" +
                        "Aces부터 Sixes까지 해당 숫자의 합계를 기록합니다.\n" +
                        "상단 점수 합계가 63점 이상이면 보너스 35점을 획득합니다.\n\n" +

                        "우측 족보\n" +
                        "Choice: 주사위 5개의 합계\n" +
                        "4 of a Kind: 같은 숫자가 4개 이상일 때 전체 합계\n" +
                        "Full House: 같은 숫자 3개와 다른 숫자 2개일 때 전체 합계\n" +
                        "Small Straight: 연속된 숫자 4개, 15점\n" +
                        "Large Straight: 연속된 숫자 5개, 30점\n" +
                        "Yacht: 같은 숫자 5개, 50점"
        );

        content.setTextColor(0xFFFFFFFF);
        content.setTextSize(17);
        content.setPadding(0, dp(10), 0, dp(25));

        layout.addView(content);

        setContentView(scrollView);
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (player != null) {
            player.play();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (player != null) {
            player.release();
            player = null;
        }
    }
}