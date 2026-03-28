package me.nipun.primevetclinic.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.adapter.CategoryAdapterStore;
import me.nipun.primevetclinic.model.CategoryStore;

public class StoreFragment extends Fragment {

    private RecyclerView recyclerCategories;
    private FirebaseFirestore db;
    private List<CategoryStore> categoryList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_store, container, false);

        recyclerCategories = view.findViewById(R.id.recyclerCategories);
        db = FirebaseFirestore.getInstance();

        setupRecyclerView();
        loadCategories(); // 🔥 IMPORTANT METHOD

        return view;
    }

    // 🔥 METHOD NAME
    private void setupRecyclerView() {
        recyclerCategories.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    // 🔥 METHOD NAME
    private void loadCategories() {

        db.collection("categories")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    categoryList = queryDocumentSnapshots.toObjects(CategoryStore.class);

                    CategoryAdapterStore adapter = new CategoryAdapterStore(getContext(), categoryList);
                    recyclerCategories.setAdapter(adapter);
                });
    }
}