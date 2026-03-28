package me.nipun.primevetclinic.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.activity.SignInActivity;
import me.nipun.primevetclinic.activity.SignUpActivity;
import me.nipun.primevetclinic.databinding.ActivityMainBinding;
import me.nipun.primevetclinic.databinding.FragmentPetsBinding;
import me.nipun.primevetclinic.model.Pet;

public class PetsFragment extends Fragment {

    private FragmentPetsBinding binding;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    public static PetsFragment newInstance(String param1, String param2) {
        PetsFragment fragment = new PetsFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentPetsBinding.inflate(getLayoutInflater());


        binding.petsSaveBtnSave.setOnClickListener(view -> {

            String petname = binding.petsInputName.getText().toString().trim();
            String pettype = binding.pettype.getText().toString().trim();
            String petgender = binding.petgender.getText().toString().trim();
            String petyear = binding.petsInputAgeYear.getText().toString().trim();
            String petmonth = binding.petsInputAgeMonth.getText().toString().trim();
            String petkg = binding.petsInputWeightKg.getText().toString().trim();
            String petg = binding.petsInputWeightG.getText().toString().trim();


            if (petname.isEmpty()) {
                binding.petsInputName.setError("Pet Name is required");
                binding.petsInputName.requestFocus();
                return;
            }
            if (pettype.isEmpty()) {
                binding.pettype.setError("Pet Type is required");
                binding.pettype.requestFocus();
                return;
            }
            if (petgender.isEmpty()) {
                binding.petgender.setError("Pet Gender is required");
                binding.petgender.requestFocus();
                return;
            }
            if (petyear.isEmpty()) {
                binding.petsInputAgeYear.setError("Age Year is required");
                binding.petsInputAgeYear.requestFocus();
                return;
            }

            if (!petyear.matches("\\d+")) {
                binding.petsInputAgeYear.setError("Invalid Age Year");
                binding.petsInputAgeYear.requestFocus();
                return;
            }

            if (Integer.parseInt(petyear) <= 0) {
                binding.petsInputAgeYear.setError("Invalid Age");
                binding.petsInputAgeYear.requestFocus();
                return;
            }

            if (petmonth.isEmpty()) {
                binding.petsInputAgeMonth.setError("Age Month is required");
                binding.petsInputAgeMonth.requestFocus();
                return;
            }

            if (!petmonth.matches("\\d+")) {
                binding.petsInputAgeMonth.setError("Invalid Age Month");
                binding.petsInputAgeMonth.requestFocus();
                return;
            }

                if (petkg.isEmpty()) {
                    binding.petsInputWeightKg.setError("Weight in kg is required");
                    binding.petsInputWeightKg.requestFocus();
                    return;
                }
            if (!petkg.matches("\\d+")) {
                binding.petsInputWeightKg.setError("Invalid Weight");
                binding.petsInputWeightKg.requestFocus();
                return;
            }

            if (Integer.parseInt(petkg) <= 0) {
                binding.petsInputWeightKg.setError("Invalid Weight");
                binding.petsInputWeightKg.requestFocus();
                return;
            }
                if (petg.isEmpty()) {
                    binding.petsInputWeightG.setError("Weight in g is required");
                    binding.petsInputWeightG.requestFocus();
                    return;
                }

            if (!petg.matches("\\d+")) {
                binding.petsInputWeightG.setError("Invalid Weight");
                binding.petsInputWeightG.requestFocus();
                return;
            }


                String uid = firebaseAuth.getCurrentUser().getUid();

                Pet pet = new Pet();
                pet.setUserId(uid);
                pet.setPet_id(String.valueOf(System.currentTimeMillis()));
                pet.setPet_name(petname);
                pet.setPet_type(pettype);
                pet.setPet_gender(petgender);
                pet.setPet_year(petyear);
                pet.setPet_month(petmonth);
                pet.setPet_kg(petkg);
                pet.setPet_g(petg);

                // Save to "pet" collection
                db.collection("pet")  // <-- your collection
                        .add(pet)      // add() creates a new document automatically
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(getContext(), "Pet Saved!", Toast.LENGTH_SHORT).show();

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.fragment_container, new PetsFragment())
                                    .commit();

                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(getContext(), "Failed to save pet: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });


            });
            return binding.getRoot();
        }

        @Override
        public void onViewCreated (@NonNull View view, @Nullable Bundle savedInstanceState){
            super.onViewCreated(view, savedInstanceState);


            AutoCompleteTextView petType = view.findViewById(R.id.pettype);
            String[] types = {"Dog", "Cat", "Bird", "Rabbit"};
            ArrayAdapter<String> pettypeadapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    types
            );
            petType.setAdapter(pettypeadapter);


            AutoCompleteTextView petgender = view.findViewById(R.id.petgender);
            String[] gender = {"Male", "Female"};
            ArrayAdapter<String> genderadapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    gender
            );
            petgender.setAdapter(genderadapter);


        }

    }