package com.android.settings.display;

import android.app.settings.SettingsEnums;
import android.os.Bundle;

import com.android.settings.SettingsPreferenceFragment;

public class ReadingModeAppsFragment extends SettingsPreferenceFragment {
    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DISPLAY;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        finish();
    }
}
