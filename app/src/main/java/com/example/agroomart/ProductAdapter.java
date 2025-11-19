package com.example.agroomart;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agroomart.R;
import com.example.agroomart.Product;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        // Decode Base64 Image
        byte[] decodedBytes = Base64.decode(product.getImage(), Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        holder.productImage.setImageBitmap(bitmap);

        holder.productName.setText(product.getName());
        holder.productPrice.setText("₹" + product.getPrice());

        // Handle order button click
        holder.orderButton.setOnClickListener(view -> {
            saveOrderToFirebase(product);
            launchPhonePePayment(product.getPrice());
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice;
        Button orderButton;

        public ProductViewHolder(View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.imgProduct);
            productName = itemView.findViewById(R.id.txtProductName);
            productPrice = itemView.findViewById(R.id.txtProductPrice);
            orderButton = itemView.findViewById(R.id.btnOrder);
        }
    }

    private void saveOrderToFirebase(Product product) {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders");
        String orderId = orderRef.push().getKey();

        if (orderId == null) return;

        orderRef.child(orderId).setValue(product)
                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Order Placed Successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to place order", Toast.LENGTH_SHORT).show());
    }

    private void launchPhonePePayment(String amount) {
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setData(Uri.parse("upi://pay?pa=YOUR_UPI_ID&pn=Your Name&mc=1234&tid=021254&tr=021254&tn=Product Purchase&am=" + amount + "&cu=INR"));
//        context.startActivity(intent);
    }
}

