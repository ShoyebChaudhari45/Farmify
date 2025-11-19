package com.example.agroomart;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;

public class FarmerHomeActivity extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<String> permissionLauncher;
    private ImageView selectedImageView;
    private Uri imageUri;
    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private SharedPreferences sharedPreferences;

    private CardView newOrders,orderHistory;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_home);

        databaseReference = FirebaseDatabase.getInstance().getReference("Products");

        FloatingActionButton fab = findViewById(R.id.fab_add_product);
        fab.setOnClickListener(view -> showAddProductDialog());

        newOrders=findViewById(R.id.cardNewOrders);
        orderHistory=findViewById(R.id.cardOrderHistory);

        newOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i=new Intent(FarmerHomeActivity.this,NewOrderActivity.class);
                startActivity(i);
            }
        });

        orderHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i=new Intent(FarmerHomeActivity.this,HistoryOrdersActivity.class);
                startActivity(i);
            }
        });

        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);

        // Drawer Layout setup


        // Handle image picking
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        selectedImageView.setImageURI(imageUri);
                    }
                });

        // Request permission for gallery access
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openGallery();
                    } else {
                        Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show();
                    }
                });

        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Handle Navigation Item Clicks
        navView.setNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.nav_dashboard) {
                Intent i = new Intent(FarmerHomeActivity.this, FarmerHomeActivity.class);
                startActivity(i);
            }

            if (itemId == R.id.nav_logout) {
                logout();
            }

            drawerLayout.closeDrawers();
            return true;
        });

    }

    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        builder.setView(view);

        EditText etProductName = view.findViewById(R.id.et_product_name);
        EditText etProductDetail = view.findViewById(R.id.et_product_detail);
        EditText etProductQuantity = view.findViewById(R.id.et_product_quantity);
        EditText etProductPrice = view.findViewById(R.id.et_product_price);
        selectedImageView = view.findViewById(R.id.iv_product_image);
        Button btnChooseImage = view.findViewById(R.id.btn_choose_image);
        Button btnSaveProduct = view.findViewById(R.id.btn_save_product);

        AlertDialog dialog = builder.create();
        dialog.show();

        btnChooseImage.setOnClickListener(v -> checkGalleryPermission());

        btnSaveProduct.setOnClickListener(v -> {
            String name = etProductName.getText().toString().trim();
            String detail = etProductDetail.getText().toString().trim();
            String quantity = etProductQuantity.getText().toString().trim();
            String price = etProductPrice.getText().toString().trim();

            if (name.isEmpty() || detail.isEmpty() || quantity.isEmpty() || price.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Fill all details & select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            String encodedImage = encodeImage();
            saveProductToFirebase(name, detail, quantity, price, encodedImage);
            dialog.dismiss();
        });
    }

    private void checkGalleryPermission() {
        if (shouldShowRequestPermissionRationale(Manifest.permission.READ_MEDIA_IMAGES)) {
            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            openGallery();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private String encodeImage() {
        Bitmap bitmap = ((BitmapDrawable) selectedImageView.getDrawable()).getBitmap();
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
        byte[] byteArray = stream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private void saveProductToFirebase(String name, String detail, String quantity, String price, String image) {
        String productId = UUID.randomUUID().toString();
        HashMap<String, Object> productMap = new HashMap<>();
        productMap.put("id", productId);
        productMap.put("name", name);
        productMap.put("detail", detail);
        productMap.put("quantity", quantity);
        productMap.put("price", price);
        productMap.put("image", image);

        databaseReference.child(productId).setValue(productMap)
                .addOnSuccessListener(unused -> Toast.makeText(this, "Product Added", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void logout() {
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("UserType"); // Removes only "UserType" key
        editor.apply(); // Applies changes asynchronously
// Ensure changes are applied immediately

        // Debugging log
        //Log.d("Logout", "User logged out successfully");

        // Redirect to LoginActivity & clear activity history
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Close current activity
    }




}
