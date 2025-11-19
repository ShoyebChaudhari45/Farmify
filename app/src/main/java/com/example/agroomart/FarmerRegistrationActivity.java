package com.example.agroomart;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class FarmerRegistrationActivity extends AppCompatActivity {

    private TextInputEditText etFarmerName, etMobile, etAddress, etEmail, etPassword;
    private MaterialButton btnRegister;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_farmer_registration);

        // Initialize Firebase Database
        databaseReference = FirebaseDatabase.getInstance().getReference("Farmers");

        // Initialize UI Elements
        etFarmerName = findViewById(R.id.etFarmerName);
        etMobile = findViewById(R.id.etMobile);
        etAddress = findViewById(R.id.etAddress);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);  // Added password field
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerFarmer());
    }

    private void registerFarmer() {
        String name = etFarmerName.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(mobile) || TextUtils.isEmpty(address) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mobile.length() != 10) {
            Toast.makeText(this, "Enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if mobile number already exists
        databaseReference.orderByChild("mobile").equalTo(mobile).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Toast.makeText(FarmerRegistrationActivity.this, "Mobile number already registered!", Toast.LENGTH_SHORT).show();
                } else {
                    saveFarmerToDatabase(name, mobile, address, email, password);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(FarmerRegistrationActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveFarmerToDatabase(String name, String mobile, String address, String email, String password) {
        String farmerId = databaseReference.push().getKey(); // Generate unique key

        Map<String, Object> farmer = new HashMap<>();
        farmer.put("id", farmerId);
        farmer.put("name", name);
        farmer.put("mobile", mobile);
        farmer.put("address", address);
        farmer.put("email", email);
        farmer.put("password", password); // Save password

        assert farmerId != null;
        databaseReference.child(farmerId).setValue(farmer)
                .addOnSuccessListener(aVoid -> Toast.makeText(FarmerRegistrationActivity.this, "Registration Successful!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(FarmerRegistrationActivity.this, "Failed to register: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
