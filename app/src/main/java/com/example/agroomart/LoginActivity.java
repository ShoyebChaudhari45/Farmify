package com.example.agroomart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etMobile, etPassword;
    private MaterialButton btnLogin;
    private DatabaseReference usersRef, farmersRef;
    private SharedPreferences sharedPreferences;
    TextView dont;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etMobile = findViewById(R.id.etMobile);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        dont=findViewById(R.id.dont);

        dont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i =new Intent(LoginActivity.this,ChooseActivity.class);
                startActivity(i);
            }
        });

        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        farmersRef = FirebaseDatabase.getInstance().getReference("Farmers");

        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        // Check if user is already logged in
        checkOneTimeLogin();

        btnLogin.setOnClickListener(view -> loginUser());
    }

    private void checkOneTimeLogin() {
        String userType = sharedPreferences.getString("UserType", null);
        if (userType != null) {
            if (userType.equals("User")) {
                startActivity(new Intent(LoginActivity.this, UserHomeActivity.class));
            } else if (userType.equals("Farmer")) {
                startActivity(new Intent(LoginActivity.this, FarmerHomeActivity.class));
            }
            finish(); // Close login activity
        }
    }

    private void loginUser() {
        String mobile = etMobile.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(mobile) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check in Farmers Database
        farmersRef.orderByChild("mobile").equalTo(mobile).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String storedPassword = snapshot.child("password").getValue(String.class);
                        if (storedPassword != null && storedPassword.equals(password)) {
                            saveLoginSession("Farmer");
                            startActivity(new Intent(LoginActivity.this, FarmerHomeActivity.class));
                            finish();
                            return;
                        }
                    }
                }
                // If not found in Farmers, check in Users
                checkUsersDatabase(mobile, password);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(LoginActivity.this, "Database error!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkUsersDatabase(String mobile, String password) {
        usersRef.orderByChild("mobile").equalTo(mobile).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Log.d("FirebaseData", "User  Snapshot: " + snapshot.getValue()); // Debugging

                        if (snapshot.hasChild("password")) { // Check if "password" exists
                            String storedPassword = snapshot.child("password").getValue(String.class);
                            Log.d("FirebaseData", "Stored Password: " + storedPassword); // Debugging

                            if (storedPassword != null && storedPassword.equals(password)) {
                                saveLoginSession("User ");
                                startActivity(new Intent(LoginActivity.this, UserHomeActivity.class));
                                finish();
                                return;
                            } else {
                                Log.d("FirebaseData", "Password does not match for user: " + mobile);
                            }
                        } else {
                            Log.d("FirebaseData", "Password field does not exist for user: " + mobile);
                        }
                    }
                } else {
                    Log.d("FirebaseData", "No user found with mobile: " + mobile);
                }
                Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(LoginActivity.this, "Database error!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveLoginSession(String userType) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("UserType", userType);
        editor.apply();
    }
}
