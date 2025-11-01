package com.example.salahtracker;

import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.salahtracker.Fragments.*;
import com.example.salahtracker.Helper.LocaleManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // safe even with MyApplication, but guarantees correct locale before UI
        LocaleManager.applySavedLocale(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar bar = findViewById(R.id.topAppBar);
        setSupportActionBar(bar);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.tab_prayers)      f = new PrayersFragment();
            else if (id == R.id.tab_habits)  f = new HabitsFragment();
            else if (id == R.id.tab_todos)   f = new TodosFragment();
            else if (id == R.id.tab_meals)   f = new MealsFragment();
            else                              f = new WalkFragment();

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) nav.setSelectedItemId(R.id.tab_prayers);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem item = menu.findItem(R.id.action_lang);
        View actionView = item.getActionView();

        // place at right with a little inset
        Toolbar toolbar = findViewById(R.id.topAppBar);
        Toolbar.LayoutParams lp = new Toolbar.LayoutParams(
                Toolbar.LayoutParams.WRAP_CONTENT,
                Toolbar.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        lp.setMarginEnd(dp(8));
        actionView.setLayoutParams(lp);

        TextView en = actionView.findViewById(R.id.btnEnglish);
        TextView bn = actionView.findViewById(R.id.btnBangla);

        // visual state
        applyToggleUI(en, bn, LocaleManager.isBn());

        // clicks: ensure parent doesn’t swallow them
        actionView.setClickable(false);
        en.setOnClickListener(v -> LocaleManager.setLocale(this, "en"));
        bn.setOnClickListener(v -> LocaleManager.setLocale(this, "bn"));
        return true;
    }

    private int dp(int v) { return Math.round(getResources().getDisplayMetrics().density * v); }

    private void applyToggleUI(TextView en, TextView bn, boolean bnActive) {
        if (bnActive) {
            bn.setBackgroundResource(R.drawable.lang_toggle_active);
            bn.setTextColor(getColor(android.R.color.white));
            en.setBackground(null);
            en.setTextColor(getColor(android.R.color.black));
        } else {
            en.setBackgroundResource(R.drawable.lang_toggle_active);
            en.setTextColor(getColor(android.R.color.white));
            bn.setBackground(null);
            bn.setTextColor(getColor(android.R.color.black));
        }
    }
}
