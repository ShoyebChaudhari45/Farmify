package com.example.agroomart;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class NewOrdersAdapter extends RecyclerView.Adapter<NewOrdersAdapter.ViewHolder> {

    private Context context;
    private List<NewOrdersModel> orderList;

    public NewOrdersAdapter(Context context, List<NewOrdersModel> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_new_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NewOrdersModel order = orderList.get(position);

        holder.name.setText(order.getName());
        holder.price.setText("Price: ₹" + order.getPrice());
        holder.quantity.setText("Quantity: " + order.getQuantity());
        holder.detail.setText(order.getDetail());

        // Decode Base64 image
        if (order.getImage() != null && !order.getImage().isEmpty()) {
            byte[] decodedString = Base64.decode(order.getImage(), Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            holder.image.setImageBitmap(decodedByte);
        }

        // Move order to "OrdersHistory" on button click
        holder.doneButton.setOnClickListener(v -> {
            DatabaseReference historyRef = FirebaseDatabase.getInstance().getReference("OrdersHistory").child(order.getId());
            historyRef.setValue(order).addOnSuccessListener(aVoid -> {
                Toast.makeText(context, "Order moved to history", Toast.LENGTH_SHORT).show();

                // Remove item from current list and update UI
                orderList.remove(position);
                notifyItemRemoved(position);
            }).addOnFailureListener(e -> Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, quantity, detail;
        ImageView image;
        Button doneButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.order_name);
            price = itemView.findViewById(R.id.order_price);
            quantity = itemView.findViewById(R.id.order_quantity);
            detail = itemView.findViewById(R.id.order_detail);
            image = itemView.findViewById(R.id.order_image);
            doneButton = itemView.findViewById(R.id.done_button);
        }
    }
}
