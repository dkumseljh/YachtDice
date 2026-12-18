package com.example.yachtdice;

import android.content.Context;
import android.content.SharedPreferences;

public class GameStateManager {

    private static final String PREF_NAME = "YachtDiceGameState";

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public static void saveGame(
            Context context,
            int[] diceValues,
            boolean[] held,
            int remainingRolls,
            int currentTurn,
            boolean hasRolled,
            boolean[] upperUsed,
            boolean[] lowerUsed,
            int[] confirmedUpperScores,
            int[] confirmedLowerScores
    ) {
        SharedPreferences.Editor editor =
                getPreferences(context).edit();

        for (int i = 0; i < 5; i++) {
            editor.putInt("dice_" + i, diceValues[i]);
            editor.putBoolean("held_" + i, held[i]);
        }

        editor.putInt("remainingRolls", remainingRolls);
        editor.putInt("currentTurn", currentTurn);
        editor.putBoolean("hasRolled", hasRolled);

        for (int i = 0; i < 6; i++) {
            editor.putBoolean("upperUsed_" + i, upperUsed[i]);
            editor.putBoolean("lowerUsed_" + i, lowerUsed[i]);

            editor.putInt(
                    "upperScore_" + i,
                    confirmedUpperScores[i]
            );

            editor.putInt(
                    "lowerScore_" + i,
                    confirmedLowerScores[i]
            );
        }

        editor.putBoolean("gameExists", true);
        editor.apply();
    }

    public static boolean loadGame(
            Context context,
            int[] diceValues,
            boolean[] held,
            int[] remainingRolls,
            int[] currentTurn,
            boolean[] hasRolled,
            boolean[] upperUsed,
            boolean[] lowerUsed,
            int[] confirmedUpperScores,
            int[] confirmedLowerScores
    ) {
        SharedPreferences preferences = getPreferences(context);

        if (!preferences.getBoolean("gameExists", false)) {
            return false;
        }

        for (int i = 0; i < 5; i++) {
            diceValues[i] = preferences.getInt("dice_" + i, i + 1);
            held[i] = preferences.getBoolean("held_" + i, false);
        }

        remainingRolls[0] =
                preferences.getInt("remainingRolls", 3);

        currentTurn[0] =
                preferences.getInt("currentTurn", 1);

        hasRolled[0] =
                preferences.getBoolean("hasRolled", false);

        for (int i = 0; i < 6; i++) {
            upperUsed[i] =
                    preferences.getBoolean("upperUsed_" + i, false);

            lowerUsed[i] =
                    preferences.getBoolean("lowerUsed_" + i, false);

            confirmedUpperScores[i] =
                    preferences.getInt("upperScore_" + i, 0);

            confirmedLowerScores[i] =
                    preferences.getInt("lowerScore_" + i, 0);
        }

        return true;
    }

    public static void clearGame(Context context) {
        getPreferences(context)
                .edit()
                .clear()
                .apply();
    }

    public static boolean hasSavedGame(Context context) {
        return getPreferences(context)
                .getBoolean("gameExists", false);
    }
}