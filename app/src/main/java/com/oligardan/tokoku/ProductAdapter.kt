package com.oligardan.tokoku

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.oligardan.tokoku.databinding.CardProductBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class ProductAdapter(val products: ArrayList<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {
        val binding = CardProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        val product = products[position]

        //load gambar dari URL
        Picasso.get().load(product.image_url).into(holder.binding.imgProduct)

        with(holder.binding) {
            txtName.text = product.name
            txtCategory.text = product.category
            txtPrice.text = product.price.toString()
            txtStock.text = "Stok: ${product.stock}"

            //jika stok habis, tombol dimatikan
            btnBuy.isEnabled = product.stock > 0
            btnBuy.text = if (product.stock > 0) "Beli" else "Habis"
        }

        holder.binding.cardProduct.setOnClickListener {
            val intent = Intent(holder.itemView.context, ProductDetailActivity::class.java)
            intent.putExtra(Config.KEY_PRODUCT, products[holder.adapterPosition])
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.btnBuy.setOnClickListener {
            val q = Volley.newRequestQueue(holder.itemView.context)
            val url = Config.BASE_URL + "buy_product.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST,
                url,
                {
                    Log.d("cekparams", it)
                    val obj = JSONObject(it)
                    val p = holder.adapterPosition

                    if (obj.getString("result") == "SUCCESS") {
                        //kurangi stok di list lalu refresh card tersebut
                        products[p].stock--
                        notifyItemChanged(p)
                        Toast.makeText(
                            holder.itemView.context,
                            "Berhasil membeli ${products[p].name}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            holder.itemView.context,
                            obj.getString("message"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                {
                    Log.d("cekparams", it.message.toString())
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["id"] = products[holder.adapterPosition].id.toString()
                    return params
                }
            }
            q.add(stringRequest)
        }
    }

    override fun getItemCount(): Int {
        return products.size
    }

    class ProductViewHolder(val binding: CardProductBinding) :
        RecyclerView.ViewHolder(binding.root)
}