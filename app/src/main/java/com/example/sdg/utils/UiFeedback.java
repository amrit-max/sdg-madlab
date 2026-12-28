package com.example.sdg.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.example.sdg.domain.model.GameResult;

/** Shows the outcome of a gamification event (XP, challenge, badge, level) as a toast. */
public final class UiFeedback {
    private UiFeedback() { }

    public static void show(Context context, String prefix, GameResult result) {
        Context app = context.getApplicationContext();
        String body = result == null ? "" : result.message();
        String text = prefix == null || prefix.isEmpty() ? body : (body.isEmpty() ? prefix : prefix + "\n" + body);
        if (text.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, text, text.contains("\n") ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show());
    }
}
