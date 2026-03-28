package me.nipun.primevetclinic.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;
import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.databinding.FragmentCheckoutBinding;
import me.nipun.primevetclinic.listener.FirestoreCallback;
import me.nipun.primevetclinic.model.CartItem;
import me.nipun.primevetclinic.model.Order;
import me.nipun.primevetclinic.model.ProductStore;
import me.nipun.primevetclinic.model.User;

public class CheckoutFragment extends Fragment {

    private FragmentCheckoutBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;
    private double total;
    private boolean paymentActive;
    private FirebaseFirestore firestore;

    private String username;
    private String useremail;
    private String usermobile;
    private String useraddress;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

                            username = user.getName();
                            useremail = user.getEmail();
                            usermobile = user.getMobile();
                            useraddress = user.getAddress();

                            binding.shippingDetailsName.setText(username);
                            binding.shippingDetailsEmail.setText(useremail);
                            binding.shippingDetailsContact.setText(usermobile);
                            binding.shippingDetailsAddress.setText(useraddress);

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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);


        binding.shippingLayoutBtn.setOnClickListener(v -> {

            if (binding.shippingLayoutBody.getVisibility() == View.GONE) {
                binding.shippingLayoutBody.setVisibility(View.VISIBLE);
                binding.shippingLayoutBtn.setRotation(180f);
            } else {
                binding.shippingLayoutBody.setVisibility(View.GONE);
                binding.shippingLayoutBtn.setRotation(0f);
            }
        });

//        binding.billingLayoutBtn.setOnClickListener(v -> {
//            if (binding.billingLayoutBody.getVisibility() == View.GONE) {
//                binding.billingLayoutBody.setVisibility(View.VISIBLE);
//                binding.billingLayoutBtn.setRotation(180f);
//            } else {
//                binding.billingLayoutBody.setVisibility(View.GONE);
//                binding.billingLayoutBtn.setRotation(0f);
//            }
//        });


