package com.sougata.sudoku.activities;

import com.sougata.HelperFunctions;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.sougata.sudoku.R;
import com.sougata.sudoku.fragments.StatisticsFragment;

public class StatisticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        HelperFunctions.enableImmersiveMode(this);

        setContentView(R.layout.activity_statistics);

        if (savedInstanceState == null) {
            StatisticsFragment fragment = new StatisticsFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.statistics_container, fragment)
                    .commit();
        }

        ImageView backButton = findViewById(R.id.iv_statistic_back_button);
        backButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });
    }
}