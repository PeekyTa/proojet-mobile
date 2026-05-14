package com.example.cookbookapp.adapters;

import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.models.Recipe;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    public interface OnClickListener { void onClick(Recipe recipe); }
    public interface OnLongClickListener { void onLongClick(Recipe recipe, int position); }

    private final List<Recipe> list;
    private final DatabaseHelper db;
    private final OnClickListener clickListener;
    private final OnLongClickListener longClickListener;

    public RecipeAdapter(List<Recipe> list, DatabaseHelper db,
                         OnClickListener click, OnLongClickListener longClick) {
        this.list = list;
        this.db = db;
        this.clickListener = click;
        this.longClickListener = longClick;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRecipe, ivFavorite;
        TextView tvTitle, tvCategory, tvPrepTime, tvOwner;
        RatingBar ratingBar;

        public ViewHolder(@NonNull View v) {
            super(v);
            imgRecipe   = v.findViewById(R.id.imgRecipe);
            ivFavorite  = v.findViewById(R.id.ivFavorite);
            tvTitle     = v.findViewById(R.id.tvTitle);
            tvCategory  = v.findViewById(R.id.tvCategory);
            tvPrepTime  = v.findViewById(R.id.tvPrepTime);
            tvOwner     = v.findViewById(R.id.tvOwner);
            ratingBar   = v.findViewById(R.id.ratingBar);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Recipe r = list.get(position);

        h.tvTitle.setText(r.getTitle());
        h.tvCategory.setText(r.getCategory());
        h.tvPrepTime.setText(r.getPrepTime() + " min");
        h.tvOwner.setText("par " + r.getOwnerUsername());
        h.ratingBar.setRating(r.getRating());
        h.ratingBar.setIsIndicator(true);

        // Try to load recipe image by name
        try {
            String imageName = r.getImageUri().replace("android.resource://com.example.cookbookapp/drawable/", "");
            int imageId = R.drawable.class.getField(imageName).getInt(null);
            h.imgRecipe.setImageResource(imageId);
        } catch (Exception e) {
            h.imgRecipe.setImageResource(R.drawable.ic_food_placeholder);
        }

        h.ivFavorite.setImageResource(r.isFavorite() == 1
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);

        h.ivFavorite.setOnClickListener(v -> {
            int newVal = r.isFavorite() == 1 ? 0 : 1;
            r.setFavorite(newVal);
            db.updateFavorite(r.getId(), newVal);
            notifyItemChanged(position);
        });

        h.itemView.setOnClickListener(v -> clickListener.onClick(r));
        h.itemView.setOnLongClickListener(v -> {
            longClickListener.onLongClick(r, position);
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }
}
