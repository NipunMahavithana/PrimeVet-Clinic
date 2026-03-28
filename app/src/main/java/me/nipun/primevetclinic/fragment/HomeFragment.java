package me.nipun.primevetclinic.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.activity.MainActivity;
import me.nipun.primevetclinic.activity.MapsActivity;
import me.nipun.primevetclinic.activity.UserProfileActivity;
import me.nipun.primevetclinic.adapter.HomePetsAdapter;
import me.nipun.primevetclinic.databinding.FragmentHomeBinding;
import me.nipun.primevetclinic.model.Pet;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private List<Pet> petList;
    private HomePetsAdapter adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);



        binding.homeRegPetBtn.setOnClickListener(v -> {
            PetsFragment petsFragment = new PetsFragment();


            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, petsFragment)
                    .addToBackStack(null)
                    .commit();
        });

        binding.findus.setOnClickListener(v -> {


            Intent intent = new Intent(requireActivity(), MapsActivity.class);
            startActivity(intent);
        });

        binding.homeBookingBtn.setOnClickListener(v -> {
            BookingFragment bookingFragment = new BookingFragment();

            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, bookingFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerViewHomePets.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        adapter = new HomePetsAdapter(petList);
        binding.recyclerViewHomePets.setAdapter(adapter);

        loadPets();

    }

    private void loadPets() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();

        db.collection("pet")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    petList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Pet pet = doc.toObject(Pet.class);
                        petList.add(pet);
                    }

                    adapter.notifyDataSetChanged();

                    if (petList.isEmpty()) {
                        binding.txtNoPets.setVisibility(View.VISIBLE);
                        binding.recyclerViewHomePets.setVisibility(View.GONE);
                    } else {
                        binding.txtNoPets.setVisibility(View.GONE);
                        binding.recyclerViewHomePets.setVisibility(View.VISIBLE);
                    }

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
        petList = new ArrayList<>();


    }


}
