package com.morteza.goldapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.morteza.goldapp.databinding.RecyclerMainItemBinding
import com.morteza.goldapp.remote.dataModel.ContentModel
import java.text.DecimalFormat

class RecyclerMainAdapter(
    private var allData: ArrayList<ContentModel>
) : RecyclerView.Adapter<RecyclerMainAdapter.MainViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainViewHolder {

        return MainViewHolder(
            RecyclerMainItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    }

    fun updateData(newDataList: ArrayList<ContentModel>) {
        allData = newDataList
        notifyDataSetChanged() // به آداپتر می‌گه که داده‌ها تغییر کرده
    }


    override fun getItemCount(): Int = allData.size

    override fun onBindViewHolder(holder: MainViewHolder, position: Int) {
        holder.setData(allData[position])
    }

    inner class MainViewHolder(
        private val binding: RecyclerMainItemBinding
    ) : ViewHolder(binding.root) {



        fun setData(data: ContentModel) {
            val formatter = DecimalFormat("#,###")
            binding.txtLabel.text = data.label
            binding.txtPrice.text = formatter.format(data.price / 10)
        }


    }
    }