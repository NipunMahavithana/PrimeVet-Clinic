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
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.adapter.BookingAdapter;
import me.nipun.primevetclinic.adapter.HomePetsAdapter;
import me.nipun.primevetclinic.databinding.FragmentAppointmentsBinding;
import me.nipun.primevetclinic.databinding.FragmentBookingBinding;
import me.nipun.primevetclinic.databinding.FragmentHomeBinding;
import me.nipun.primevetclinic.databinding.ItemBookingBinding;
import me.nipun.primevetclinic.model.Booking;
import me.nipun.primevetclinic.model.Pet;

public class AppointmentsFragment extends Fragment {

    private FragmentAppointmentsBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private List<Booking> appointmentList;
    private BookingAdapter adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentAppointmentsBinding.inflate(inflater, container, false);


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerViewLoadBookings.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false)
        );
        adapter = new BookingAdapter(appointmentList);
        binding.recyclerViewLoadBookings.setAdapter(adapter);

        loadAppointments();

    }

    private void loadAppointments() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();

        db.collection("appointment")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    appointmentList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking appointment = doc.toObject(Booking.class);
                        appointmentList.add(appointment);
                    }

                    if (appointmentList.isEmpty()) {
                        binding.textEmptyAppointments.setVisibility(View.VISIBLE);
                        binding.recyclerViewLoadBookings.setVisibility(View.GONE);
                    } else {
                        binding.textEmptyAppointments.setVisibility(View.GONE);
                        binding.recyclerViewLoadBookings.setVisibility(View.VISIBLE);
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
        appointmentList = new ArrayList<>();


    }
}