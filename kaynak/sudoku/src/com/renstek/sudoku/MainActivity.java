package com.renstek.sudoku;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Window;

public class MainActivity extends Activity {
    private App app;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        app = new App(this);
        setContentView(app);
        app.requestFocus();
    }

    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        app.configured();
    }

    protected void onResume() {
        super.onResume();
        app.resumed();
    }

    protected void onDestroy() {
        super.onDestroy();
        app.close();
    }

    protected void onPause() {
        super.onPause();
        app.pause();
    }

    public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        app.focused(has);
    }
}
