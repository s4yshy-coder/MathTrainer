
package com.example.mathtrainer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity

class PracticeSettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_practice_settings)

        val rgDifficulty = findViewById<RadioGroup>(R.id.rgDifficulty)
        val rgOperations = findViewById<RadioGroup>(R.id.rgOperations)
        val rgQuestionCount = findViewById<RadioGroup>(R.id.rgQuestionCount)

        val btnStart = findViewById<Button>(R.id.btnStartPractice)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnStart.setOnClickListener {

            // Получаем выбранную сложность
            val difficulty = when (rgDifficulty.checkedRadioButtonId) {
                R.id.rbEasy -> "easy"
                R.id.rbMedium -> "medium"
                R.id.rbHard -> "hard"
                else -> "easy"
            }

            // Получаем выбранные операции
            val operationMode = when (rgOperations.checkedRadioButtonId) {
                R.id.rbAdditionSubtraction -> "add_sub"
                R.id.rbMultiplicationDivision -> "mul_div"
                R.id.rbAllOperations -> "all"
                else -> "add_sub"
            }

            // Получаем количество примеров
            val questionCount = when (rgQuestionCount.checkedRadioButtonId) {
                R.id.rbCount5 -> 5
                R.id.rbCount10 -> 10
                R.id.rbCount15 -> 15
                else -> 5
            }

            // Передаём настройки игровому экрану
            val intent = Intent(this, GameActivity::class.java).apply {
                putExtra("difficulty", difficulty)
                putExtra("operationMode", operationMode)
                putExtra("questionCount", questionCount)
            }

            startActivity(intent)
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
