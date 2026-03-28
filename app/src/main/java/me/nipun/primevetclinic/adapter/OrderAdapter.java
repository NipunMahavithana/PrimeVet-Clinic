package me.nipun.primevetclinic.adapter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.fragment.PurchaseItemsFragment;
import me.nipun.primevetclinic.model.Booking;
import me.nipun.primevetclinic.model.Order;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder>{

    private List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_purchase_history, parent, false);
        return new OrderAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderAdapter.ViewHolder holder, int position) {

        Order order = orderList.get(position);
        String oid = order.getOrderId();

        holder.orderid.setText("Order Id :"+ order.getOrderId());
        holder.orderstatus.setText(order.getStatus());
        holder.ordertotal.setText(Double.toString(order.getTotalAmount()));

        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("orderId", oid); // ✅ this must be non-null

            PurchaseItemsFragment fragment = new PurchaseItemsFragment();
            fragment.setArguments(bundle);

            ((FragmentActivity) v.getContext())
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView orderid, orderstatus, ordertotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            orderid = itemView.findViewById(R.id.txtOrderId);
            orderstatus = itemView.findViewById(R.id.txtOrderStatus);
            ordertotal = itemView.findViewById(R.id.txtTotal);
        }
    }

}
