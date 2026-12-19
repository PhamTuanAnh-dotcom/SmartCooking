package com.example.smart_cooking.ui.cooking

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.util.Locale

class CookingStepActivity : AppCompatActivity() {

    private var stepsList: List<String> = emptyList()
    private var currentStepIndex = 0
    private var countDownTimer: CountDownTimer? = null
    private var isTimerRunning = false
    private var timerLeftMillis = 180000L // 3 minutes default

    private lateinit var toolbarCookingStep: MaterialToolbar
    private lateinit var tvStepProgress: TextView
    private lateinit var tvStepInstruction: TextView
    private lateinit var tvTimerDisplay: TextView
    private lateinit var btnStartTimer: MaterialButton
    private lateinit var btnResetTimer: MaterialButton
    private lateinit var btnPrevStep: MaterialButton
    private lateinit var btnNextStep: MaterialButton

    // Dựng chế độ nấu: tách công thức thành từng bước, nút chuyển bước và hẹn giờ
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cooking_step)

        toolbarCookingStep = findViewById(R.id.toolbarCookingStep)
        tvStepProgress = findViewById(R.id.tvStepProgress)
        tvStepInstruction = findViewById(R.id.tvStepInstruction)
        tvTimerDisplay = findViewById(R.id.tvTimerDisplay)
        btnStartTimer = findViewById(R.id.btnStartTimer)
        btnResetTimer = findViewById(R.id.btnResetTimer)
        btnPrevStep = findViewById(R.id.btnPrevStep)
        btnNextStep = findViewById(R.id.btnNextStep)

        val recipeId = intent.getIntExtra("RECIPE_ID", -1)

        toolbarCookingStep.setNavigationOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            val db = SmartCookingDatabase.getDatabase(applicationContext)
            val recipe = db.recipeDao().getRecipeById(recipeId)
            if (recipe != null) {
                toolbarCookingStep.title = "Nấu: ${recipe.title}"
                stepsList = recipe.instructions.replace("\\n", "\n").split("\n")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }

                if (stepsList.isEmpty()) {
                    stepsList = listOf("Bước 1: Sơ chế sạch nguyên liệu", "Bước 2: Nấu chín và thưởng thức")
                }

                bindCurrentStep()
            } else {
                finish()
            }
        }

        btnStartTimer.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        btnResetTimer.setOnClickListener {
            resetTimer()
        }

        btnNextStep.setOnClickListener {
            if (currentStepIndex < stepsList.size - 1) {
                currentStepIndex++
                resetTimer()
                bindCurrentStep()
            } else {
                Toast.makeText(this, "🎉 Chúc mừng! Bạn đã hoàn thành món ăn!", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        btnPrevStep.setOnClickListener {
            if (currentStepIndex > 0) {
                currentStepIndex--
                resetTimer()
                bindCurrentStep()
            }
        }
    }

    // Hiện bước nấu hiện tại và tiến độ
    private fun bindCurrentStep() {
        tvStepProgress.text = "Bước ${currentStepIndex + 1} / ${stepsList.size}"
        tvStepInstruction.text = stepsList[currentStepIndex].replace("\\n", "\n")

        btnPrevStep.isEnabled = currentStepIndex > 0
        if (currentStepIndex == stepsList.size - 1) {
            btnNextStep.text = "🎉 Hoàn Thành"
        } else {
            btnNextStep.text = "Bước Tiếp ➡️"
        }
    }

    // Bắt đầu đếm ngược hẹn giờ
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timerLeftMillis, 1000) {
            // Cập nhật thời gian còn lại mỗi giây
            override fun onTick(millisUntilFinished: Long) {
                timerLeftMillis = millisUntilFinished
                updateTimerText()
            }

            // Báo khi hết giờ
            override fun onFinish() {
                isTimerRunning = false
                btnStartTimer.text = "▶️ Bắt Đầu"
                tvTimerDisplay.text = "00:00"
                Toast.makeText(this@CookingStepActivity, "⏰ Đã hết thời gian bước này!", Toast.LENGTH_LONG).show()
            }
        }.start()

        isTimerRunning = true
        btnStartTimer.text = "⏸️ Tạm Dừng"
    }

    // Tạm dừng hẹn giờ
    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        btnStartTimer.text = "▶️ Bắt Đầu"
    }

    // Đặt lại hẹn giờ về thời gian ban đầu
    private fun resetTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        timerLeftMillis = 180000L
        updateTimerText()
        btnStartTimer.text = "▶️ Bắt Đầu"
    }

    // Hiện thời gian còn lại dạng phút:giây
    private fun updateTimerText() {
        val minutes = (timerLeftMillis / 1000) / 60
        val seconds = (timerLeftMillis / 1000) % 60
        tvTimerDisplay.text = String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    // Hủy hẹn giờ khi đóng màn hình
    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
