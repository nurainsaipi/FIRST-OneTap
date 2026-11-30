package com.kuatkuat.first.ui.base;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.kuatkuat.first.utils.LocaleHelper;
import com.kuatkuat.first.utils.PreferenceManager;

public abstract class BaseActivity extends AppCompatActivity {

    private String currentLanguage;

    @Override
    protected void attachBaseContext(Context newBase) {
        PreferenceManager pm = new PreferenceManager(newBase);
        super.attachBaseContext(LocaleHelper.applyLocale(newBase, pm.getAppLanguage()));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        PreferenceManager pm = new PreferenceManager(this);
        currentLanguage = pm.getAppLanguage();
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PreferenceManager pm = new PreferenceManager(this);
        String lang = pm.getAppLanguage();
        if (currentLanguage != null && !currentLanguage.equals(lang)) {
            currentLanguage = lang;
            recreate();
        }
    }
}
