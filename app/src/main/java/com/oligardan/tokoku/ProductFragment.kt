package com.oligardan.tokoku

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.oligardan.tokoku.databinding.FragmentProductBinding
import org.json.JSONObject

class ProductFragment : Fragment() {
    var products: ArrayList<Product> = ArrayList()
    private lateinit var binding: FragmentProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recProducts.layoutManager = LinearLayoutManager(activity)
        binding.recProducts.setHasFixedSize(true)

        binding.btnFilter.setOnClickListener {
            val intent = Intent(requireContext(), FilterActivity::class.java)
            startActivity(intent)
        }

        binding.layoutSearch.setEndIconOnClickListener {
            loadProducts()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    fun loadProducts() {
        val q = Volley.newRequestQueue(requireContext())
        val url = Config.BASE_URL + "get_products.php"

        var stringRequest = object : StringRequest(
            Request.Method.POST, url,
            {
                Log.d("apiresult", it)

                //convert menjadi JSONObject
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<List<Product>>() {}.type
                    products = Gson().fromJson(data.toString(), sType) as ArrayList<Product>
                    Log.d("apiresult", products.toString())

                    if (products.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "Produk tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                updateList()
            },
            { error ->
                val statusCode = error.networkResponse?.statusCode ?: "No Response"
                val errorName = error.javaClass.simpleName
                Log.e("errorapiresult", "Type: $errorName | Status: $statusCode | Cause: ${error.cause?.message}")

                Toast.makeText(
                    requireContext(),
                    "Gagal terhubung ke server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            //data yang dikirim ke get_products.php
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["q"] = binding.edtSearch.text.toString()
                params["category"] = FilterState.category
                params["sort"] = FilterState.sort
                params["only_stock"] = if (FilterState.onlyStock) "1" else
                    "0"
                return params
            }
        }
        q.add(stringRequest)
    }

    fun updateList() {
        binding.recProducts.adapter = ProductAdapter(products)
    }


    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ProductFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}