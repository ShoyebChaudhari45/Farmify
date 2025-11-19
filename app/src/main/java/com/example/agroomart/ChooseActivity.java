package com.example.agroomart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ChooseActivity extends AppCompatActivity {

    private CardView cardUser, cardFarmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize CardViews
        cardUser = findViewById(R.id.cardUser);
        cardFarmer = findViewById(R.id.cardFarmer);

        // Set Click Listeners
        cardUser.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, UserRegistrationActivity.class);
            startActivity(intent);
        });

        cardFarmer.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, FarmerRegistrationActivity.class);
            startActivity(intent);
        });
    }
}
