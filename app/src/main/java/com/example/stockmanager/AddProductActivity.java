package com.example.stockmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockmanager.database.ProductDao;
import com.example.stockmanager.models.Product;
public class AddProductActivity extends AppCompatActivity {

        private EditText etProductName;
        private EditText etProductCategory;
        private EditText etProductQuantity;
        private EditText etProductPrice;

        private ImageView ivProductImage;
        private Button btnSaveProduct;
        private Button btnCancel;

        private ProductDao productDao;
        private int productId = -1; // -1 pour nouveau produit, sinon ID du produit à modifier

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_add_product);

            initViews();
            setupListeners();

            // Vérifier si on modifie un produit existant
            Intent intent = getIntent();
            if (intent.hasExtra("product_id")) {
                productId = intent.getIntExtra("product_id", -1);
                loadProduct();
                setTitle("Modifier le produit");
            } else {
                setTitle("Ajouter un produit");
            }
        }

        private void initViews() {
            etProductName = findViewById(R.id.editTextName);
            etProductCategory = findViewById(R.id.editTextCategory);
            etProductQuantity = findViewById(R.id.editTextQuantity);
            etProductPrice = findViewById(R.id.editTextPrice);
            ivProductImage = findViewById(R.id.ivProductImage);
            btnSaveProduct = findViewById(R.id.buttonSave);

            productDao = new ProductDao(this);
        }

        private void setupListeners() {
            btnSaveProduct.setOnClickListener(v -> saveProduct());
            btnCancel.setOnClickListener(v -> finish());

            ivProductImage.setOnClickListener(v -> {
                // TODO: Implémenter la sélection d'image
                Toast.makeText(this, "Sélection d'image à implémenter", Toast.LENGTH_SHORT).show();
            });
        }

        private void loadProduct() {
            if (productId != -1) {
                Product product = productDao.getProductById(productId);
                if (product != null) {
                    etProductName.setText(product.getName());
                    etProductCategory.setText(product.getCategory());
                    etProductQuantity.setText(String.valueOf(product.getQuantity()));
                    etProductPrice.setText(String.valueOf(product.getPrice()));


                    // TODO: Charger l'image si elle existe
                    if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
                        // Charger l'image
                    }
                }
            }
        }

        private void saveProduct() {
            if (!validateInputs()) {
                return;
            }

            String name = etProductName.getText().toString().trim();
            String category = etProductCategory.getText().toString().trim();
            int quantity = Integer.parseInt(etProductQuantity.getText().toString().trim());
            double price = Double.parseDouble(etProductPrice.getText().toString().trim());


            if (productId == -1) {
                // Nouveau produit
                Product product = new Product(name, category, quantity, price, "");
                long result = productDao.insertProduct(product);

                if (result != -1) {
                    Toast.makeText(this, "Produit ajouté avec succès", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Modifier produit existant
                Product product = new Product(name, category, quantity, price, "");
                product.setId(productId);

                productDao.updateProduct(product);

                    Toast.makeText(this, "Produit modifié avec succès", Toast.LENGTH_SHORT).show();
                    finish();

            }
        }

        private boolean validateInputs() {
            String name = etProductName.getText().toString().trim();
            String category = etProductCategory.getText().toString().trim();
            String quantityStr = etProductQuantity.getText().toString().trim();
            String priceStr = etProductPrice.getText().toString().trim();

            if (name.isEmpty()) {
                etProductName.setError("Le nom est requis");
                etProductName.requestFocus();
                return false;
            }

            if (category.isEmpty()) {
                etProductCategory.setError("La catégorie est requise");
                etProductCategory.requestFocus();
                return false;
            }

            if (quantityStr.isEmpty()) {
                etProductQuantity.setError("La quantité est requise");
                etProductQuantity.requestFocus();
                return false;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity < 0) {
                    etProductQuantity.setError("La quantité doit être positive");
                    etProductQuantity.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                etProductQuantity.setError("Quantité invalide");
                etProductQuantity.requestFocus();
                return false;
            }

            if (priceStr.isEmpty()) {
                etProductPrice.setError("Le prix est requis");
                etProductPrice.requestFocus();
                return false;
            }

            try {
                double price = Double.parseDouble(priceStr);
                if (price < 0) {
                    etProductPrice.setError("Le prix doit être positif");
                    etProductPrice.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                etProductPrice.setError("Prix invalide");
                etProductPrice.requestFocus();
                return false;
            }

            return true;
        }
    }

