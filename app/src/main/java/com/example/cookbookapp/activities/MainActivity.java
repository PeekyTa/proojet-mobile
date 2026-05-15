package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.adapters.RecipeAdapter;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;
import com.example.cookbookapp.models.Recipe;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    RecipeAdapter adapter;
    DatabaseHelper db;
    SessionManager session;
    FloatingActionButton fabAdd;
    EditText etSearch;
    Spinner spinnerCategory;
    TextView tvWelcome, tvEmpty;
    BottomNavigationView bottomNav;

    private int currentTab = R.id.nav_all;
    private List<Recipe> fullList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmpty = findViewById(R.id.tvEmpty);
        bottomNav = findViewById(R.id.bottomNav);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tvWelcome.setText("Hello, " + session.getUsername() + "!");

        // Category spinner
        String[] categories = {"All categories", "Main course", "Breakfast", "Dessert", "Tunisian", "Healthy", "Asian"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(spinnerAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) { applyFilters(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void afterTextChanged(Editable s) {}
            public void onTextChanged(CharSequence s, int st, int b, int c) { applyFilters(); }
        });

        bottomNav.setOnItemSelectedListener(item -> {
            currentTab = item.getItemId();
            etSearch.setText("");
            spinnerCategory.setSelection(0);
            loadForTab();
            return true;
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddRecipeActivity.class)));

        populateAvatars();
        loadForTab();
    }

    private void populateAvatars() {
        android.widget.LinearLayout llAvatars = findViewById(R.id.llAvatars);
        String[] names = {"Alice", "Bob", "Charlie", "David", "Eve", "Frank"};
        for (String name : names) {
            View view = getLayoutInflater().inflate(R.layout.item_avatar, llAvatars, false);
            TextView tvName = view.findViewById(R.id.tvAvatarName);
            tvName.setText(name);
            llAvatars.addView(view);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadForTab();
    }

    private void loadForTab() {
        if (currentTab == R.id.nav_all) {
            fullList = db.getAllRecipes();
        } else if (currentTab == R.id.nav_favorites) {
            fullList = db.getFavoriteRecipes();
        } else if (currentTab == R.id.nav_mine) {
            fullList = db.getMyRecipes(session.getUsername());
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        String cat = spinnerCategory.getSelectedItemPosition() == 0
                ? "" : spinnerCategory.getSelectedItem().toString();

        List<Recipe> filtered = new ArrayList<>();
        for (Recipe r : fullList) {
            boolean matchQuery = query.isEmpty()
                    || r.getTitle().toLowerCase().contains(query)
                    || r.getIngredients().toLowerCase().contains(query)
                    || r.getCategory().toLowerCase().contains(query);
            boolean matchCat = cat.isEmpty() || r.getCategory().equals(cat);
            if (matchQuery && matchCat) filtered.add(r);
        }

        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);

        adapter = new RecipeAdapter(filtered, db, recipe -> {
            Intent i = new Intent(this, RecipeDetailActivity.class);
            i.putExtra("recipe_id", recipe.getId());
            startActivity(i);
        }, (recipe, position) -> {
            // Long press: delete if owner
            if (recipe.getOwnerUsername().equals(session.getUsername())) {
                new AlertDialog.Builder(this)
                        .setTitle("Delete")
                        .setMessage("Delete \"" + recipe.getTitle() + "\"?")
                        .setPositiveButton("Delete", (d, w) -> {
                            db.deleteRecipe(recipe.getId());
                            loadForTab();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Do you want to logout?")
                    .setPositiveButton("Yes", (d, w) -> {
                        session.logout();
                        Intent i = new Intent(this, LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        } else if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
