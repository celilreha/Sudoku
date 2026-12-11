package com.celilreha.sudoku.Adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.celilreha.sudoku.Helper.DatabaseHelper;
import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.Model.Difficulty;
import com.celilreha.sudoku.R;

import java.util.ArrayList;

public class Adapter_Difficulty extends BaseAdapter {

    private final LayoutInflater layoutInflater;
    private final ArrayList<Difficulty> difficulties;
    private final Context context;

    public Adapter_Difficulty(Context context, ArrayList<Difficulty> difficulties) {
        this.context = context;
        this.difficulties = difficulties;
        this.layoutInflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return difficulties.size();
    }

    @Override
    public Difficulty getItem(int position) {
        return difficulties.get(position);
    }

    @Override
    public long getItemId(int position) {
        return difficulties.get(position).getId();
    }

    static class ViewHolder {
        View cardLayout;
        TextView tvDifficulty;
        TextView tvDifficultyCount;
        ProgressBar progressBarDifficulty;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.difficulty_row, parent, false);
            holder = new ViewHolder();
            holder.cardLayout = convertView.findViewById(R.id.cardLayout);
            holder.tvDifficulty = convertView.findViewById(R.id.tvDifficulty);
            holder.tvDifficultyCount = convertView.findViewById(R.id.tvDifficulty_Count);
            holder.progressBarDifficulty = convertView.findViewById(R.id.progressBar_Difficulty);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        int theme = ThemeManager.getSelectedTheme(context);
        holder.cardLayout.setBackground(ThemeManager.createRoundedDrawable(
                context,
                ThemeManager.getCardBackgroundColor(theme),
                ThemeManager.getCardBorderColor(theme),
                1, 12
        ));
        holder.tvDifficulty.setTextColor(ThemeManager.getPrimaryColor(theme));
        holder.tvDifficultyCount.setTextColor(ThemeManager.getSecondaryTextColor(theme));
        holder.progressBarDifficulty.setProgressTintList(ColorStateList.valueOf(ThemeManager.getPrimaryColor(theme)));

        Difficulty item = getItem(position);
        holder.tvDifficulty.setText(DatabaseHelper.getLocalizedDifficultyName(context, item.getId()));
        String countText = context.getString(R.string.difficulty_count_format, item.getStatus(), item.getCount());
        if (item.getEarnedStars() > 0) {
            countText += "  •  ⭐ " + item.getEarnedStars();
        }
        holder.tvDifficultyCount.setText(countText);
        holder.progressBarDifficulty.setMax(Math.max(1, item.getCount()));
        holder.progressBarDifficulty.setProgress(item.getStatus());

        return convertView;
    }
}
