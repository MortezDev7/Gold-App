package com.morteza.goldapp

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.morteza.goldapp.databinding.ActivityMainBinding
import com.morteza.goldapp.remote.dataModel.ContentModel
import com.morteza.goldapp.remote.dataModel.DateModel
import com.morteza.goldapp.remote.dataModel.GoldModel
import com.morteza.goldapp.remote.golds.GoldApiRepository
import com.morteza.goldapp.remote.golds.GoldRequest
import com.morteza.goldapp.remote.time.TimeApiRepository
import com.morteza.goldapp.remote.time.TimeRequest

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val goldPrice = ArrayList<ContentModel>()
    private val currencyPrice = ArrayList<ContentModel>()
    private var isShowingGold = true
    private var isTimeLoaded = false
    private var isPriceLoaded = false

    private var backPressedTime: Long = 0
    private val exitToastDuration: Long = 4000

    private lateinit var recyclerAdapter: RecyclerMainAdapter
    private val refreshHandler = Handler(Looper.getMainLooper())
    private val refreshTimeoutRunnable = Runnable {
        binding.swipeRefreshLayout.isRefreshing = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadData()
    }
    override fun onBackPressed() {
        if (System.currentTimeMillis() - backPressedTime < exitToastDuration) {
            super.onBackPressed()
        } else {
            Toast.makeText(
                this,
                "برای خروج، دوباره دکمه برگشت را بزنید.",
                Toast.LENGTH_SHORT
            ).show()
            backPressedTime = System.currentTimeMillis()
        }
    }

    private fun setupUI() {
        setupRecyclerView()
        setupSwipeRefresh()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        recyclerAdapter = RecyclerMainAdapter(goldPrice)
        binding.recyclerView.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        binding.recyclerView.adapter = recyclerAdapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadData()
        }
        binding.swipeRefreshLayout.setColorSchemeColors(
            "#E7C376".toColorInt(),
            "#787879".toColorInt()
        )
    }

    private fun setupClickListeners() {
        binding.viewText.setOnClickListener {
            binding.txtArz.setTextColor("#E7C376".toColorInt())
            binding.txtTala.setTextColor("#787879".toColorInt())
            isShowingGold = false
            updateRecyclerView(currencyPrice)
        }

        binding.viewText1.setOnClickListener {
            binding.txtArz.setTextColor("#787879".toColorInt())
            binding.txtTala.setTextColor("#E7C376".toColorInt())
            isShowingGold = true
            updateRecyclerView(goldPrice)
        }
    }

    private fun loadData() {
        if (isNetworkConnected()) {
            isTimeLoaded = false
            isPriceLoaded = false

            refreshHandler.postDelayed(refreshTimeoutRunnable, 4000)

            getTime()
            getPrice()
        } else {
            Toast.makeText(this, "لطفاً اتصال اینترنت خود را بررسی کنید.", Toast.LENGTH_LONG).show()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun getTime() {
        TimeApiRepository.instance.getTime(
            object : TimeRequest {
                override fun onSuccess(data: DateModel) {
                    val date = data.date
                    val text = "${date.l_value} ${date.j_value} ${date.F_value} ${date.Y_value}"
                    binding.txtTime.text = text
                    isTimeLoaded = true
                    stopRefreshingIfBothComplete()
                }

                override fun onNotSuccess(message: String) {
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                    isTimeLoaded = true
                    stopRefreshingIfBothComplete()
                }

                override fun onError(error: String) {
                    Toast.makeText(this@MainActivity, error, Toast.LENGTH_SHORT).show()
                    isTimeLoaded = true
                    stopRefreshingIfBothComplete()
                }
            }
        )
    }

    private fun getPrice() {
        GoldApiRepository.instance.getGolds(
            object : GoldRequest {
                override fun onSuccess(data: GoldModel) {
                    goldPrice.clear()
                    currencyPrice.clear()
                    goldPrice.addAll(data.data.golds)
                    currencyPrice.addAll(data.data.currencies)

                    if (isShowingGold) {
                        updateRecyclerView(goldPrice)
                    } else {
                        updateRecyclerView(currencyPrice)
                    }

                    isPriceLoaded = true
                    stopRefreshingIfBothComplete()
                }

                override fun onNotSuccess(message: String) {
                    Toast.makeText(this@MainActivity, "خطا در دریافت قیمت‌ها", Toast.LENGTH_SHORT).show()
                    isPriceLoaded = true
                    stopRefreshingIfBothComplete()
                }

                override fun onError(error: String) {
                    Toast.makeText(this@MainActivity, "خطای شبکه: $error", Toast.LENGTH_SHORT).show()
                    isPriceLoaded = true
                    stopRefreshingIfBothComplete()
                }
            }
        )
    }

    private fun stopRefreshingIfBothComplete() {
        if (isTimeLoaded && isPriceLoaded) {
            refreshHandler.removeCallbacks(refreshTimeoutRunnable)
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun updateRecyclerView(data: ArrayList<ContentModel>) {
        recyclerAdapter.updateData(data)
    }

    private fun isNetworkConnected(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)}
    }