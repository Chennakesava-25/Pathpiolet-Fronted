package com.simats.pathpiolet.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.pathpiolet.MainActivity
import com.simats.pathpiolet.R
import com.simats.pathpiolet.databinding.ActivityHistoryBinding
import com.simats.pathpiolet.databinding.ItemActivityHistoryBinding

class ActivityHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivityHistoryBinding

    private lateinit var adapter: ActivityHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.root.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupRecyclerView()
        setupTabs()
    }

    private fun setupRecyclerView() {
        adapter = ActivityHistoryAdapter()
        binding.rvActivityHistory.layoutManager = LinearLayoutManager(this)
        binding.rvActivityHistory.adapter = adapter
        adapter.onDeleteClick = { item ->
            val userId = com.simats.pathpiolet.utils.SessionManager(this).getUserId()
            if (userId != -1) {
                com.simats.pathpiolet.api.RetrofitClient.instance.deleteActivityItem(item.type, item.item_id)
                    .enqueue(object : retrofit2.Callback<com.simats.pathpiolet.api.AuthResponse> {
                        override fun onResponse(call: retrofit2.Call<com.simats.pathpiolet.api.AuthResponse>, response: retrofit2.Response<com.simats.pathpiolet.api.AuthResponse>) {
                            if (response.isSuccessful) {
                                fetchActivity()
                                android.widget.Toast.makeText(this@ActivityHistoryActivity, "Item deleted", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<com.simats.pathpiolet.api.AuthResponse>, t: Throwable) {
                            android.widget.Toast.makeText(this@ActivityHistoryActivity, "Delete failed", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    })
            }
        }

        adapter.onItemClick = { item: HistoryItem ->
            if (item.type == "College" && item.college_id != null) {
                com.simats.pathpiolet.api.RetrofitClient.instance.getCollegeById(item.college_id)
                    .enqueue(object : retrofit2.Callback<com.simats.pathpiolet.data.College> {
                        override fun onResponse(call: retrofit2.Call<com.simats.pathpiolet.data.College>, response: retrofit2.Response<com.simats.pathpiolet.data.College>) {
                            if (response.isSuccessful) {
                                val college = response.body()
                                val intent = android.content.Intent(this@ActivityHistoryActivity, CollegeDetailsActivity::class.java)
                                intent.putExtra("college_data", college)
                                startActivity(intent)
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<com.simats.pathpiolet.data.College>, t: Throwable) {
                            android.widget.Toast.makeText(this@ActivityHistoryActivity, "Failed to load college", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    })
            } else if (item.type == "Calendar") {
                val intent = android.content.Intent(this@ActivityHistoryActivity, MainActivity::class.java)
                intent.putExtra("navigate_to", "calendar")
                intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        }
        
        fetchActivity()
    }

    private fun fetchActivity() {
        val userId = com.simats.pathpiolet.utils.SessionManager(this).getUserId()
        if (userId == -1) return

        com.simats.pathpiolet.api.RetrofitClient.instance.getActivityHistory(userId)
            .enqueue(object : retrofit2.Callback<List<com.simats.pathpiolet.api.ActivityItem>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.pathpiolet.api.ActivityItem>>,
                    response: retrofit2.Response<List<com.simats.pathpiolet.api.ActivityItem>>
                ) {
                    if (response.isSuccessful) {
                        val apiItems = response.body() ?: emptyList()
                        val historyItems = apiItems.map { 
                            HistoryItem(it.item_id, it.college_id, it.title, it.subtitle, it.time, it.type)
                        }
                        adapter.updateList(historyItems)
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.pathpiolet.api.ActivityItem>>, t: Throwable) {
                    android.widget.Toast.makeText(this@ActivityHistoryActivity, "Failed to load activity", android.widget.Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun setupTabs() {
        binding.tabAll.setOnClickListener { 
            updateTabsUI(binding.tabAll)
            fetchActivity() // Re-fetch or filter local list? Let's filter local list for better UX
        }
        binding.tabColleges.setOnClickListener { 
            updateTabsUI(binding.tabColleges)
            // Filtering will be handled in adapter or via a property
            adapter.filterByType("College")
        }
        binding.tabCalendar.setOnClickListener { 
            updateTabsUI(binding.tabCalendar)
            adapter.filterByType("Calendar") 
        }
    }

    private fun updateTabsUI(selectedTab: androidx.cardview.widget.CardView) {
        val tabs = listOf(binding.tabAll, binding.tabColleges, binding.tabCalendar)
        tabs.forEach { tab ->
            if (tab == selectedTab) {
                tab.setCardBackgroundColor(ContextCompat.getColor(this, R.color.purple_700))
                (tab.getChildAt(0) as android.widget.TextView).setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
            } else {
                tab.setCardBackgroundColor(ContextCompat.getColor(this, R.color.app_input_bg))
                (tab.getChildAt(0) as android.widget.TextView).setTextColor(ContextCompat.getColor(this, R.color.app_text_primary))
            }
        }
    }

    data class HistoryItem(val item_id: Int, val college_id: Int?, val title: String, val subtitle: String, val time: String, val type: String)

    class ActivityHistoryAdapter : RecyclerView.Adapter<ActivityHistoryAdapter.ViewHolder>() {
        var onDeleteClick: (HistoryItem) -> Unit = {}
        var onItemClick: (HistoryItem) -> Unit = {}
        private var items: List<HistoryItem> = emptyList()
        private var fullList: List<HistoryItem> = emptyList()

        class ViewHolder(val binding: ItemActivityHistoryBinding) : RecyclerView.ViewHolder(binding.root)

        fun updateList(newList: List<HistoryItem>) {
            fullList = newList
            items = newList
            notifyDataSetChanged()
        }

        fun filterByType(type: String?) {
            items = if (type == null) fullList else fullList.filter { it.type == type }
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemActivityHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvTitle.text = item.title
            
            if (item.type == "College") {
                holder.binding.tvSubtitle.visibility = android.view.View.GONE
            } else {
                holder.binding.tvSubtitle.visibility = android.view.View.VISIBLE
                holder.binding.tvSubtitle.text = item.subtitle
            }
            
            holder.binding.tvTime.text = item.time
            holder.binding.tvTag.text = item.type
            
            // Set icon based on type
            val iconRes = when(item.type) {
                "College" -> android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_menu_myplaces)
                "Calendar" -> android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_menu_today)
                else -> android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_menu_agenda)
            }
            holder.binding.ivIcon.setImageIcon(iconRes)

            holder.binding.btnDelete.setOnClickListener {
                onDeleteClick(item)
            }

            holder.itemView.setOnClickListener {
                onItemClick(item)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
