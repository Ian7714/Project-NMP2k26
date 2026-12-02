package com.oligardan.tokoku

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.oligardan.tokoku.databinding.ActivityProductDetailBinding
import com.squareup.picasso.Picasso

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding
    private var product: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        product = IntentCompat.getParcelableExtra(
            intent,
            Config.KEY_PRODUCT,
            Product::class.java
        )

        product?.let {
            binding.collapsingToolbar.title = it.name
            Picasso.get().load(it.image_url).into(binding.imgProduct)
            binding.txtName.text = it.name
            binding.txtPrice.text = it.price.toString()
            binding.txtCategory.text = it.category
            binding.txtStock.text = "Stok: ${it.stock}"
            binding.txtDescription.text = it.description
        }

        binding.btnShare.setOnClickListener {
            shareProduct()
        }
    }

    fun shareProduct() {
        product?.let {
            val sendIntent: Intent = Intent()
            sendIntent.action = Intent.ACTION_SEND
            sendIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Lihat ${it.name} di TokoKu, hanya ${it.price}!"
            )
            sendIntent.type = "text/plain"
            val shareIntent = Intent.createChooser(sendIntent, "Bagikan produk")
            startActivity(shareIntent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.itemShare -> shareProduct()
            R.id.itemCart ->
                Snackbar.make(
                    binding.root,
                    "Fitur keranjang akan hadir di versi berikutnya",
                    Snackbar.LENGTH_SHORT
                ).show()
            android.R.id.home -> finish()
        }
        return true
    }
}