/*
 * Copyright (C) 2010 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.os.Bundle;
import android.os.ServiceManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import vendor.lineage.touch.IGloveMode;
import vendor.lineage.touch.IHighTouchPollingRate;

import co.aospa.settings.display.PocketJudgePreferenceController;

import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.display.BrightnessLevelPreferenceController;
import com.android.settings.display.CameraGesturePreferenceController;
import com.android.settings.display.DisplayScreen;
import com.android.settings.display.ExternalDisplayPreferenceController;
import com.android.settings.display.LiftToWakePreferenceController;
import com.android.settings.display.ShowOperatorNamePreferenceController;
import com.android.settings.display.BlurSettingsPreferenceController;
import com.android.settings.display.ThemePreferenceController;
import com.android.settings.display.VrDisplayPreferenceController;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settings.utils.DesktopSettingsUtils;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.search.SearchIndexable;


import java.util.ArrayList;
import java.util.List;

// LINT.IfChange
@SearchIndexable(forTarget = SearchIndexable.ALL & ~SearchIndexable.ARC)
public class DisplaySettings extends DashboardFragment {
    private static final String TAG = "DisplaySettings";

    private static final String KEY_HIGH_TOUCH_POLLING_RATE = "high_touch_polling_rate_enable";
    private static final String KEY_HIGH_TOUCH_SENSITIVITY = "high_touch_sensitivity_enable";
    private static final String KEY_PROXIMITY_ON_WAKE = "proximity_on_wake";
    private static final String KEY_DOUBLE_TAP_SLEEP = "double_tap_sleep_gesture";
    private static final String KEY_WAKE_WHEN_PLUGGED = "wake_when_plugged_or_unplugged";

    private static boolean isHalDeclared(String descriptor) {
        try {
            return ServiceManager.isDeclared(descriptor + "/default");
        } catch (Exception e) {
            return false;
        }
    }

    private void hidePreference(String key) {
        Preference pref = findPreference(key);
        if (pref != null && pref.getParent() != null) {
            pref.getParent().removePreference(pref);
        }
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DISPLAY;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.display_settings;
    }

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        final Context context = getContext();
        if (context == null) {
            return;
        }
        if (!context.getResources().getBoolean(
                com.android.internal.R.bool.config_proximityCheckOnWake)) {
            hidePreference(KEY_PROXIMITY_ON_WAKE);
        }
        if (!context.getResources().getBoolean(
                com.android.internal.R.bool.config_dt2sGestureAvailable)) {
            hidePreference(KEY_DOUBLE_TAP_SLEEP);
        }
        if (!context.getResources().getBoolean(R.bool.config_show_top_level_battery)) {
            hidePreference(KEY_WAKE_WHEN_PLUGGED);
        }
        if (!isHalDeclared(IHighTouchPollingRate.DESCRIPTOR)) {
            hidePreference(KEY_HIGH_TOUCH_POLLING_RATE);
        }
        if (!isHalDeclared(IGloveMode.DESCRIPTOR)) {
            hidePreference(KEY_HIGH_TOUCH_SENSITIVITY);
        }
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        final List<AbstractPreferenceController> controllers =
                buildPreferenceControllers(context, getSettingsLifecycle());

        for (AbstractPreferenceController controller : controllers) {
            if (controller instanceof ExternalDisplayPreferenceController) {
                ((ExternalDisplayPreferenceController) controller).setFragment(this);
            }
        }
        return controllers;
    }

    @Override
    public int getHelpResource() {
        return R.string.help_uri_display;
    }

    private static List<AbstractPreferenceController> buildPreferenceControllers(
            Context context, Lifecycle lifecycle) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        controllers.add(new CameraGesturePreferenceController(context));
        controllers.add(new LiftToWakePreferenceController(context));
        controllers.add(new PocketJudgePreferenceController(context));
        controllers.add(new BlurSettingsPreferenceController(context, "blur_settings"));
        controllers.add(new VrDisplayPreferenceController(context));
        controllers.add(new ShowOperatorNamePreferenceController(context));
        controllers.add(new ThemePreferenceController(context));
        controllers.add(new BrightnessLevelPreferenceController(context, lifecycle));

        if (DesktopSettingsUtils.shouldShowTopLevelDeviceCategory(context)) {
            controllers.add(new ExternalDisplayPreferenceController(context, lifecycle));
        }
        return controllers;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.display_settings) {

                @Override
                public List<String> getNonIndexableKeys(Context context) {
                    List<String> keys = super.getNonIndexableKeys(context);
                    if (!isHalDeclared(IHighTouchPollingRate.DESCRIPTOR)) {
                        keys.add(KEY_HIGH_TOUCH_POLLING_RATE);
                    }
                    if (!isHalDeclared(IGloveMode.DESCRIPTOR)) {
                        keys.add(KEY_HIGH_TOUCH_SENSITIVITY);
                    }
                    if (!context.getResources().getBoolean(
                            com.android.internal.R.bool.config_proximityCheckOnWake)) {
                        keys.add(KEY_PROXIMITY_ON_WAKE);
                    }
                    if (!context.getResources().getBoolean(
                            com.android.internal.R.bool.config_dt2sGestureAvailable)) {
                        keys.add(KEY_DOUBLE_TAP_SLEEP);
                    }
                    if (!context.getResources().getBoolean(R.bool.config_show_top_level_battery)) {
                        keys.add(KEY_WAKE_WHEN_PLUGGED);
                    }
                    return keys;
                }

                @Override
                public List<AbstractPreferenceController> createPreferenceControllers(
                        Context context) {
                    return buildPreferenceControllers(context, null);
                }
            };

    @Override
    public @Nullable String getPreferenceScreenBindingKey(@NonNull Context context) {
        return DisplayScreen.KEY;
    }
}
// LINT.ThenChange(com.android.settings.display.DisplayScreen.kt,
// com.android.settings.display.DisplayApiScreen.kt)
