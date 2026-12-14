package com.mobappdev.coffeeshopapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class MenuActivity extends AppCompatActivity {

    private ListView lvProducts;
    private TextView tvWelcome;
    private AppDatabaseHelper databaseHelper;
    private ArrayList<Product> products;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        databaseHelper = new AppDatabaseHelper(this);

        lvProducts = findViewById(R.id.lvProducts);
        tvWelcome = findViewById(R.id.tvWelcome);

        String name = getIntent().getStringExtra("USER_NAME");
        if (name != null && !name.isEmpty()) {
            tvWelcome.setText("Welcome, " + name);
        }

        products = new ArrayList<>();
        adapter = new ProductAdapter(this, products, new ProductAdapter.OnBuyClickListener() {
            @Override
            public void onBuyClick(Product product) {
                showPurchaseDialog(product);
            }
        });

        lvProducts.setAdapter(adapter);
        loadProducts();
    }

    private void loadProducts() {
        products.clear();
        products.addAll(databaseHelper.getAllProducts());
        adapter.notifyDataSetChanged();
    }

    private void showPurchaseDialog(final Product product) {
        View view = getLayoutInflater().inflate(R.layout.dialog_purchase, null);

        TextView tvDialogName = view.findViewById(R.id.tvDialogName);
        TextView tvDialogStock = view.findViewById(R.id.tvDialogStock);
        TextView tvDialogPrice = view.findViewById(R.id.tvDialogPrice);
        TextView tvTotal = view.findViewById(R.id.tvTotal);
        final EditText etQuantity = view.findViewById(R.id.etQuantity);

        tvDialogName.setText(product.getName());
        tvDialogStock.setText("Available stock: " + product.getStock());
        tvDialogPrice.setText(String.format(Locale.US, "Price per item: $%.2f", product.getPrice()));
        tvTotal.setText("Total: $0.00");

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Purchase Product")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Confirm Purchase", null)
                .create();

        dialog.setOnShowListener(d -> {
            final Button confirmButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            confirmButton.setEnabled(false);

            etQuantity.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    int quantity = parseQuantity(s.toString());
                    double total = quantity * product.getPrice();
                    tvTotal.setText(String.format(Locale.US, "Total: $%.2f", total));
                    confirmButton.setEnabled(quantity >= 1 && quantity <= product.getStock());
                }
            });

            confirmButton.setOnClickListener(v -> {
                int quantity = parseQuantity(etQuantity.getText().toString());

                if (quantity <= 0) {
                    Toast.makeText(MenuActivity.this, "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (quantity > product.getStock()) {
                    Toast.makeText(MenuActivity.this, "Quantity exceeds available stock", Toast.LENGTH_SHORT).show();
                    return;
                }

                int newStock = product.getStock() - quantity;

                if (!databaseHelper.updateProductStock(product.getId(), newStock)) {
                    Toast.makeText(MenuActivity.this, "Failed to update stock", Toast.LENGTH_SHORT).show();
                    return;
                }

                product.setStock(newStock);
                adapter.notifyDataSetChanged();
                loadProducts();
                dialog.dismiss();

                showReceipt(product.getName(), quantity, quantity * product.getPrice(), newStock);
            });
        });

        dialog.show();
    }

    private void showReceipt(String productName, int quantity, double total, int remainingStock) {
        String message = "Product: " + productName + "\n"
                + "Quantity: " + quantity + "\n"
                + String.format(Locale.US, "Total price: $%.2f", total) + "\n"
                + "Remaining stock: " + remainingStock;

        new AlertDialog.Builder(this)
                .setTitle("Purchase Successful")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private int parseQuantity(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
