package me.nipun.primevetclinic.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.adapter.CartAdapter;
import me.nipun.primevetclinic.adapter.OrderAdapter;
import me.nipun.primevetclinic.adapter.PurchaseItemAdapter;
import me.nipun.primevetclinic.databinding.FragmentCartBinding;
import me.nipun.primevetclinic.databinding.FragmentPurchaseItemsBinding;
import me.nipun.primevetclinic.model.CartItem;
import me.nipun.primevetclinic.model.Order;
import me.nipun.primevetclinic.model.OrderItem;

public class PurchaseItemsFragment extends Fragment {

    private RecyclerView recyclerView;
    private PurchaseItemAdapter adapter;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<OrderItem> itemList = new ArrayList<>();
    private Map<String, String> productNames = new HashMap<>();
    private FragmentPurchaseItemsBinding binding;

    private String orderId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentPurchaseItemsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orderId = getArguments().getString("orderId");
            Toast.makeText(getContext(), orderId, Toast.LENGTH_SHORT).show();
        }

        if (orderId == null) {
            Toast.makeText(getContext(), "Order ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        adapter = new PurchaseItemAdapter(itemList, productNames);
        binding.recyclerPurchaseItems.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerPurchaseItems.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

//        loadOrderItems();
    }

    private void loadOrderItems() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("orders")
                .get()
                .addOnSuccessListener(qds -> {
                    List<Order> orderList = new ArrayList<>();

                    for (DocumentSnapshot ds : qds.getDocuments()) {
                        Order order = ds.toObject(Order.class);
                        if (order != null) {
                            order.setDocumentId(ds.getId()); // 🔥 MUST
                            orderList.add(order);
                        }
                    }

                    OrderAdapter adapter = new OrderAdapter(orderList);
                    recyclerView.setAdapter(adapter);
                });
    }
}