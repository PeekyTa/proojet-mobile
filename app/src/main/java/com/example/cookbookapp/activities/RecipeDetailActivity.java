package com.example.cookbookapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;

public class RecipeDetailActivity extends AppCompatActivity {

    TextView tvTitle, tvCategory, tvPrepTime, tvIngredients, tvSteps, tvOwner;
    ImageView imgRecipe;
    RatingBar ratingBar;
    Button btnFavorite, btnEdit;
    DatabaseHelper db;
    SessionManager session;
    Recipe recipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        tvTitle       = findViewById(R.id.tvTitle);
        tvCategory    = findViewById(R.id.tvCategory);
        tvPrepTime    = findViewById(R.id.tvPrepTime);
        tvIngredients = findViewById(R.id.tvIngredients);
        tvSteps       = findViewById(R.id.tvSteps);
        tvOwner       = findViewById(R.id.tvOwner);
        imgRecipe     = findViewById(R.id.imgRecipe);
        ratingBar     = findViewById(R.id.ratingBar);
        btnFavorite   = findViewById(R.id.btnFavorite);
        btnEdit       = findViewById(R.id.btnEdit);

        int recipeId = getIntent().getIntExtra("recipe_id", -1);
        if (recipeId == -1) { finish(); return; }

        recipe = db.getRecipeById(recipeId);
        if (recipe == null) { finish(); return; }

        bindData();

        // Only owner can edit
        if (!recipe.getOwnerUsername().equals(session.getUsername())) {
            btnEdit.setVisibility(View.GONE);
        }

        ratingBar.setOnRatingBarChangeListener((rb, rating, fromUser) -> {
            if (fromUser) {
                recipe.setRating(rating);
                db.updateRating(recipe.getId(), rating);
                Toast.makeText(this, "Rating saved", Toast.LENGTH_SHORT).show();
            }
        });

        btnFavorite.setOnClickListener(v -> {
            int newVal = recipe.isFavorite() == 1 ? 0 : 1;
            recipe.setFavorite(newVal);
            db.updateFavorite(recipe.getId(), newVal);
            updateFavoriteBtn();
            Toast.makeText(this, newVal == 1 ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        });

        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, EditRecipeActivity.class);
            i.putExtra("recipe_id", recipe.getId());
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh in case edited
        if (recipe != null) {
            recipe = db.getRecipeById(recipe.getId());
            if (recipe != null) bindData();
        }
    }

    private void bindData() {
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(recipe.getTitle());
        tvTitle.setText(recipe.getTitle());
        tvCategory.setText(recipe.getCategory());
        tvPrepTime.setText("Preparation: " + recipe.getPrepTime() + " min");
        tvIngredients.setText(recipe.getIngredients());
        tvSteps.setText(recipe.getSteps());
        tvOwner.setText("Recipe by: " + recipe.getOwnerUsername());
        ratingBar.setRating(recipe.getRating());
        updateFavoriteBtn();

        if (!TextUtils.isEmpty(recipe.getImageUri())) {
            try {
                imgRecipe.setImageURI(Uri.parse(recipe.getImageUri()));
            } catch (Exception e) {
                imgRecipe.setImageResource(R.drawable.ic_food_placeholder);
            }
        } else {
            imgRecipe.setImageResource(R.drawable.ic_food_placeholder);
        }
    }

    private void updateFavoriteBtn() {
        btnFavorite.setText(recipe.isFavorite() == 1 ? "★ Remove from favorites" : "☆ Add to favorites");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
