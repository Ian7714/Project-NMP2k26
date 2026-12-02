package com.oligardan.tokoku

import android.R
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.oligardan.tokoku.databinding.ActivityFilterBinding

class FilterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFilterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFilterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categories = arrayOf("Semua", "Elektronik", "Fashion", "Makanan", "Olahraga")

        val adapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
        binding.spinnerCategory.setSelection(categories.indexOf(FilterState.category))

        when (FilterState.sort) {
            "termurah" -> binding.radioCheapest.isChecked = true
            "termahal" -> binding.radioExpensive.isChecked = true
            else -> binding.radioNewest.isChecked = true
        }
        binding.checkStock.isChecked = FilterState.onlyStock

        binding.btnApply.setOnClickListener {
            FilterState.category = categories[binding.spinnerCategory.selectedItemPosition]
            FilterState.sort = when {
                binding.radioCheapest.isChecked -> "termurah"
                binding.radioExpensive.isChecked -> "termahal"
                else -> "terbaru"
            }
            FilterState.onlyStock = binding.checkStock.isChecked
            finish()
        }

        binding.btnReset.setOnClickListener {
            FilterState.category = "Semua"
            FilterState.sort = "terbaru"
            FilterState.onlyStock = false
            finish()
        }
    }
}