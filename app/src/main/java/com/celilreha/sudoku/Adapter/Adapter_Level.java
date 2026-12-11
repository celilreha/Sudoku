package com.celilreha.sudoku.Adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.Model.Level;
import com.celilreha.sudoku.R;

import java.util.ArrayList;

public class Adapter_Level extends BaseAdapter {

    private final LayoutInflater layoutInflater;
    private final ArrayList<Level> levels;
    private final Context context;

    public Adapter_Level(Context context, ArrayList<Level> levels) {
        this.context = context;
        this.levels = levels;
        this.layoutInflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return levels.size();
    }

    @Override
    public Level getItem(int position) {
        return levels.get(position);
    }

    @Override
    public long getItemId(int position) {
        return levels.get(position).getId();
    }

    static class ViewHolder {
        View cardLayout;
        TextView tvLevel;
        TextView tvLevelFinish;
        TextView tvStars;
        ImageView ivLevel;
        ProgressBar progressBarLevel;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        View rowView = convertView;
        if (rowView == null) {
            rowView = layoutInflater.inflate(R.layout.level_row, parent, false);
            holder = new ViewHolder();
            holder.cardLayout = rowView.findViewById(R.id.cardLayout);
            holder.tvLevel = rowView.findViewById(R.id.tvLevel);
            holder.tvLevelFinish = rowView.findViewById(R.id.tvLevel_Finish);
            holder.tvStars = rowView.findViewById(R.id.tvStars);
            holder.ivLevel = rowView.findViewById(R.id.ivLevel);
            holder.progressBarLevel = rowView.findViewById(R.id.progressBar_Level);
            rowView.setTag(holder);
        } else {
            holder = (ViewHolder) rowView.getTag();
        }

        int theme = ThemeManager.getSelectedTheme(context);
        holder.cardLayout.setBackground(ThemeManager.createRoundedDrawable(
                context,
                ThemeManager.getCardBackgroundColor(theme),
                ThemeManager.getCardBorderColor(theme),
                1, 12
        ));
        holder.tvLevel.setTextColor(ThemeManager.getPrimaryColor(theme));
        holder.progressBarLevel.setProgressTintList(ColorStateList.valueOf(ThemeManager.getPrimaryColor(theme)));

        Level level = getItem(position);
        holder.tvLevel.setText(context.getString(R.string.puzzle_title, level.getId()));
        holder.progressBarLevel.setMax(Math.max(1, level.getBlankCount()));
        holder.progressBarLevel.setProgress(level.getStatus());

        if (!level.isUnlocked()) {
            holder.cardLayout.setAlpha(0.5f);
            holder.tvLevelFinish.setText("Kilitli 🔒");
            holder.tvLevelFinish.setTextColor(ThemeManager.getSecondaryTextColor(theme));
            holder.ivLevel.setImageResource(R.drawable.ic_lock);
            holder.ivLevel.setVisibility(View.VISIBLE);
            holder.tvStars.setVisibility(View.GONE);
            holder.progressBarLevel.setVisibility(View.INVISIBLE);
        } else {
            holder.cardLayout.setAlpha(1.0f);
            holder.progressBarLevel.setVisibility(View.VISIBLE);

            if (level.isDone()) {
                holder.tvLevelFinish.setText(R.string.finished);
                holder.tvLevelFinish.setTextColor(Color.parseColor("#2E7D32"));
                holder.ivLevel.setImageResource(R.drawable.check);
                holder.ivLevel.setVisibility(View.VISIBLE);

                int stars = level.getStars();
                if (stars > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int s = 0; s < stars; s++) sb.append("⭐");
                    holder.tvStars.setText(sb.toString());
                    holder.tvStars.setVisibility(View.VISIBLE);
                } else {
                    holder.tvStars.setVisibility(View.GONE);
                }
            } else if (level.getStatus() > 0) {
                holder.tvLevelFinish.setText(R.string.unfinished);
                holder.tvLevelFinish.setTextColor(ThemeManager.getSecondaryTextColor(theme));
                holder.ivLevel.setVisibility(View.GONE);
                holder.tvStars.setVisibility(View.GONE);
            } else {
                holder.tvLevelFinish.setText(R.string.not_started);
                holder.tvLevelFinish.setTextColor(ThemeManager.getSecondaryTextColor(theme));
                holder.ivLevel.setVisibility(View.GONE);
                holder.tvStars.setVisibility(View.GONE);
            }
        }

        return rowView;
    }
}
