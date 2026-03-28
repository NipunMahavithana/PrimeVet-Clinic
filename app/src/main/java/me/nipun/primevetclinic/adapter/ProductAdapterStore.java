package me.nipun.primevetclinic.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.model.ProductStore;

public class ProductAdapterStore extends RecyclerView.Adapter<ProductAdapterStore.ViewHolder> {

    private Context context;
    private List<ProductStore> productList;
    private OnProductClickListener listener;

    public ProductAdapterStore(Context context, List<ProductStore> productList,OnProductClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_store, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ProductStore product = productList.get(position);

        holder.txtTitle.setText(product.getTitle());
        holder.txtPrice.setText("Rs. " + product.getPrice());

        // Load first image
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            Glide.with(context)
                    .load(product.getImages().get(0))
                    .into(holder.imgProduct);
        }

        holder.itemView.setOnClickListener(v -> {
            listener.onProductClick(product);
        });
    }

    @Override
    public int getItemCount() { return productList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtTitle, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtPrice = itemView.findViewById(R.id.txtPrice);
        }
    }

    public interface OnProductClickListener {
        void onProductClick(ProductStore product);
    }
}
