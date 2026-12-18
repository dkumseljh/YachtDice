package com.example.yachtdice;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class RecordManager {

    private static final String PREF_NAME = "YachtDiceRecords";
    private static final String KEY_RECORDS = "records";
    private static final int MAX_RECORDS = 20;

    public static class Record {
        public String name;
        public int score;
        public long timestamp;

        public Record(String name, int score, long timestamp) {
            this.name = name;
            this.score = score;
            this.timestamp = timestamp;
        }

        public String getDateText() {
            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "yyyy.MM.dd HH:mm",
                            Locale.getDefault()
                    );

            return format.format(new Date(timestamp));
        }
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    private static ArrayList<Record> loadRecords(Context context) {

        ArrayList<Record> records = new ArrayList<>();

        String json = getPreferences(context)
                .getString(KEY_RECORDS, "[]");

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                records.add(
                        new Record(
                                object.getString("name"),
                                object.getInt("score"),
                                object.getLong("timestamp")
                        )
                );
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        return records;
    }

    private static void sortRecords(ArrayList<Record> records) {

        Collections.sort(records, new Comparator<Record>() {
            @Override
            public int compare(Record first, Record second) {

                if (first.score != second.score) {
                    return Integer.compare(second.score, first.score);
                }

                return Long.compare(first.timestamp, second.timestamp);
            }
        });
    }

    private static void saveRecords(
            Context context,
            ArrayList<Record> records
    ) {

        JSONArray array = new JSONArray();

        try {
            for (Record record : records) {
                JSONObject object = new JSONObject();

                object.put("name", record.name);
                object.put("score", record.score);
                object.put("timestamp", record.timestamp);

                array.put(object);
            }

            getPreferences(context)
                    .edit()
                    .putString(KEY_RECORDS, array.toString())
                    .apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 새 점수가 상위 20위에 들어갈 수 있는지 확인
    public static boolean canAddRecord(Context context, int score) {

        ArrayList<Record> records = loadRecords(context);

        if (records.size() < MAX_RECORDS) {
            return true;
        }

        sortRecords(records);

        Record lastRecord = records.get(records.size() - 1);

        return score > lastRecord.score;
    }

    // 기록 추가
    public static boolean addRecord(
            Context context,
            String name,
            int score
    ) {

        if (!canAddRecord(context, score)) {
            return false;
        }

        ArrayList<Record> records = loadRecords(context);

        Record newRecord = new Record(
                name,
                score,
                System.currentTimeMillis()
        );

        records.add(newRecord);

        sortRecords(records);

        while (records.size() > MAX_RECORDS) {
            records.remove(records.size() - 1);
        }

        saveRecords(context, records);

        return true;
    }

    public static ArrayList<Record> getRecords(Context context) {
        ArrayList<Record> records = loadRecords(context);
        sortRecords(records);
        return records;
    }

    public static void clearRecords(Context context) {
        getPreferences(context)
                .edit()
                .remove(KEY_RECORDS)
                .apply();
    }
}