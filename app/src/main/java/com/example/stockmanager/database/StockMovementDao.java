package com.example.stockmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.stockmanager.models.StockMovement;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class StockMovementDao {
    private DatabaseHelper dbHelper;

    public StockMovementDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public long insertStockMovement(StockMovement movement) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_PRODUCT_ID, movement.getProductId());
        values.put(DatabaseHelper.COLUMN_TYPE, movement.getType().toString());
        values.put(DatabaseHelper.COLUMN_MOVEMENT_QUANTITY, movement.getQuantity());
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, movement.getDescription());
        values.put(DatabaseHelper.COLUMN_CREATED_AT, movement.getCreatedAt().getTime());

        long id = db.insert(DatabaseHelper.TABLE_STOCK_MOVEMENTS, null, values);
        db.close();
        return id;
    }

    public List<StockMovement> getMovementsByProductId(long productId) {
        List<StockMovement> movements = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_STOCK_MOVEMENTS, null,
                DatabaseHelper.COLUMN_PRODUCT_ID + " = ?", new String[]{String.valueOf(productId)},
                null, null, DatabaseHelper.COLUMN_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                StockMovement movement = cursorToStockMovement(cursor);
                movements.add(movement);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return movements;
    }

    private StockMovement cursorToStockMovement(Cursor cursor) {
        StockMovement movement = new StockMovement();
        movement.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        movement.setProductId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_ID)));

        String typeString = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE));
        movement.setType(StockMovement.MovementType.valueOf(typeString));

        movement.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MOVEMENT_QUANTITY)));
        movement.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)));
        movement.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_AT))));

        return movement;
    }
}
