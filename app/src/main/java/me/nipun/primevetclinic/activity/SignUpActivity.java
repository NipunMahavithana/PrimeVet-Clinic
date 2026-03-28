package me.nipun.primevetclinic.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.databinding.ActivitySignUpBinding;
import me.nipun.primevetclinic.model.User;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();

        binding.signupBtnSignin.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
            startActivity(intent);
            finish();
        });

        binding.signupBtnSignup.setOnClickListener(view -> {

            String name = binding.signupInputName.getText().toString().trim();
            String email = binding.signupInputEmail.getText().toString().trim();
            String mobile = binding.signupInputMobile.getText().toString().trim();
            String address = binding.signupInputAddress.getText().toString().trim();
            String password = binding.signupInputPassword.getText().toString().trim();
            String retypePassword = binding.signupInputRetypePassword.getText().toString().trim();

            if (name.isEmpty()) {
                binding.signupInputName.setError("Name is required");
                binding.signupInputName.requestFocus();
                return;
            }

            if (email.isEmpty()) {
                binding.signupInputEmail.setError("Email is required");
                binding.signupInputEmail.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.signupInputEmail.setError("Enter valid email");
                binding.signupInputEmail.requestFocus();
                return;
            }

            if (mobile.isEmpty()) {
                binding.signupInputMobile.setError("Mobile is required");
                binding.signupInputMobile.requestFocus();
                return;
            }

            if (mobile.length() != 10) {
                binding.signupInputMobile.setError("Mobile number must be 10 digits");
                binding.signupInputMobile.requestFocus();
                return;
            }

            if (address.isEmpty()) {
                binding.signupInputAddress.setError("Address is required");
                binding.signupInputAddress.requestFocus();
                return;
            }

            if (password.length() < 6) {
                binding.signupInputPassword.setError("Password must be at least 6 characters");
                binding.signupInputPassword.requestFocus();
                return;
            }

            if (!retypePassword.equals(password)) {
                binding.signupInputRetypePassword.setError("Password and retype password must be the same");
                binding.signupInputRetypePassword.requestFocus();
                return;
            }


            firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if (task.isSuccessful()) {

                        String uid = task.getResult().getUser().getUid();

                        User user = User.builder().uid(uid).name(name).email(email).mobile(mobile).address(address).build();

                        firebaseFirestore.collection("users").document(uid).set(user)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(getApplicationContext(), "Saved success", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
                                        startActivity(intent);
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {

                                    }
                                });


                    }
                }
            });

        });
    }
}