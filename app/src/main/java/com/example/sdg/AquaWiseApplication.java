package com.example.sdg;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AquaWiseApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new EdgeToEdgeInsets());
        com.example.sdg.utils.NotificationHelper.createNotificationChannel(this);
        com.example.sdg.utils.WorkScheduler.scheduleAll(this);
    }

    /**
     * Android 15+ draws every app edge-to-edge. Pad each screen's root view by the
     * system bar / keyboard insets so nothing sits under the status or navigation bar.
     * The root keeps its own background, so it still fills the area behind the bars.
     */
    private static class EdgeToEdgeInsets implements ActivityLifecycleCallbacks {
        @Override
        public void onActivityStarted(@NonNull Activity activity) {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null || content.getChildCount() == 0) return;
            View root = content.getChildAt(0);
            if (root.getTag(R.id.tag_insets_applied) != null) return;
            root.setTag(R.id.tag_insets_applied, Boolean.TRUE);

            final int l = root.getPaddingLeft(), t = root.getPaddingTop(),
                    r = root.getPaddingRight(), b = root.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
                Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
                v.setPadding(l + bars.left, t + bars.top, r + bars.right,
                        b + Math.max(bars.bottom, ime.bottom));
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(root);
        }

        @Override public void onActivityCreated(@NonNull Activity a, @Nullable Bundle s) { }
        @Override public void onActivityResumed(@NonNull Activity a) { }
        @Override public void onActivityPaused(@NonNull Activity a) { }
        @Override public void onActivityStopped(@NonNull Activity a) { }
        @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle s) { }
        @Override public void onActivityDestroyed(@NonNull Activity a) { }
    }
}
