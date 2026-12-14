package com.mobappdev.coffeeshopapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class AppDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "coffeeshop.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_USERS = "users";
    private static final String TABLE_PRODUCTS = "products";

    public AppDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "stock INTEGER, " +
                "price REAL)");

        seedUsers(db);
        seedProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }

    private void seedUsers(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("name", "Default Customer");
        values.put("email", "customer@mail.com");
        values.put("password", "123456");
        db.insert(TABLE_USERS, null, values);
    }

    private void seedProducts(SQLiteDatabase db) {
        insertProduct(db, "Iced Latte", 12, 4.50);
        insertProduct(db, "Cheese Toast", 8, 3.75);
        insertProduct(db, "Matcha Tea", 10, 5.00);
        insertProduct(db, "Fried Rice", 15, 6.25);
        insertProduct(db, "Mineral Water", 20, 1.50);
        insertProduct(db, "Chocolate Cake", 6, 7.00);
    }

    private void insertProduct(SQLiteDatabase db, String name, int stock, double price) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("stock", stock);
        values.put("price", price);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{"id"}, "email = ?",
                new String[]{email}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean registerUser(String name, String email, String password) {
        if (isEmailExists(email)) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkLogin(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{"id"}, "email = ? AND password = ?",
                new String[]{email, password}, null, null, null);
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{"name"}, "email = ?",
                new String[]{email}, null, null, null);
        String name = "Customer";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, null, null, null, null, "id ASC");
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));
            double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
            products.add(new Product(id, name, stock, price));
        }
        cursor.close();
        return products;
    }

    public boolean updateProductStock(int productId, int newStock) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("stock", newStock);
        int rows = db.update(TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(productId)});
        return rows > 0;
    }
}