//        binding.shippingDetailsCheckBilling.setOnCheckedChangeListener((buttonView, isChecked) -> {
//            if (isChecked) {
//                binding.billingLayout.setVisibility(View.GONE);
//            } else {
//                binding.billingLayout.setVisibility(View.VISIBLE);
//                binding.billingLayoutBody.setVisibility(View.VISIBLE);
//            }
//        });


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);



        double shippingCost = 400;

        getCartItems(cartItems -> {

            ArrayList<String> productIds = new ArrayList<>();
            cartItems.forEach(cartItem -> {
                productIds.add(cartItem.getProductId());
            });


            getProductsByIds(productIds, data -> {

                double subTotal = 0;

                for (CartItem cartItem : cartItems) {
                    ProductStore product = data.get(cartItem.getProductId());
                    if (product != null) {
                        subTotal += product.getPrice() * cartItem.getQuantity();
                    }
                }

                total = subTotal + shippingCost;
                binding.checkoutSubtotal.setText(String.format(Locale.US, "LKR %,.2f", subTotal));
                binding.checkoutShipping.setText(String.format(Locale.US, "LKR %,.2f", shippingCost));
                binding.checkoutTotal.setText(String.format(Locale.US, "LKR %,.2f", total));
                paymentActive = true;
            });

        });


        binding.checkoutBtnProceed.setOnClickListener(v -> {
            
            
            
            
        String uname = binding.shippingDetailsName.getText().toString();
        String uemail = binding.shippingDetailsEmail.getText().toString();
        String ucontact = binding.shippingDetailsContact.getText().toString();
        String uaddress = binding.shippingDetailsAddress.getText().toString();


            if (uname.isEmpty()) {
                binding.shippingDetailsName.setError("Name is required");
                binding.shippingDetailsName.requestFocus();
                return;
            }

            if (uemail.isEmpty()) {
                binding.shippingDetailsEmail.setError("Email is required");
                binding.shippingDetailsEmail.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(uemail).matches()) {
                binding.shippingDetailsEmail.setError("Enter valid email");
                binding.shippingDetailsEmail.requestFocus();
                return;
            }

            if (ucontact.isEmpty()) {
                binding.shippingDetailsContact.setError("Mobile is required");
                binding.shippingDetailsContact.requestFocus();
                return;
            }

            if (ucontact.length() != 10) {
                binding.shippingDetailsContact.setError("Mobile number must be 10 digits");
                binding.shippingDetailsContact.requestFocus();
                return;
            }

            if (uaddress.isEmpty()) {
                binding.shippingDetailsAddress.setError("Address is required");
                binding.shippingDetailsAddress.requestFocus();
                return;
            }



            if (paymentActive) {
                InitRequest req = new InitRequest();
                req.setSandBox(true);

                req.setMerchantId("1222770");
                req.setMerchantSecret("MjYyMjUxMjk5MzI4MzIwNzY2ODc5NzAxMjQzNzA2NzE0Nzc3NTE=");
                req.setCurrency("LKR");
                req.setAmount(total);
                req.setOrderId(String.valueOf(System.currentTimeMillis()));

                req.setItemsDescription("");

                req.getCustomer().setFirstName(binding.shippingDetailsName.getText().toString());
                req.getCustomer().setLastName(binding.shippingDetailsName.getText().toString());
                req.getCustomer().setEmail(binding.shippingDetailsEmail.getText().toString());
                req.getCustomer().setPhone(binding.shippingDetailsContact.getText().toString());
                req.getCustomer().getAddress().setAddress(binding.shippingDetailsAddress.getText().toString());
                req.getCustomer().getAddress().setCity("No");
                req.getCustomer().getAddress().setCountry("Sri Lanka");

                //req.setNotifyUrl("https://eshop.requestcatcher.com/");

                Intent intent = new Intent(getActivity(), PHMainActivity.class);
                intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

                payhereLauncher.launch(intent);
            }

        });


    }


    private void getCartItems(FirestoreCallback<List<CartItem>> callback) {
        String uid = firebaseAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).collection("cart").get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot qds) {
                if (!qds.isEmpty()) {
                    List<CartItem> cartItems = qds.toObjects(CartItem.class);
                    callback.onCallback(cartItems);
                }
            }
        });
    }

    private void getProductsByIds(List<String> productIds, FirestoreCallback<Map<String, ProductStore>> callback) {

        Map<String, ProductStore> products = new HashMap<>();

        if (productIds == null || productIds.isEmpty()) {
            callback.onCallback(products);
            return;
        }

        db.collection("products").whereIn("productId", productIds).get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot qds) {

                qds.getDocuments().forEach(ds -> {
                    ProductStore product = ds.toObject(ProductStore.class);
                    if (product != null) {
                        products.put(product.getProductId(), product);
                    }
                });

                callback.onCallback(products);
            }
        });

    }

    private final ActivityResultLauncher<Intent> payhereLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
            Intent data = result.getData();
            if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

                if (response != null && response.isSuccess()) {

                    StatusResponse statusResponse = response.getData();


                    // Save order to firestore
                    saveOrder(statusResponse);


                    Log.i("PAYHERE", "Payment Success!");

                } else {
                    Log.e("PAYHERE", response.getData().getMessage());
                }

            }
        } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
            Log.e("PAYHERE", "Payment Canceled!");
        }

    });

    private void saveOrder(StatusResponse statusResponse) {
        getCartItems(cartItems -> {

            String uid = firebaseAuth.getCurrentUser().getUid();

            Order order = new Order();
            order.setOrderId(String.valueOf(System.currentTimeMillis()));
            order.setUserId(uid);
            order.setTotalAmount(total);
            order.setStatus("PAID");
            order.setOrderDate(Timestamp.now());


            String shipping_name = binding.shippingDetailsName.getText().toString();
            String shipping_email = binding.shippingDetailsEmail.getText().toString();
            String shipping_contact = binding.shippingDetailsContact.getText().toString();
            String shipping_address = binding.shippingDetailsAddress.getText().toString();

            Order.Address shippingAddress = Order.Address.builder().name(shipping_name).email(shipping_email).contact(shipping_contact).address(shipping_address).build();
            order.setShippingAddress(shippingAddress);


            ArrayList<String> productIds = new ArrayList<>();
            cartItems.forEach(cartItem -> {
                productIds.add(cartItem.getProductId());
            });

            List<Order.OrderItem> orderItems = new ArrayList<>();

            getProductsByIds(productIds, data -> {

                for (CartItem cartItem : cartItems) {
                    ProductStore product = data.get(cartItem.getProductId());

                    if (product != null) {

                        List<Order.OrderItem.Attribute> attributes = new ArrayList<>();


                        Order.OrderItem orderItem = Order.OrderItem.builder().productId(cartItem.getProductId()).unitPrice(product.getPrice()).quantity(cartItem.getQuantity()).attributes(attributes).build();
                        orderItems.add(orderItem);


                        ///  Add order items to Oder object
                        order.setOrderItems(orderItems);

                    }
                }
                db.collection("orders").document().set(order).addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Order Saved!", Toast.LENGTH_SHORT).show();

                    // Clear cart
                    db.collection("users").document(uid).collection("cart")
                            .get()
                            .addOnSuccessListener(qds -> {
                                qds.getDocuments().forEach(ds -> {
                                    ds.getReference().delete();
                                });
                            });


                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new HomeFragment())
                            .commit();

                });

            });


        });
    }
}