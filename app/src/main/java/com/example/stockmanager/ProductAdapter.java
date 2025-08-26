package com.example.stockmanager;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.stockmanager.models.Product;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onStockManagementClick(Product product);
    }

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName;
        TextView tvProductCategory;
        TextView tvProductQuantity;
        TextView tvProductPrice;
        ImageView ivProductImage;
        View lowStockIndicator;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews(itemView);
        }

        private void initViews(View itemView) {
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategory = itemView.findViewById(R.id.tvProductCategory);
            tvProductQuantity = itemView.findViewById(R.id.tvProductQuantity);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            lowStockIndicator = itemView.findViewById(R.id.lowStockIndicator);
        }

        public void bind(Product product, OnProductClickListener listener) {
            tvProductName.setText(product.getName());
            tvProductCategory.setText(product.getCategory());
            tvProductQuantity.setText(String.valueOf(product.getQuantity()));
            tvProductPrice.setText(String.format("%.2f€", product.getPrice()));

            // Afficher l'indicateur de stock faible si nécessaire
            if (product.getQuantity() <= 5) {
                lowStockIndicator.setVisibility(View.VISIBLE);
            } else {
                lowStockIndicator.setVisibility(View.GONE);
            }

            // Gérer l'image du produit
            if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
                // TODO: Charger l'image depuis le chemin
                // Glide.with(itemView.getContext()).load(product.getImagePath()).into(ivProductImage);
            } else {
                ivProductImage.setImageResource(R.drawable.image_placeholder_background);
            }

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });

            // Si vous avez un bouton de gestion du stock
            // btnStockManagement.setOnClickListener(v -> {
            //     if (listener != null) {
            //         listener.onStockManagementClick(product);
            //     }
            // });
        }
    }
}