package com.example.motivapp;

import android.app.Application;
import android.content.Context;
import com.example.motivapp.Helpers.LocaleHelper;

public class MotivApp extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base, "en"));
    }
}
