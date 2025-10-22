package com.example.salahtracker;

import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;

import com.example.salahtracker.Fragments.HabitsFragment;
import com.example.salahtracker.Fragments.MealsFragment;
import com.example.salahtracker.Fragments.PrayersFragment;
import com.example.salahtracker.Fragments.TodosFragment;
import com.example.salahtracker.Fragments.WalkFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private void setAppLanguage(String tag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
    }

    private boolean isBn() {
        String tags = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        return tags.contains("bn");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar bar = findViewById(R.id.topAppBar);
        setSupportActionBar(bar);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.tab_prayers) f = new PrayersFragment();
            else if (id == R.id.tab_habits) f = new HabitsFragment();
            else if (id == R.id.tab_todos) f = new TodosFragment();
            else if (id == R.id.tab_meals) f = new MealsFragment();
            else f = new WalkFragment();

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
            return true;
        });

        // Set initial tab
        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.tab_prayers);
        }
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem item = menu.findItem(R.id.action_lang);
        View actionView = item.getActionView();

        Toolbar toolbar = findViewById(R.id.topAppBar);

        // position action view cleanly inside toolbar
        Toolbar.LayoutParams lp = new Toolbar.LayoutParams(
                Toolbar.LayoutParams.WRAP_CONTENT,
                Toolbar.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        lp.setMarginEnd(dp(12));   // shift left a bit
        lp.rightMargin = dp(12);
        actionView.setLayoutParams(lp);

        TextView en = actionView.findViewById(R.id.btnEnglish);
        TextView bn = actionView.findViewById(R.id.btnBangla);
        applyToggleUI(en, bn, isBn());
        en.setOnClickListener(v -> setAppLanguage("en"));
        bn.setOnClickListener(v -> setAppLanguage("bn"));
        return true;
    }

    private int dp(int dp) {
        return Math.round(getResources().getDisplayMetrics().density * dp);
    }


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
