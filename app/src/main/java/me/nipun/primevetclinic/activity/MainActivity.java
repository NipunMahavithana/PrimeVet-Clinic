package me.nipun.primevetclinic.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.databinding.ActivityMainBinding;
import me.nipun.primevetclinic.databinding.SideNavHeaderBinding;
import me.nipun.primevetclinic.fragment.AppointmentsFragment;
import me.nipun.primevetclinic.fragment.BookingFragment;
import me.nipun.primevetclinic.fragment.CartFragment;
import me.nipun.primevetclinic.fragment.CategoryFragment;
import me.nipun.primevetclinic.fragment.HomeFragment;
import me.nipun.primevetclinic.fragment.OrdersFragment;
import me.nipun.primevetclinic.fragment.PetsFragment;
import me.nipun.primevetclinic.fragment.SettingFragment;
import me.nipun.primevetclinic.fragment.StoreFragment;
import me.nipun.primevetclinic.listener.ShakeDetector;
import me.nipun.primevetclinic.model.User;

public class MainActivity extends AppCompatActivity  implements  NavigationView.OnNavigationItemSelectedListener,
        NavigationBarView.OnItemSelectedListener {

    private ActivityMainBinding binding;
    private SideNavHeaderBinding sideNavHeaderBinding;
    private MaterialToolbar toolbar;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private DrawerLayout drawerLayout;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private FirebaseStorage firebaseStorage;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private ShakeDetector shakeDetector;

    private long lastShakeTime = 0; // cooldown

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());

        View headerView = binding.sideNavigationView.getHeaderView(0);
        sideNavHeaderBinding = SideNavHeaderBinding.bind(headerView);

        drawerLayout = binding.drawerLayout;
        navigationView = binding.sideNavigationView;
        bottomNavigationView = binding.bottomNavigationView;
        toolbar = binding.toolbar;

        findViewById(R.id.appointmentsIcon).setOnClickListener(v -> {
            loadFragment(new AppointmentsFragment());
        });

        findViewById(R.id.orderIcon).setOnClickListener(v -> {
            loadFragment(new OrdersFragment());
        });


        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.drawer_open,
                R.string.drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        navigationView.setNavigationItemSelectedListener(this);
        bottomNavigationView.setOnItemSelectedListener(this);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            navigationView.getMenu().findItem(R.id.side_nav_home).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_home).setChecked(true);
        }

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        firebaseStorage = FirebaseStorage.getInstance();

        ImageView profileIcon = findViewById(R.id.profileIcon);
        profileIcon.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserProfileActivity.class);
            startActivity(intent);
        });

        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
        if (firebaseUser != null) {

            String uid = firebaseUser.getUid();
            firestore.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            User user = documentSnapshot.toObject(User.class);

                            sideNavHeaderBinding.headerUserEmail.setText(user.getEmail());
                            sideNavHeaderBinding.headerUserName.setText(user.getName());



                        } else {
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        }

                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("FireStore", "Error: " + e.getMessage());
                        }
                    });
            navigationView.getMenu().findItem(R.id.side_nav_logout).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_login).setVisible(false);

            /// change of set profile image
//            sideNavHeaderBinding.headerProfilePic.setOnClickListener(view -> {
//                Intent intent = new Intent();
//                intent.setType("image/*");
//                intent.setAction(Intent.ACTION_GET_CONTENT);

                /// deprecated method for start result based intent
//                startActivityForResult(intent, 100);

                /// new method for start result based intent
//                activityResultLauncher.launch(intent);

//            });
        }


        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        shakeDetector = new ShakeDetector();

        shakeDetector.setOnShakeListener(() -> {

            makePhoneCall();
        });

                    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(
                    shakeDetector,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(shakeDetector);
        }
    }

    private void makePhoneCall() {

        String phoneNumber = "0769134406"; // 🔥 change this

        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            makePhoneCall();
        }
    }

    //    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
//            new ActivityResultContracts.StartActivityForResult(), result -> {
//                if (result.getResultCode() == Activity.RESULT_OK) {
//                    assert result.getData() != null;
//                    Uri uri = result.getData().getData();
//                    Log.i("ImageURI", uri.toString());
//
//                    Glide.with(MainActivity.this)
//                            .load(uri)
//                            .circleCrop()
//                            .into(sideNavHeaderBinding.headerProfilePic);
//
//                    String imageId = UUID.randomUUID().toString();
//                    StorageReference imageReferance = firebaseStorage.getReference("profile-images").child(imageId);
//                    imageReferance.putFile(uri)
//                            .addOnSuccessListener(task -> {
//                                imageReferance.getDownloadUrl()
//                                        .addOnSuccessListener(imageUri->{
//
//                                            firestore.collection("users")
//                                                    .document(firebaseAuth.getCurrentUser().getUid())
//                                                    .update("profilePicUrl", imageId)
//                                                    .addOnSuccessListener(aVoid->{
//                                                        Toast.makeText(MainActivity.this, "Profile image changed!", Toast.LENGTH_SHORT).show();
//                                                    });
//                                        });
//
//                            });
//                }
//            }
//    );

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int itemId = menuItem.getItemId();

        Menu navMenu = navigationView.getMenu();
        Menu bottomNavMenu = bottomNavigationView.getMenu();

        for (int i = 0; i < navMenu.size(); i++) {
            navMenu.getItem(i).setChecked(false);
        }
        for (int i = 0; i < bottomNavMenu.size(); i++) {
            bottomNavMenu.getItem(i).setChecked(false);
        }

        if (itemId == R.id.side_nav_home || itemId == R.id.bottom_nav_home) {

            loadFragment(new HomeFragment());
            navigationView.setCheckedItem(R.id.side_nav_home);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_home).setChecked(true);

        } else if (itemId == R.id.side_nav_pets || itemId == R.id.bottom_nav_pets) {
            if (firebaseAuth.getCurrentUser() == null) {
                Intent intent = new Intent(MainActivity.this, SignInActivity.class);
                startActivity(intent);
                finish();
            }
            loadFragment(new PetsFragment());
            navigationView.setCheckedItem(R.id.side_nav_pets);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_pets).setChecked(true);

        } else if (itemId == R.id.side_nav_store || itemId == R.id.bottom_nav_store) {

            loadFragment(new StoreFragment());
            navigationView.setCheckedItem(R.id.side_nav_store);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_store).setChecked(true);

        } else if (itemId == R.id.side_nav_booking || itemId == R.id.bottom_nav_booking) {

            loadFragment(new BookingFragment());
            navigationView.setCheckedItem(R.id.side_nav_booking);

        } else if (itemId == R.id.side_nav_cart || itemId == R.id.bottom_nav_cart) {

            loadFragment(new CartFragment());
            navigationView.setCheckedItem(R.id.side_nav_cart);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_cart).setChecked(true);

        } else if (itemId == R.id.side_nav_pets) {

            loadFragment(new PetsFragment());
            navigationView.setCheckedItem(R.id.side_nav_pets);

        } else if (itemId == R.id.side_nav_settings) {

            loadFragment(new SettingFragment());
            navigationView.setCheckedItem(R.id.side_nav_settings);

        } else if (itemId == R.id.side_nav_login) {
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            startActivity(intent);
        } else if (itemId == R.id.side_nav_logout) {
            firebaseAuth.signOut();
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            startActivity(intent);
            finish();
        }

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }

        return true;
    }


    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}