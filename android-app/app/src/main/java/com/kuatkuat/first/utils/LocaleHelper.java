package com.kuatkuat.first.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

public class LocaleHelper {

    public static final String LANG_INDO = "in";
    public static final String LANG_ENGLISH = "en";

    public static Context applyLocale(Context context, String language) {
        if (language == null || language.isEmpty()) {
            language = LANG_INDO; // Default Bahasa Indonesia
        }

        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(new LocaleList(locale));
            Context newContext = context.createConfigurationContext(config);
            res.updateConfiguration(config, res.getDisplayMetrics());
            return newContext;
        } else {
            config.locale = locale;
            res.updateConfiguration(config, res.getDisplayMetrics());
            return context;
        }
    }
}
