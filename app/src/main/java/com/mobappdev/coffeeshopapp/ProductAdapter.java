package com.mobappdev.coffeeshopapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class ProductAdapter extends BaseAdapter {

    public interface OnBuyClickListener {
        void onBuyClick(Product product);
    }

    private final Context context;
    private final ArrayList<Product> products;
    private final OnBuyClickListener listener;

    public ProductAdapter(Context context, ArrayList<Product> products, OnBuyClickListener listener) {
        this.context = context;
        this.products = products;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return products.size();
    }

    @Override
    public Object getItem(int position) {
        return products.get(position);
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        }

        final Product product = products.get(position);

        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvStock = convertView.findViewById(R.id.tvStock);
        TextView tvPrice = convertView.findViewById(R.id.tvPrice);
        Button btnBuy = convertView.findViewById(R.id.btnBuy);

        tvName.setText(product.getName());
        tvStock.setText("Stock: " + product.getStock());
        tvPrice.setText(String.format(Locale.US, "Price: $%.2f", product.getPrice()));

        btnBuy.setEnabled(product.getStock() > 0);
        btnBuy.setText(product.getStock() > 0 ? "Buy" : "Sold Out");

        btnBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onBuyClick(product);
            }
        });

        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (product.getStock() > 0) {
                    listener.onBuyClick(product);
                }
            }
        });

        return convertView;
    }
}
