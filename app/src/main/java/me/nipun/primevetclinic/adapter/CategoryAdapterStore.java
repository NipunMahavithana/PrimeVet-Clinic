package me.nipun.primevetclinic.adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.fragment.ProductDetailsFragment;
import me.nipun.primevetclinic.model.CategoryStore;
import me.nipun.primevetclinic.model.ProductStore;

public class CategoryAdapterStore extends RecyclerView.Adapter<CategoryAdapterStore.ViewHolder> {

    private Context context;
    private List<CategoryStore> categoryList;

    public CategoryAdapterStore(Context context, List<CategoryStore> categoryList) {
        this.context = context;
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_store, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        CategoryStore category = categoryList.get(position);
        holder.txtCategoryName.setText(category.getCategoryName());

        // 🔥 Load products for this category
        loadProducts(holder.recyclerProducts, category.getCategoryId());
    }

    @Override
    public int getItemCount() { return categoryList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategoryName;
        RecyclerView recyclerProducts;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
            recyclerProducts = itemView.findViewById(R.id.recyclerProducts);
        }
    }

    // 🔥 METHOD NAME IMPORTANT
    private void loadProducts(RecyclerView recyclerView, String categoryId) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("products")
                .whereEqualTo("categoryId", categoryId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    List<ProductStore> productList = queryDocumentSnapshots.toObjects(ProductStore.class);

                    ProductAdapterStore adapter = new ProductAdapterStore(context, productList, product -> {
                        // 🔥 SAME STYLE AS YOUR CODE
                        Bundle bundle = new Bundle();
                        bundle.putString("productId", product.getProductId());
                        bundle.putString("categoryId", product.getCategoryId());

                        ProductDetailsFragment fragment = new ProductDetailsFragment();
                        fragment.setArguments(bundle);

                        ((FragmentActivity) context).getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragment_container, fragment)
                                .addToBackStack(null)
                                .commit();
                    });


                    recyclerView.setLayoutManager(
                            new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));

                    recyclerView.setAdapter(adapter);
                });
    }
}
