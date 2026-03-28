package me.nipun.primevetclinic.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.adapter.BookingAdapter;
import me.nipun.primevetclinic.adapter.OrderAdapter;
import me.nipun.primevetclinic.databinding.FragmentAppointmentsBinding;
import me.nipun.primevetclinic.databinding.FragmentOrdersBinding;
import me.nipun.primevetclinic.model.Booking;
import me.nipun.primevetclinic.model.Order;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private List<Order> orderList;
    private OrderAdapter adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentOrdersBinding.inflate(inflater, container, false);


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerViewLoadPurchaseHistory.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false)
        );
        adapter = new OrderAdapter(orderList);
        binding.recyclerViewLoadPurchaseHistory.setAdapter(adapter);

        loadOrders();

    }

    private void loadOrders() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();

        db.collection("orders")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    orderList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Order orders = doc.toObject(Order.class);
                        orderList.add(orders);
                    }

                    if (orderList.isEmpty()) {
                        binding.textEmptyPurchaseHistory.setVisibility(View.VISIBLE);
                        binding.recyclerViewLoadPurchaseHistory.setVisibility(View.GONE);
                    } else {
                        binding.textEmptyPurchaseHistory.setVisibility(View.GONE);
                        binding.recyclerViewLoadPurchaseHistory.setVisibility(View.VISIBLE);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        orderList = new ArrayList<>();


    }
}