package me.nipun.primevetclinic.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.databinding.ActivityUserProfileBinding;
import me.nipun.primevetclinic.databinding.FragmentCheckoutBinding;
import me.nipun.primevetclinic.model.User;

public class UserProfileActivity extends AppCompatActivity {

    private ActivityUserProfileBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private String name;
    private String email;
    private String contact;
    private String address;
    private String profile_url;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;
    private FirebaseStorage storage;
    private StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityUserProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();

        if (firebaseUser != null) {

            String uid = firebaseUser.getUid();
            firestore.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            User user = documentSnapshot.toObject(User.class);

                            name = user.getName();
                            email = user.getEmail();
                            contact = user.getMobile();
                            address = user.getAddress();
                            profile_url = user.getProfile_url();

                            binding.profileInputName.setText(name);
                            binding.profileInputEmail.setText(email);
                            binding.profileInputContact.setText(contact);
                            binding.profileInputAddress.setText(address);

                        }

                        String path = documentSnapshot.getString("profile_url");

                        if (path != null && !path.isEmpty()) {

                            StorageReference fileRef = FirebaseStorage.getInstance()
                                    .getReference()
                                    .child(path);

                            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                Glide.with(this)
                                        .load(uri)
                                        .circleCrop()
                                        .into(binding.profileImage);
                            });

                        } else {
                            binding.profileImage.setImageResource(R.drawable.user);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("FireStore", "Error: " + e.getMessage());
                        }
                    });
        }

        binding.profileImage.setOnClickListener(v -> openFileChooser());

        binding.profileUpdateBtn.setOnClickListener(v->{
            String uname = binding.profileInputName.getText().toString().trim();
            String uemail = binding.profileInputEmail.getText().toString().trim();
            String umobile = binding.profileInputContact.getText().toString().trim();
            String uaddress = binding.profileInputAddress.getText().toString().trim();

            if (uname.isEmpty()) {
                binding.profileInputName.setError("Name is required");
                binding.profileInputName.requestFocus();
                return;
            }

            if (umobile.isEmpty()) {
                binding.profileInputContact.setError("Mobile is required");
                binding.profileInputContact.requestFocus();
                return;
            }

            if (!umobile.matches("\\d+")) {
                binding.profileInputContact.setError("Mobile must contain only numbers");
                binding.profileInputContact.requestFocus();
                return;
            }

            if (umobile.length() != 10) {
                binding.profileInputContact.setError("Mobile number must be 10 digits");
                binding.profileInputContact.requestFocus();
                return;
            }

            if (uaddress.isEmpty()) {
                binding.profileInputAddress.setError("Address is required");
                binding.profileInputAddress.requestFocus();
                return;
            }

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            if (currentUser == null) return;

            String uid = currentUser.getUid();

            // ✅ Update your existing User object
            User user = new User();
            user.setName(uname);
            user.setEmail(uemail);
            user.setMobile(umobile);
            user.setAddress(uaddress);
            user.setUid(uid);
            user.setProfile_url(profile_url);

            // ✅ Save to Firestore
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .set(user, SetOptions.merge()) // 🔥 overwrite with updated object
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(UserProfileActivity.this, UserProfileActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        });


    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {

            imageUri = data.getData();

            // Show selected image in ImageView
            Glide.with(this)
                    .load(imageUri)
                    .circleCrop() // 🔥 keeps it circular
                    .into(binding.profileImage);

            uploadImageToFirebase(); // 🔥 upload immediately
        }
    }

    private void uploadImageToFirebase() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || imageUri == null) return;

        String userId = user.getUid();
        String filePath = "profile_pictures/" + userId;

        // 🔥 File path: profile_pictures/{userId}
        StorageReference fileRef = storageReference
                .child(filePath);

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {

                    // ✅ Save ONLY path (not URL)
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(userId)
                            .update("profile_url", filePath);

                    Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show();


                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

}