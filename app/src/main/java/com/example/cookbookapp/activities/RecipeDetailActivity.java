package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.CarouselAdapter;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class RecipeDetailActivity extends AppCompatActivity {

    TextView tvTitle, tvCategory, tvPrepTime, tvIngredients, tvSteps, tvOwner, tvDescription;
    ViewPager2 viewPagerCarousel;
    TabLayout tabLayoutIndicator;
    RatingBar ratingBar;
    ImageButton btnFavorite, btnBack;
    Button btnEdit;
    DatabaseHelper db;
    SessionManager session;
    Recipe recipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        tvTitle           = findViewById(R.id.tvTitle);
        tvCategory        = findViewById(R.id.tvCategory);
        tvPrepTime        = findViewById(R.id.tvPrepTime);
        tvIngredients     = findViewById(R.id.tvIngredients);
        tvSteps           = findViewById(R.id.tvSteps);
        tvOwner           = findViewById(R.id.tvOwner);
        tvDescription     = findViewById(R.id.tvDescription);
        viewPagerCarousel = findViewById(R.id.viewPagerCarousel);
        tabLayoutIndicator = findViewById(R.id.tabLayoutIndicator);
        ratingBar         = findViewById(R.id.ratingBar);
        btnFavorite       = findViewById(R.id.btnFavorite);
        btnEdit           = findViewById(R.id.btnEdit);
        btnBack           = findViewById(R.id.btnBack);

        int recipeId = getIntent().getIntExtra("recipe_id", -1);
        if (recipeId == -1) { finish(); return; }

        recipe = db.getRecipeById(recipeId);
        if (recipe == null) { finish(); return; }

        bindData();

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

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recipe != null) {
            recipe = db.getRecipeById(recipe.getId());
            if (recipe != null) bindData();
        }
    }

    private void bindData() {
        tvTitle.setText(recipe.getTitle());
        tvCategory.setText(recipe.getCategory());
        tvPrepTime.setText(recipe.getPrepTime() + " min");
        tvIngredients.setText(recipe.getIngredients());
        tvSteps.setText(recipe.getSteps());
        tvOwner.setText(recipe.getOwnerUsername());
        tvDescription.setText("Enjoy this delicious " + recipe.getCategory().toLowerCase() + " recipe prepared with fresh ingredients and love.");
        ratingBar.setRating(recipe.getRating());
        updateFavoriteBtn();

        CarouselAdapter adapter = new CarouselAdapter(recipe.getImageUri());
        viewPagerCarousel.setAdapter(adapter);

        new TabLayoutMediator(tabLayoutIndicator, viewPagerCarousel, (tab, position) -> {}).attach();
    }

    private void updateFavoriteBtn() {
        btnFavorite.setImageResource(recipe.isFavorite() == 1 ? R.drawable.ic_favorite : R.drawable.ic_favorite);
        btnFavorite.setAlpha(recipe.isFavorite() == 1 ? 1.0f : 0.4f);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
