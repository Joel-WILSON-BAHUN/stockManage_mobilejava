package com.example.stockmanager;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockmanager.R;
import com.example.stockmanager.StockMovementAdapter;
import com.example.stockmanager.database.ProductDao;
import com.example.stockmanager.database.StockMovementDao;
import com.example.stockmanager.models.Product;
import com.example.stockmanager.models.StockMovement;

import java.util.List;

public class StockMovementActivity extends AppCompatActivity {
    private TextView textViewProductName;
    private TextView textViewCurrentStock;
    private TextView textViewStockStatus;
    private RadioGroup radioGroupMovementType;
    private RadioButton radioButtonEntry;
    private RadioButton radioButtonExit;
    private EditText editTextQuantity;
    private EditText editTextDescription;
    private Button buttonUpdateStock;
    private RecyclerView recyclerViewMovements;

    private ProductDao productDao;
    private StockMovementDao stockMovementDao;
    private StockMovementAdapter adapter;
    private Product currentProduct;
    private List<StockMovement> movements;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_movement);

        initViews();
        setupDatabase();
        loadProduct();
        setupRecyclerView();
        setupClickListeners();
        loadMovements();
    }

    private void initViews() {
        textViewProductName = findViewById(R.id.textViewProductName);
        textViewCurrentStock = findViewById(R.id.textViewCurrentStock);
        textViewStockStatus = findViewById(R.id.textViewStockStatus);
        radioGroupMovementType = findViewById(R.id.radioGroupMovementType);
        radioButtonEntry = findViewById(R.id.radioButtonEntry);
        radioButtonExit = findViewById(R.id.radioButtonExit);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonUpdateStock = findViewById(R.id.buttonUpdateStock);
        recyclerViewMovements = findViewById(R.id.recyclerViewMovements);

        setTitle("Gestion du Stock");
    }

    private void setupDatabase() {
        productDao = new ProductDao(this);
        stockMovementDao = new StockMovementDao(this);
    }

    private void loadProduct() {
        long productId = getIntent().getLongExtra("product_id", -1);
        if (productId != -1) {
            currentProduct = productDao.getProductById(productId);
            if (currentProduct != null) {
                updateProductInfo();
            } else {
                Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "ID produit manquant", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateProductInfo() {
        textViewProductName.setText(currentProduct.getName());
        textViewCurrentStock.setText("Stock actuel: " + currentProduct.getQuantity() + " unités");

        if (currentProduct.isLowStock()) {
            textViewStockStatus.setText("Stock faible");
            textViewStockStatus.setBackgroundColor(getColor(R.color.red));
            textViewStockStatus.setTextColor(getColor(R.color.white));
            textViewStockStatus.setVisibility(View.VISIBLE);
        } else {
            textViewStockStatus.setText("Stock OK");
            textViewStockStatus.setBackgroundColor(getColor(R.color.green));
            textViewStockStatus.setTextColor(getColor(R.color.white));
            textViewStockStatus.setVisibility(View.VISIBLE);
        }
    }

    private void setupRecyclerView() {
        recyclerViewMovements.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupClickListeners() {
        buttonUpdateStock.setOnClickListener(v -> updateStock());
    }

    private void loadMovements() {
        movements = stockMovementDao.getMovementsByProductId(currentProduct.getId());
        adapter = new StockMovementAdapter(movements);
        recyclerViewMovements.setAdapter(adapter);
    }

    private void updateStock() {
        String quantityStr = editTextQuantity.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (quantityStr.isEmpty()) {
            editTextQuantity.setError("Quantité requise");
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                editTextQuantity.setError("La quantité doit être positive");
                return;
            }
        } catch (NumberFormatException e) {
            editTextQuantity.setError("Quantité invalide");
            return;
        }

        // Déterminer le type de mouvement
        StockMovement.MovementType movementType = radioButtonEntry.isChecked()
                ? StockMovement.MovementType.ENTRY
                : StockMovement.MovementType.EXIT;

        // Calculer la nouvelle quantité
        int newQuantity;
        if (movementType == StockMovement.MovementType.ENTRY) {
            newQuantity = currentProduct.getQuantity() + quantity;
        } else {
            newQuantity = currentProduct.getQuantity() - quantity;
            if (newQuantity < 0) {
                Toast.makeText(this, "Stock insuffisant", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (description.isEmpty()) {
            description = movementType == StockMovement.MovementType.ENTRY
                    ? "Entrée de stock"
                    : "Sortie de stock";
        }

        // Créer le mouvement
        StockMovement movement = new StockMovement(
                currentProduct.getId(),
                movementType,
                quantity,
                description
        );

        // Sauvegarder le mouvement
        long movementId = stockMovementDao.insertStockMovement(movement);

        if (movementId != -1) {
            // Mettre à jour la quantité du produit
            currentProduct.setQuantity(newQuantity);
            productDao.updateProduct(currentProduct);

            // Recharger les données
            updateProductInfo();
            loadMovements();

            // Réinitialiser le formulaire
            editTextQuantity.setText("");
            editTextDescription.setText("");
            radioButtonEntry.setChecked(true);

            Toast.makeText(this, "Stock mis à jour avec succès", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
        }
    }
}
