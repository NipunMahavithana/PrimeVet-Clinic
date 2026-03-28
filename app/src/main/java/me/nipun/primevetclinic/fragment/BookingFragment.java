package me.nipun.primevetclinic.fragment;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;
import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.databinding.FragmentBookingBinding;
import me.nipun.primevetclinic.model.Booking;
import me.nipun.primevetclinic.model.Pet;
import me.nipun.primevetclinic.model.User;

public class BookingFragment extends Fragment {

    private FragmentBookingBinding binding;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore db;
    private FirebaseFirestore firestore;

    List<String> petNames = new ArrayList<>();
    List<String> petIds = new ArrayList<>();

    String selectedPetId = "";
    String selectedPetName = "";
    String selectedType = "";
    private double total = 250;
    private boolean paymentActive;

    private String username;
    private String useremail;
    private String usermobile;
    private String useraddress;
    private String appointmentDate;
    private String appointmentTime;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        db = FirebaseFirestore.getInstance();


        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
        if (firebaseUser != null) {

            String uid = firebaseUser.getUid();
            firestore.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            User user = documentSnapshot.toObject(User.class);

                            username = user.getName();
                            useremail = user.getEmail();
                            usermobile = user.getMobile();
                            useraddress = user.getAddress();

                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("FireStore", "Error: " + e.getMessage());
                        }
                    });

        }


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatePicker datePicker = binding.datePicker;
        EditText editText = binding.editTextDate;

        Calendar today = Calendar.getInstance(); // current date
        binding.cardCheckup.setOnClickListener(v -> selectCard("Checkup"));
        binding.cardVaccine.setOnClickListener(v -> selectCard("Vaccine"));

        datePicker.init(
                datePicker.getYear(),
                datePicker.getMonth(),
                datePicker.getDayOfMonth(),
                (view1, year, monthOfYear, dayOfMonth) -> {

                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, monthOfYear, dayOfMonth);


                    if (selectedDate.before(today)) {

                        Toast.makeText(getContext(),
                                "You can't select previous dates",
                                Toast.LENGTH_SHORT).show();


                        datePicker.updateDate(
                                today.get(Calendar.YEAR),
                                today.get(Calendar.MONTH),
                                today.get(Calendar.DAY_OF_MONTH)
                        );

                    } else {
                        String date = String.format("%02d/%02d/%d",
                                dayOfMonth, (monthOfYear + 1), year);

                        editText.setText(date);
                    }
                }
        );


        binding.bookingConfirmBtn.setOnClickListener(v -> {

            saveBooking();


        });

        AutoCompleteTextView petType = view.findViewById(R.id.booking_time);
        String[] types = {"08.00",
                "08:30",

                "09:00",
                "09:30",

                "10:00",
                "10:30",

                "11:00",
                "11:30",

                "12:00",
                "12:30",

                "13:00",
                "13:30",

                "14:00",
                "14:30",

                "15:00",
                "15:30",

        };
        ArrayAdapter<String> pettypeadapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                types
        );
        petType.setAdapter(pettypeadapter);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadPets();

    }

    private void loadPets() {

        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();

        db.collection("pet")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(query -> {

                    petNames.clear();
                    petIds.clear();

                    for (DocumentSnapshot doc : query) {

                        Pet pet = doc.toObject(Pet.class);

                        petNames.add(pet.getPet_name());
                        petIds.add(doc.getId()); // 🔥 store document ID
                    }

                    setupDropdown();
                });
    }

    private void setupDropdown() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                petNames
        );

        binding.bookingChoosePet.setAdapter(adapter);

        binding.bookingChoosePet.setOnItemClickListener((parent, view, position, id) -> {

            selectedPetId = petIds.get(position); // 🔥 get selected pet ID
            selectedPetName = petNames.get(position); // 🔥 get selected pet Name

            //Toast.makeText(getContext(), "Selected: " + petNames.get(position), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    private void selectCard(String type) {
        selectedType = type;


        binding.cardCheckup.setStrokeColor(getResources().getColor(R.color.md_theme_background));
        binding.cardVaccine.setStrokeColor(getResources().getColor(R.color.md_theme_background));


        if (type.equals("Checkup")) {
            binding.cardCheckup.setStrokeColor(getResources().getColor(R.color.md_theme_primaryContainer));
        } else {
            binding.cardVaccine.setStrokeColor(getResources().getColor(R.color.md_theme_primaryContainer));
        }


//        Toast.makeText(getContext(), "Selected: " + selectedType, Toast.LENGTH_SHORT).show();
    }

    private void saveBooking() {

        String petId = selectedPetId;
        String appointmentType = selectedType;
        String petName = selectedPetName;
        appointmentDate = binding.editTextDate.getText().toString();
        appointmentTime = binding.bookingTime.getText().toString();


        if (selectedPetId.isEmpty()) {
            Toast.makeText(getContext(), "Please select a pet", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedType.isEmpty()) {
            Toast.makeText(getContext(), "Please select appointment type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (appointmentDate.isEmpty()) {
            Toast.makeText(getContext(), "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (appointmentTime.isEmpty()) {
            Toast.makeText(getContext(), "Please select a time slot", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Format matching your input
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            // Combine date + selected time slot
            Date selectedDateTime = sdf.parse(appointmentDate + " " + appointmentTime);
            // Current date & time
            Date now = new Date();
            // Get today's date only (without time)
            SimpleDateFormat dateOnly = new SimpleDateFormat("dd/MM/yyyy");
            String todayStr = dateOnly.format(now);
            // Check if selected date is today
            if (appointmentDate.equals(todayStr)) {
                if (selectedDateTime.before(now)) {
                    Toast.makeText(getContext(), "Selected time has already passed", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        paymentActive = true;

        if (paymentActive) {
            InitRequest req = new InitRequest();
            req.setSandBox(true);

            req.setMerchantId("1222770");
            req.setMerchantSecret("MjYyMjUxMjk5MzI4MzIwNzY2ODc5NzAxMjQzNzA2NzE0Nzc3NTE=");
            req.setCurrency("LKR");
            req.setAmount(total);
            req.setOrderId(String.valueOf(System.currentTimeMillis()));

            req.setItemsDescription("");

//            req.getCustomer().setFirstName(username);
//            req.getCustomer().setEmail(useremail);
//            req.getCustomer().getAddress().setCountry("Sri Lanka");

            req.getCustomer().setFirstName(username);
            req.getCustomer().setLastName(username);
            req.getCustomer().setEmail(useremail);
            req.getCustomer().setPhone(usermobile);
            req.getCustomer().getAddress().setAddress(useraddress);
            req.getCustomer().getAddress().setCity("No");
            req.getCustomer().getAddress().setCountry("Sri Lanka");

            //req.setNotifyUrl("https://eshop.requestcatcher.com/");

            Intent intent = new Intent(getActivity(), PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

            payhereLauncher.launch(intent);
        }

    }

    private final ActivityResultLauncher<Intent> payhereLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
            Intent data = result.getData();
            if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

                if (response != null && response.isSuccess()) {

                    StatusResponse statusResponse = response.getData();


                    // Save order to firestore
                    saveBookingtoFb(statusResponse);


                    Log.i("PAYHERE", "Payment Success!");

                } else {
                    Log.e("PAYHERE", response.getData().getMessage());
                }

            }
        } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
            Log.e("PAYHERE", "Payment Canceled!");
        }

    });

    private void saveBookingtoFb(StatusResponse statusResponse) {

        String uid = firebaseAuth.getCurrentUser().getUid();
        Booking booking = new Booking();

        booking.setUserId(uid);
        booking.setPet_id(selectedPetId);
        booking.setBooking_type(selectedType);
        booking.setBooking_date(appointmentDate);
        booking.setBooking_time(appointmentTime);
        booking.setPet_name(selectedPetName);
        booking.setBooing_status("Pending");
        booking.setBooking_id(String.valueOf(System.currentTimeMillis()));

        db.collection("appointment")  // <-- your collection
                .add(booking)      // add() creates a new document automatically
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getContext(), "Appointment added", Toast.LENGTH_SHORT).show();

                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new AppointmentsFragment())
                            .commit();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to save appointment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });


    }
//        return binding.getRoot();

}

