package com.example.stockmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockmanager.database.ProductDao;
import com.example.stockmanager.models.Product;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private ProductDao productDao;
    private List<Product> allProducts;
    private List<Product> filteredProducts;
    private EditText searchEditText;
    private ChipGroup categoryChipGroup;
    private String selectedCategory = "Tous";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupSearchAndFilter();
        loadProducts();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewProducts);
        searchEditText = findViewById(R.id.editTextSearch);
        categoryChipGroup = findViewById(R.id.chipGroupCategories);

        FloatingActionButton fab = findViewById(R.id.fabAddProduct);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddProductActivity.class);
            startActivity(intent);
        });
        productDao = new ProductDao(this);
        allProducts = new ArrayList<>();
        filteredProducts = new ArrayList<>();
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(filteredProducts, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearchAndFilter() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        allProducts.clear();
        allProducts.addAll(productDao.getAllProducts());

        setupCategoryChips();
        filterProducts();
    }

    private void setupCategoryChips() {
        categoryChipGroup.removeAllViews();

        // Ajouter "Tous" chip
        Chip allChip = new Chip(this);
        allChip.setText("Tous");
        allChip.setCheckable(true);
        allChip.setChecked(true);
        allChip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedCategory = "Tous";
                filterProducts();
            }
        });
        categoryChipGroup.addView(allChip);

        // Ajouter les catégories uniques
        Set<String> categories = new HashSet<>();
        for (Product product : allProducts) {
            categories.add(product.getCategory());
        }

        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCategory = category;
                    filterProducts();
                }
            });
            categoryChipGroup.addView(chip);
        }
    }

    private void filterProducts() {
        filteredProducts.clear();
        String searchQuery = searchEditText.getText().toString().toLowerCase();

        for (Product product : allProducts) {
            boolean matchesSearch = product.getName().toLowerCase().contains(searchQuery) ||
                    product.getCategory().toLowerCase().contains(searchQuery);
            boolean matchesCategory = selectedCategory.equals("Tous") ||
                    product.getCategory().equals(selectedCategory);

            if (matchesSearch && matchesCategory) {
                filteredProducts.add(product);
            }
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sync) {
            syncWithFirebase();
            return true;
        } else if (id == R.id.action_low_stock) {
            showLowStockProducts();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void syncWithFirebase() {
        // TODO: Implémenter la synchronisation Firebase
        Toast.makeText(this, "Synchronisation en cours...", Toast.LENGTH_SHORT).show();
    }

    private void showLowStockProducts() {
        List<Product> lowStockProducts = productDao.getLowStockProducts(5);
        if (lowStockProducts.isEmpty()) {
            Toast.makeText(this, "Aucun produit en stock faible", Toast.LENGTH_SHORT).show();
        } else {
            // Afficher uniquement les produits en stock faible
            filteredProducts.clear();
            filteredProducts.addAll(lowStockProducts);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, lowStockProducts.size() + " produit(s) en stock faible", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onProductClick(Product product) {
        // Navigation vers les détails du produit
        Intent intent = new Intent(this, AddProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onStockManagementClick(Product product) {
        Intent intent = new Intent(this, com.stockmanager.activities.StockMovementActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts(); // Recharger les produits quand on revient à l'activité
    }
}
