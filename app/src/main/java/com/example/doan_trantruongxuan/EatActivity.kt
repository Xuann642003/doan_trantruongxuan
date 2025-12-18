package com.example.doan_trantruongxuan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import Eat
class EatActivity : AppCompatActivity() {

    private lateinit var eatContainer: LinearLayout
    private val eats = mutableListOf<Eat>()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_three)

        eatContainer = findViewById(R.id.noteContainer)
        val btnAdd = findViewById<FloatingActionButton>(R.id.btnAddNote)

        loadEats()
        updateUI()

        btnAdd.setOnClickListener {
            showEatDialog()
        }
    }

    // ===================== DIALOG THÊM / SỬA =====================
    private fun showEatDialog(eat: Eat? = null) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_add_eat, null)

        val txtDate = dialogView.findViewById<TextView>(R.id.txtDate)
        val txtTime = dialogView.findViewById<TextView>(R.id.txtTime)
        val edtFoodName = dialogView.findViewById<EditText>(R.id.edtFoodName)
        val edtLocation = dialogView.findViewById<EditText>(R.id.edtLocation)
        val btnSave = dialogView.findViewById<ImageButton>(R.id.btnSave)
        val btnDelete = dialogView.findViewById<ImageButton>(R.id.btnDelete)
        val imgClose = dialogView.findViewById<ImageView>(R.id.imgClose)

        val calendar = Calendar.getInstance()
        val df = SimpleDateFormat("dd/MM/yyyy", Locale("vi"))
        val tf = SimpleDateFormat("HH:mm", Locale("vi"))

        // Nếu là THÊM
        if (eat == null) {
            txtDate.text = df.format(calendar.time)
            txtTime.text = tf.format(calendar.time)
            btnDelete.visibility = View.GONE
        }
        // Nếu là SỬA
        else {
            txtDate.text = eat.date
            txtTime.text = eat.time
            edtFoodName.setText(eat.foodName)
            edtLocation.setText(eat.location)
            btnDelete.visibility = View.VISIBLE
        }

        val dialog = AlertDialog.Builder(this, R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        // ===== LƯU =====
        btnSave.setOnClickListener {
            val foodName = edtFoodName.text.toString().trim()
            val location = edtLocation.text.toString().trim()

            if (foodName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên món ăn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (eat == null) {
                val newEat = Eat(
                    txtDate.text.toString(),
                    txtTime.text.toString(),
                    foodName,
                    location
                )
                eats.add(newEat)
            } else {
                eat.foodName = foodName
                eat.location = location
            }

            saveEats()
            updateUI()
            dialog.dismiss()
        }

        // ===== XÓA =====
        btnDelete.setOnClickListener {
            eats.remove(eat)
            saveEats()
            updateUI()
            dialog.dismiss()
        }

        imgClose.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    // ===================== HIỂN THỊ ITEM =====================
    private fun addEatToLayout(eat: Eat) {
        val view = LayoutInflater.from(this)
            .inflate(R.layout.item_eat, eatContainer, false)

        // FoodName
        view.findViewById<TextView>(R.id.txtFoodName).text = eat.foodName ?: "Chưa có tên"

        // Location
        view.findViewById<TextView>(R.id.txtLocation).text =
            if (eat.location.isNullOrEmpty()) "Chưa có địa điểm" else eat.location

        // DateTime
        val dateText = eat.date ?: ""
        val timeText = eat.time ?: ""
        view.findViewById<TextView>(R.id.txtDateTime).text = "$dateText • $timeText"

        view.setOnClickListener {
            showEatDialog(eat)
        }

        eatContainer.addView(view)
    }

    // ===================== LƯU / LOAD =====================
    private fun saveEats() {
        val json = gson.toJson(eats)
        getSharedPreferences("MyEats", MODE_PRIVATE)
            .edit()
            .putString("eat_data", json)
            .apply()
    }

    private fun loadEats() {
        val json = getSharedPreferences("MyEats", MODE_PRIVATE)
            .getString("eat_data", null)

        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<Eat>>() {}.type
            val loadedEats: List<Eat> = gson.fromJson(json, type)

            eats.clear()
            // Gán giá trị mặc định nếu null
            loadedEats.forEach { e ->
                if (e.foodName == null) e.foodName = ""
                if (e.location == null) e.location = ""
                if (e.date == null) e.date = ""
                if (e.time == null) e.time = ""
                eats.add(e)
            }
        }
    }

    private fun updateUI() {
        eatContainer.removeAllViews()
        eats.forEach { addEatToLayout(it) }
    }
}
