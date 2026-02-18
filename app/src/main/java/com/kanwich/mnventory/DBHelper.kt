package com.kanwich.mnventory

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "Inventory.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "price REAL," +
                "quantity INTEGER)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS products")
        onCreate(db)
    }

    fun addProduct(name: String, price: Double, qty: Int): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("price", price)
            put("quantity", qty)
        }
        return db.insert("products", null, values)
    }

    fun getAllProducts(): Cursor {
        // Alias 'id' as '_id' for compatibility with CursorAdapter
        return readableDatabase.rawQuery("SELECT id AS _id, name, price, quantity FROM products", null)
    }

    fun updateProduct(id: Int, name: String, price: Double, qty: Int): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("price", price)
            put("quantity", qty)
        }
        return db.update("products", values, "id=?", arrayOf(id.toString()))
    }

    fun deleteProduct(id: Int): Int {
        return writableDatabase.delete("products", "id=?", arrayOf(id.toString()))
    }
}