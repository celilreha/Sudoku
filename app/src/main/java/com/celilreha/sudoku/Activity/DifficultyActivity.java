package com.celilreha.sudoku.Activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.celilreha.sudoku.Adapter.Adapter_Difficulty;
import com.celilreha.sudoku.Helper.DatabaseHelper;
import com.celilreha.sudoku.Helper.LanguageManager;
import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.Model.Difficulty;
import com.celilreha.sudoku.Model.Global;
import com.celilreha.sudoku.R;

import java.util.ArrayList;

public class DifficultyActivity extends AppCompatActivity {

    private ListView listViewDifficulty;
    private Adapter_Difficulty adapterDifficulty;
    private final ArrayList<Difficulty> difficulties = new ArrayList<>();
    private DatabaseHelper databaseHelper;

    private View rootLayout;
    private View topToolbar;
    private TextView tvHeaderTitle;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        rootLayout = findViewById(R.id.rootLayout);
        topToolbar = findViewById(R.id.topToolbar);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);

        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText(R.string.difficulty_selection);
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        databaseHelper = DatabaseHelper.getInstance(this);
        listViewDifficulty = findViewById(R.id.listView_Difficulty);

        loadDifficulties();

        adapterDifficulty = new Adapter_Difficulty(this, difficulties);
        listViewDifficulty.setAdapter(adapterDifficulty);

        listViewDifficulty.setOnItemClickListener((parent, view, position, id) -> {
            Difficulty selected = difficulties.get(position);
            Intent intent = new Intent(DifficultyActivity.this, LevelActivity.class);
            intent.putExtra("difficulty", selected);
            intent.putExtra("difficulty_id", selected.getId());
            ((Global) getApplication()).setDifficultyId(selected.getId());
            startActivity(intent);
        });

        applyThemeUI();
    }

    private void loadDifficulties() {
        difficulties.clear();
        difficulties.addAll(databaseHelper.getAllDifficulties());
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeUI();
        loadDifficulties();
        if (adapterDifficulty != null) {
            adapterDifficulty.notifyDataSetChanged();
        }
    }

    private void applyThemeUI() {
        int theme = ThemeManager.getSelectedTheme(this);
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(ThemeManager.getBackgroundColor(theme));
        }
        if (topToolbar != null) {
            topToolbar.setBackgroundColor(ThemeManager.getToolbarColor(theme));
        }
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText(R.string.difficulty_selection);
        }
        ThemeManager.applyStatusBar(this, theme, false);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
