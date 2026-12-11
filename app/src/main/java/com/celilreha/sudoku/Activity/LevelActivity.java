package com.celilreha.sudoku.Activity;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.celilreha.sudoku.Adapter.Adapter_Level;
import com.celilreha.sudoku.Helper.DatabaseHelper;
import com.celilreha.sudoku.Helper.LanguageManager;
import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.Model.Difficulty;
import com.celilreha.sudoku.Model.Global;
import com.celilreha.sudoku.Model.Level;
import com.celilreha.sudoku.R;

import java.util.ArrayList;

public class LevelActivity extends AppCompatActivity {

    private int difficultyId;
    private final ArrayList<Level> levels = new ArrayList<>();
    private Adapter_Level adapterLevel;
    private DatabaseHelper databaseHelper;

    private View rootLayout;
    private View topToolbar;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level);

        rootLayout = findViewById(R.id.rootLayout);
        topToolbar = findViewById(R.id.topToolbar);

        databaseHelper = DatabaseHelper.getInstance(this);

        Difficulty difficulty = null;
        if (getIntent().hasExtra("difficulty")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                difficulty = getIntent().getSerializableExtra("difficulty", Difficulty.class);
            } else {
                @SuppressWarnings("deprecation")
                Difficulty legacyDiff = (Difficulty) getIntent().getSerializableExtra("difficulty");
                difficulty = legacyDiff;
            }
        }

        if (difficulty != null) {
            difficultyId = difficulty.getId();
        } else {
            difficultyId = getIntent().getIntExtra("difficulty_id", ((Global) getApplication()).getDifficultyId());
        }

        ((Global) getApplication()).setDifficultyId(difficultyId);

        String difficultyName = databaseHelper.getDifficultyName(this, difficultyId);
        setTitle(difficultyName);

        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText(difficultyName);
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ListView listViewLevel = findViewById(R.id.listView_Level);
        loadLevels();

        adapterLevel = new Adapter_Level(this, levels);
        listViewLevel.setAdapter(adapterLevel);

        listViewLevel.setOnItemClickListener((parent, view, position, id) -> {
            Level selectedLevel = levels.get(position);
            if (!selectedLevel.isUnlocked()) {
                android.widget.Toast.makeText(this, "Bu seviyeyi açmak için önceki seviyeyi tamamlamalısınız! 🔒", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(LevelActivity.this, PlayActivity.class);
            intent.putExtra("level", selectedLevel);
            intent.putExtra("level_id", selectedLevel.getId());
            intent.putExtra("puzzle_id", selectedLevel.getPuzzleId());
            intent.putExtra("difficulty_id", difficultyId);
            ((Global) getApplication()).setLevelId(selectedLevel.getId());
            startActivity(intent);
        });

        applyThemeUI();
    }

    private void loadLevels() {
        levels.clear();
        levels.addAll(databaseHelper.getLevelsForDifficulty(difficultyId));
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeUI();
        loadLevels();
        if (adapterLevel != null) {
            adapterLevel.notifyDataSetChanged();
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
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText(databaseHelper.getDifficultyName(this, difficultyId));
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
