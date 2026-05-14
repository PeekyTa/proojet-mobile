package com.example.cookbookapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbookapp.R;
import com.example.cookbookapp.database.DatabaseHelper;
import com.example.cookbookapp.database.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    TextView tvUsername, tvEmail, tvRecipeCount, tvFavCount;
    Button btnLogout;
    SessionManager session;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        session = new SessionManager(this);
        db = new DatabaseHelper(this);

        tvUsername    = findViewById(R.id.tvUsername);
        tvEmail       = findViewById(R.id.tvEmail);
        tvRecipeCount = findViewById(R.id.tvRecipeCount);
        tvFavCount    = findViewById(R.id.tvFavCount);
        btnLogout     = findViewById(R.id.btnLogout);

        String username = session.getUsername();
        tvUsername.setText(username);
        tvEmail.setText(session.getEmail());
        tvRecipeCount.setText(String.valueOf(db.getMyRecipes(username).size()));
        tvFavCount.setText(String.valueOf(db.getFavoriteRecipes().size()));

        btnLogout.setOnClickListener(v ->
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
                        .show());
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
