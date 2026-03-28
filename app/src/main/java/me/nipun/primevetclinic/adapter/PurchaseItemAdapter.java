package me.nipun.primevetclinic.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.model.OrderItem;
import me.nipun.primevetclinic.model.Product;

public class PurchaseItemAdapter extends RecyclerView.Adapter<PurchaseItemAdapter.ViewHolder>{
    private List<OrderItem> itemList;
    private Map<String, String> productNames; // productId -> name

    public PurchaseItemAdapter(List<OrderItem> itemList, Map<String, String> productNames) {
    }

    public void PurchaseItemsAdapter(List<OrderItem> itemList, Map<String, String> productNames) {
        this.itemList = itemList;
        this.productNames = productNames;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_purchase_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        OrderItem item = itemList.get(position);

        String name = productNames.get(item.getProductId());

        holder.txtName.setText(name != null ? name : "Loading...");
        holder.txtQty.setText("Qty: " + item.getQuantity());
        holder.txtPrice.setText("Rs. " + item.getUnitPrice());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtQty, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtName);
            txtQty = itemView.findViewById(R.id.txtQty);
            txtPrice = itemView.findViewById(R.id.txtPrice);
        }
    }
}

