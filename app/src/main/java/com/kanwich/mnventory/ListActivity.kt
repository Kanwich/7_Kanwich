package com.kanwich.mnventory

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cursoradapter.widget.SimpleCursorAdapter

class ListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var listView: ListView
    private lateinit var adapter: SimpleCursorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        dbHelper = DBHelper(this)
        listView = findViewById(R.id.listView)

        displayProducts()

        // Edit on Click
        listView.setOnItemClickListener { _, _, _, id ->
            showUpdateDialog(id.toInt())
        }

        // Delete on Long Click
        listView.setOnItemLongClickListener { _, _, _, id ->
            confirmDelete(id.toInt())
            true
        }
    }

    private fun displayProducts() {
        val cursor = dbHelper.getAllProducts()
        val from = arrayOf("name", "price", "quantity")
        val to = intArrayOf(R.id.tvName, R.id.tvPrice, R.id.tvQty)

        adapter = SimpleCursorAdapter(
            this,
            R.layout.product_item,
            cursor,
            from,
            to,
            0
        )
        
        adapter.viewBinder = SimpleCursorAdapter.ViewBinder { view, cursor, columnIndex ->
            when (view.id) {
                R.id.tvPrice -> {
                    val price = cursor.getDouble(columnIndex)
                    (view as android.widget.TextView).text = "Price: $price"
                    true
                }
                R.id.tvQty -> {
                    val qty = cursor.getInt(columnIndex)
                    (view as android.widget.TextView).text = "Qty: $qty"
                    true
                }
                else -> false
            }
        }
        
        listView.adapter = adapter
    }

    private fun showUpdateDialog(id: Int) {
        val cursor = dbHelper.readableDatabase.rawQuery("SELECT * FROM products WHERE id = ?", arrayOf(id.toString()))
        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"))
            val qty = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"))
            cursor.close()

            val dialogView = LayoutInflater.from(this).inflate(R.layout.activity_main, null)
            val etName = dialogView.findViewById<EditText>(R.id.etName)
            val etPrice = dialogView.findViewById<EditText>(R.id.etPrice)
            val etQty = dialogView.findViewById<EditText>(R.id.etQty)
            val btnAdd = dialogView.findViewById<Button>(R.id.btnAdd)
            val btnView = dialogView.findViewById<Button>(R.id.btnView)
            
            btnAdd.text = "Update"
            btnView.visibility = View.GONE
            etName.setText(name)
            etPrice.setText(price.toString())
            etQty.setText(qty.toString())

            val dialog = AlertDialog.Builder(this)
                .setTitle("Update Product")
                .setView(dialogView)
                .create()

            btnAdd.setOnClickListener {
                val newName = etName.text.toString()
                val newPrice = etPrice.text.toString().toDoubleOrNull() ?: 0.0
                val newQty = etQty.text.toString().toIntOrNull() ?: 0
                
                dbHelper.updateProduct(id, newName, newPrice, newQty)
                displayProducts()
                dialog.dismiss()
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
            }
            dialog.show()
        }
    }

    private fun confirmDelete(id: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete this product?")
            .setPositiveButton("Yes") { _, _ ->
                dbHelper.deleteProduct(id)
                displayProducts()
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }
}