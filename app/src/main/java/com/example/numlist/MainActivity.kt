package com.example.numlist

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var editTextLimit: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var textViewNoResult: TextView
    private lateinit var numberAdapter: NumberAdapter

    // Khai báo nhóm các RadioButton
    private lateinit var radioButtons: List<RadioButton>

    // Biến lưu loại số hiện tại (default là Số lẻ)
    private var currentNumberType = R.id.radioOdd

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Ánh xạ View
        editTextLimit = findViewById(R.id.editTextLimit)
        recyclerView = findViewById(R.id.recyclerViewNumbers)
        textViewNoResult = findViewById(R.id.textViewNoResult)

        // Ánh xạ 6 RadioButton (thay vì RadioGroup)
        radioButtons = listOf(
            findViewById(R.id.radioOdd),
            findViewById(R.id.radioPrime),
            findViewById(R.id.radioPerfect),
            findViewById(R.id.radioEven),
            findViewById(R.id.radioSquare),
            findViewById(R.id.radioFibonacci)
        )

        // 2. Thiết lập RecyclerView
        numberAdapter = NumberAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = numberAdapter

        // 3. Lắng nghe sự kiện
        setupListeners()

        // 4. Chạy lần đầu với giá trị mặc định (100 và Số lẻ)
        updateList()
    }

    private fun setupListeners() {
        // Lắng nghe thay đổi trên EditText
        editTextLimit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Lắng nghe sự kiện Click cho các RadioButton (Nhóm thủ công)
        radioButtons.forEach { radioButton ->
            radioButton.setOnClickListener {
                // 1. Vô hiệu hóa (uncheck) tất cả các RadioButton khác
                radioButtons.forEach { otherButton ->
                    if (otherButton.id != radioButton.id) {
                        otherButton.isChecked = false
                    }
                }

                // 2. Cập nhật loại số hiện tại và chạy lại logic
                currentNumberType = radioButton.id
                updateList()
            }
        }
    }

    /**
     * Hàm chính để tạo danh sách và cập nhật UI.
     */
    private fun updateList() {
        val limitText = editTextLimit.text.toString()
        val limit = limitText.toIntOrNull() ?: 0

        if (limit <= 0) {
            numberAdapter.updateData(emptyList())
            textViewNoResult.visibility = View.VISIBLE
            textViewNoResult.text = "Vui lòng nhập số nguyên dương lớn hơn 0"
            recyclerView.visibility = View.GONE
            return
        }

        // 1. Tạo danh sách số thỏa mãn
        val resultList = mutableListOf<Int>()
        for (i in 1 until limit) {
            if (isNumberType(i, currentNumberType)) {
                resultList.add(i)
            }
        }

        // 2. Cập nhật giao diện
        if (resultList.isEmpty()) {
            numberAdapter.updateData(emptyList())
            textViewNoResult.visibility = View.VISIBLE
            textViewNoResult.text = "Không có số nào thỏa mãn"
            recyclerView.visibility = View.GONE
        } else {
            numberAdapter.updateData(resultList)
            textViewNoResult.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    /**
     * Hàm kiểm tra loại số (Core Logic)
     */
    private fun isNumberType(number: Int, checkedId: Int): Boolean {
        return when (checkedId) {
            R.id.radioOdd -> number % 2 != 0
            R.id.radioEven -> number % 2 == 0
            R.id.radioPrime -> isPrime(number)
            R.id.radioPerfect -> isPerfect(number)
            R.id.radioSquare -> isSquare(number)
            R.id.radioFibonacci -> isFibonacci(number)
            else -> false
        }
    }

    // --- Các hàm kiểm tra loại số ---

    private fun isPrime(n: Int): Boolean {
        if (n <= 1) return false
        if (n <= 3) return true
        if (n % 2 == 0 || n % 3 == 0) return false
        var i = 5
        while (i * i <= n) {
            if (n % i == 0 || n % (i + 2) == 0) return false
            i += 6
        }
        return true
    }

    private fun isPerfect(n: Int): Boolean {
        if (n <= 1) return false
        var sum = 1
        var i = 2
        while (i * i <= n) {
            if (n % i == 0) {
                sum += i
                if (i * i != n) {
                    sum += n / i
                }
            }
            i++
        }
        return sum == n
    }

    private fun isSquare(n: Int): Boolean {
        if (n < 0) return false
        val root = sqrt(n.toDouble()).toLong()
        return root * root == n.toLong()
    }

    private fun isFibonacci(n: Int): Boolean {
        if (n <= 0) return false
        val nL = n.toLong()
        return isSquare(5 * n * n + 4) || isSquare(5 * n * n - 4)
    }

    private fun isSquare(n: Long): Boolean {
        if (n < 0) return false
        val root = sqrt(n.toDouble()).toLong()
        return root * root == n
    }
}