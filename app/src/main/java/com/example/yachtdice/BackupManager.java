package com.example.yachtdice;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class BackupManager {

    private static final String VERSION = "YACHT_DICE_BACKUP_V1";

    private static final String GAME_PREF = "YachtDiceGameState";
    private static final String RECORD_PREF = "YachtDiceRecords";

    // 현재 데이터를 TXT 내용으로 변환
    public static String exportData(Context context) throws Exception {

        JSONObject root = new JSONObject();

        root.put("version", VERSION);

        // 게임 상태
        SharedPreferences game =
                context.getSharedPreferences(GAME_PREF, Context.MODE_PRIVATE);

        JSONObject gameData = new JSONObject();

        boolean gameExists = game.getBoolean("gameExists", false);
        gameData.put("gameExists", gameExists);

        if (gameExists) {
            JSONArray dice = new JSONArray();
            JSONArray held = new JSONArray();

            for (int i = 0; i < 5; i++) {
                dice.put(game.getInt("dice_" + i, i + 1));
                held.put(game.getBoolean("held_" + i, false));
            }

            gameData.put("dice", dice);
            gameData.put("held", held);

            gameData.put("remainingRolls",
                    game.getInt("remainingRolls", 3));

            gameData.put("currentTurn",
                    game.getInt("currentTurn", 1));

            gameData.put("hasRolled",
                    game.getBoolean("hasRolled", false));

            JSONArray upperUsed = new JSONArray();
            JSONArray lowerUsed = new JSONArray();
            JSONArray upperScores = new JSONArray();
            JSONArray lowerScores = new JSONArray();

            for (int i = 0; i < 6; i++) {
                upperUsed.put(game.getBoolean("upperUsed_" + i, false));
                lowerUsed.put(game.getBoolean("lowerUsed_" + i, false));

                upperScores.put(game.getInt("upperScore_" + i, 0));
                lowerScores.put(game.getInt("lowerScore_" + i, 0));
            }

            gameData.put("upperUsed", upperUsed);
            gameData.put("lowerUsed", lowerUsed);
            gameData.put("upperScores", upperScores);
            gameData.put("lowerScores", lowerScores);
        }

        root.put("game", gameData);

        // 최고 기록
        SharedPreferences records =
                context.getSharedPreferences(RECORD_PREF, Context.MODE_PRIVATE);

        String recordsJson = records.getString("records", "[]");

        JSONArray recordArray = new JSONArray(recordsJson);

        root.put("records", recordArray);

        return VERSION + "\n" + root.toString(2);
    }

    // TXT 내용 검사
    public static void importData(Context context, String text) throws Exception {

        String[] parts = text.split("\n", 2);

        if (parts.length != 2 || !VERSION.equals(parts[0].trim())) {
            throw new Exception("지원하지 않는 파일 형식입니다.");
        }

        JSONObject root = new JSONObject(parts[1]);

        if (!VERSION.equals(root.getString("version"))) {
            throw new Exception("파일 버전이 올바르지 않습니다.");
        }

        JSONObject game = root.getJSONObject("game");
        JSONArray records = root.getJSONArray("records");

        // 기록 검증
        if (records.length() > 20) {
            throw new Exception("기록은 최대 20개까지 불러올 수 있습니다.");
        }

        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.getJSONObject(i);

            if (!record.has("name")
                    || !record.has("score")
                    || !record.has("timestamp")) {
                throw new Exception("기록 데이터가 올바르지 않습니다.");
            }

            if (record.getString("name").isEmpty()
                    || record.getInt("score") < 0
                    || record.getLong("timestamp") < 0) {
                throw new Exception("기록 데이터가 올바르지 않습니다.");
            }
        }

        // 게임 데이터 검증
        boolean gameExists = game.getBoolean("gameExists");

        if (gameExists) {
            JSONArray dice = game.getJSONArray("dice");
            JSONArray held = game.getJSONArray("held");

            JSONArray upperUsed = game.getJSONArray("upperUsed");
            JSONArray lowerUsed = game.getJSONArray("lowerUsed");
            JSONArray upperScores = game.getJSONArray("upperScores");
            JSONArray lowerScores = game.getJSONArray("lowerScores");

            if (dice.length() != 5 || held.length() != 5
                    || upperUsed.length() != 6 || lowerUsed.length() != 6
                    || upperScores.length() != 6 || lowerScores.length() != 6) {
                throw new Exception("게임 데이터의 크기가 올바르지 않습니다.");
            }

            for (int i = 0; i < 5; i++) {
                int value = dice.getInt(i);

                if (value < 1 || value > 6) {
                    throw new Exception("주사위 데이터가 올바르지 않습니다.");
                }

                held.getBoolean(i);
            }

            int rolls = game.getInt("remainingRolls");
            int turn = game.getInt("currentTurn");

            if (rolls < 0 || rolls > 3 || turn < 1 || turn > 12) {
                throw new Exception("턴 데이터가 올바르지 않습니다.");
            }

            for (int i = 0; i < 6; i++) {
                upperUsed.getBoolean(i);
                lowerUsed.getBoolean(i);

                if (upperScores.getInt(i) < 0
                        || lowerScores.getInt(i) < 0) {
                    throw new Exception("점수 데이터가 올바르지 않습니다.");
                }
            }
        }

        // 모든 검증이 끝난 뒤에만 기존 데이터 교체
        SharedPreferences gamePref =
                context.getSharedPreferences(GAME_PREF, Context.MODE_PRIVATE);

        SharedPreferences recordPref =
                context.getSharedPreferences(RECORD_PREF, Context.MODE_PRIVATE);

        SharedPreferences.Editor gameEditor = gamePref.edit();
        gameEditor.clear();

        gameEditor.putBoolean("gameExists", gameExists);

        if (gameExists) {
            JSONArray dice = game.getJSONArray("dice");
            JSONArray held = game.getJSONArray("held");

            for (int i = 0; i < 5; i++) {
                gameEditor.putInt("dice_" + i, dice.getInt(i));
                gameEditor.putBoolean("held_" + i, held.getBoolean(i));
            }

            gameEditor.putInt("remainingRolls",
                    game.getInt("remainingRolls"));

            gameEditor.putInt("currentTurn",
                    game.getInt("currentTurn"));

            gameEditor.putBoolean("hasRolled",
                    game.getBoolean("hasRolled"));

            JSONArray upperUsed = game.getJSONArray("upperUsed");
            JSONArray lowerUsed = game.getJSONArray("lowerUsed");
            JSONArray upperScores = game.getJSONArray("upperScores");
            JSONArray lowerScores = game.getJSONArray("lowerScores");

            for (int i = 0; i < 6; i++) {
                gameEditor.putBoolean("upperUsed_" + i,
                        upperUsed.getBoolean(i));

                gameEditor.putBoolean("lowerUsed_" + i,
                        lowerUsed.getBoolean(i));

                gameEditor.putInt("upperScore_" + i,
                        upperScores.getInt(i));

                gameEditor.putInt("lowerScore_" + i,
                        lowerScores.getInt(i));
            }
        }

        JSONArray sortedRecords = new JSONArray();

        ArrayList<JSONObject> recordList = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            recordList.add(records.getJSONObject(i));
        }

        recordList.sort((a, b) -> {
            int scoreCompare = Integer.compare(
                    b.optInt("score"), a.optInt("score"));

            if (scoreCompare != 0) {
                return scoreCompare;

            }

            return Long.compare(
                    a.optLong("timestamp"), b.optLong("timestamp"));
        });

        for (JSONObject record : recordList) {
            sortedRecords.put(record);
        }

        gameEditor.apply();

        recordPref.edit()
                .putString("records", sortedRecords.toString())
                .apply();
    }
}