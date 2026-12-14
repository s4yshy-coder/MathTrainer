package com.example.mathtrainer
import android.widget.ImageButton
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random
import android.content.Intent
import android.os.CountDownTimer

class GameActivity : AppCompatActivity() {

    private lateinit var tvProgress: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var llProgressDots: LinearLayout
    private lateinit var btnNext: Button
    private lateinit var answerButtons: List<Button>

    private var difficulty = "easy"
    private var operationMode = "add_sub"
    private var questionCount = 5

    // Режим игры
    private var gameMode = "practice"

    // Элементы бесконечного режима
    private lateinit var llEndlessInfo: LinearLayout
    private lateinit var tvEndlessLives: TextView
    private lateinit var tvEndlessTimer: TextView
    private lateinit var tvEndlessScore: TextView

    // Параметры бесконечной игры
    private var lives = 3
    private var score = 0
    private var timeLeft = 30
    private var gameFinished = false

    private var countDownTimer: CountDownTimer? = null
    private var sessionStartTime = 0L

    private var currentQuestion = 0
    private var correctAnswer = 0.0
    private var answered = false

    private val results = mutableListOf<Boolean>()

    private val dotViews = mutableListOf<View>()

    private val correctColor = Color.rgb(39, 174, 96)
    private val wrongColor = Color.rgb(231, 76, 60)
    private val neutralColor = Color.rgb(210, 214, 225)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameMode = intent.getStringExtra("gameMode") ?: "practice"

        difficulty = intent.getStringExtra("difficulty") ?: "easy"
        operationMode = intent.getStringExtra("operationMode") ?: "add_sub"
        questionCount = intent.getIntExtra("questionCount", 5)

        tvProgress = findViewById(R.id.tvProgress)
        tvQuestion = findViewById(R.id.tvQuestion)
        tvFeedback = findViewById(R.id.tvFeedback)
        llProgressDots = findViewById(R.id.llProgressDots)
        btnNext = findViewById(R.id.btnNext)

        llEndlessInfo = findViewById(R.id.llEndlessInfo)
        tvEndlessLives = findViewById(R.id.tvEndlessLives)
        tvEndlessTimer = findViewById(R.id.tvEndlessTimer)
        tvEndlessScore = findViewById(R.id.tvEndlessScore)

        answerButtons = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )

        if (gameMode == "endless") {
            // Показываем панель бесконечного режима
            llEndlessInfo.visibility = View.VISIBLE

            // Скрываем элементы обычной тренировки
            tvProgress.visibility = View.GONE
            llProgressDots.visibility = View.GONE
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.GONE

            // Начальные значения
            lives = 3
            score = 0
            timeLeft = 30
            gameFinished = false
            sessionStartTime = System.currentTimeMillis()

            tvEndlessLives.text = "❤️ ❤️ ❤️"
            updateEndlessLives()

            tvEndlessTimer.text = "30 сек."
            tvEndlessScore.text = "Очки: 0"

            difficulty = listOf("easy", "medium", "hard").random()
            operationMode = "all"

            showQuestion()
        } else {
            llEndlessInfo.visibility = View.GONE
            createProgressDots()
            showQuestion()
        }
        val btnExitGame = findViewById<ImageButton>(R.id.btnExitGame)

        btnExitGame.setOnClickListener {
            countDownTimer?.cancel()
            finish()
        }

        btnNext.setOnClickListener {
            if (currentQuestion < questionCount - 1) {
                currentQuestion++
                showQuestion()
            } else {
                val correctCount = results.count { it }
                val wrongCount = results.count { !it }

                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("totalQuestions", questionCount)
                    putExtra("correctAnswers", correctCount)
                    putExtra("wrongAnswers", wrongCount)
                }

                startActivity(intent)
                countDownTimer?.cancel()
                finish()

            }

        }

    }

    private fun getNumberRange(): IntRange {
        return when (difficulty) {
            "easy" -> 1..10
            "medium" -> 1..50
            "hard" -> 1..100
            else -> 1..10
        }
    }

    private fun getOperations(): List<String> {
        return when (operationMode) {
            "add_sub" -> listOf("+", "-")
            "mul_div" -> listOf("*", "/")
            "all" -> listOf("+", "-", "*", "/")
            else -> listOf("+", "-")
        }
    }


    private fun generateQuestion() {
        val range = when (difficulty) {
            "easy" -> 1..10
            "medium" -> 1..99
            "hard" -> 1..999
            else -> 1..10
        }

        val operations = getOperations()
        val numbersCount = when (difficulty) {
            "easy" -> 2
            "medium" -> 3
            "hard" -> 4
            else -> 2
        }

        var expression = ""
        var answer = 0.0
        var generated = false

        // Пытаемся создать подходящий пример
        repeat(200) {
            if (generated) return@repeat

            val numbers = MutableList(numbersCount) {
                Random.nextInt(range.first, range.last + 1)
            }

            val selectedOperations = MutableList(numbersCount - 1) {
                operations.random()
            }

            var result = numbers[0].toDouble()
            var example = numbers[0].toString()
            var valid = true

            for (i in selectedOperations.indices) {
                val nextNumber = numbers[i + 1].toDouble()

                when (selectedOperations[i]) {
                    "+" -> result += nextNumber
                    "-" -> result -= nextNumber
                    "*" -> result *= nextNumber

                    "/" -> {
                        if (nextNumber == 0.0) {
                            valid = false
                            break
                        }

                        result /= nextNumber

                        // Округляем результат деления до двух знаков
                        result = kotlin.math.round(result * 100) / 100
                    }
                }

                val symbol = when (selectedOperations[i]) {
                    "*" -> "×"
                    "/" -> "÷"
                    else -> selectedOperations[i]
                }

                example = "($example $symbol ${numbers[i + 1]})"

                if (!result.isFinite() || kotlin.math.abs(result) > 999) {
                    valid = false
                    break
                }
            }

            if (valid) {
                answer = result
                expression = "$example = ?"
                generated = true
            }
        }

        // Запасной пример, если случайная генерация не удалась
        if (!generated) {
            answer = 8.0
            expression = "5 + 3 = ?"
        }

        correctAnswer = answer
        tvQuestion.text = expression
    }



    private fun generateAnswers(): List<Double> {
        val answers = mutableSetOf(correctAnswer)

        val isDecimal = correctAnswer % 1.0 != 0.0

        while (answers.size < 4) {
            val offset = if (isDecimal) {
                Random.nextInt(1, 10) / 10.0
            } else {
                Random.nextInt(1, 11).toDouble()
            }

            val candidate = if (Random.nextBoolean()) {
                correctAnswer + offset
            } else {
                correctAnswer - offset
            }

            if (kotlin.math.abs(candidate) <= 999) {
                answers.add(
                    kotlin.math.round(candidate * 100) / 100
                )
            }
        }

        return answers.shuffled()
    }

    private fun formatNumber(number: Double): String {
        val rounded = kotlin.math.round(number * 100) / 100

        if (rounded % 1.0 == 0.0) {
            return rounded.toLong().toString()
        }

        return String.format(
            java.util.Locale("ru", "RU"),
            "%.2f",
            rounded
        ).trimEnd('0').trimEnd(',')
    }


    private fun showQuestion() {
        answered = false

        if (gameMode == "endless") {
            difficulty = listOf("easy", "medium", "hard").random()
            operationMode = "all"
            tvFeedback.visibility = View.VISIBLE
        }

        tvProgress.text = "Вопрос ${currentQuestion + 1} из $questionCount"
        tvFeedback.text = ""
        btnNext.visibility = View.GONE

        generateQuestion()

        val answers = generateAnswers()

        answerButtons.forEachIndexed { index, button ->
            button.text = formatNumber(answers[index])
            button.isEnabled = true

// Убираем системную тонировку фона кнопки
            button.backgroundTintList = null

            button.background = createButtonBackground(Color.WHITE)
            button.setTextColor(Color.rgb(38, 58, 112))

            button.setOnClickListener {
                checkAnswer(button, answers[index])
            }
        }

        // Запускаем таймер для каждого нового примера
        if (gameMode == "endless") {
            startEndlessTimer()
        }
    }

    private fun checkAnswer(button: Button, selectedAnswer: Double) {
        if (answered || gameFinished) return

        answered = true

        val isCorrect = kotlin.math.abs(selectedAnswer - correctAnswer) < 0.001

        // Отдельная обработка бесконечного режима
        if (gameMode == "endless") {
            countDownTimer?.cancel()

            if (isCorrect) {
                score++
                tvEndlessScore.text = "Очки: $score"

                tvFeedback.text = "Правильно!"
                tvFeedback.setTextColor(correctColor)

                button.background = createPracticeAnswerBackground(true)
                button.setTextColor(Color.rgb(38, 58, 112))

            } else {
                lives--
                updateEndlessLives()

                tvFeedback.text =
                    "Неправильно. Правильный ответ: ${formatNumber(correctAnswer)}"
                tvFeedback.setTextColor(wrongColor)

                button.background = createPracticeAnswerBackground(false)
                button.setTextColor(Color.rgb(38, 58, 112))

                // Подсвечиваем правильный вариант
                answerButtons.forEach { answerButton ->
                    val answerText = answerButton.text.toString()
                        .replace(',', '.')
                        .toDoubleOrNull()

                    if (answerText != null &&
                        kotlin.math.abs(answerText - correctAnswer) < 0.001
                    ) {
                        answerButton.background = createPracticeAnswerBackground(true)
                        answerButton.setTextColor(Color.rgb(38, 58, 112))
                    }
                }
            }

            answerButtons.forEach {
                it.isEnabled = false
            }

            if (lives <= 0) {
                finishEndlessGame()
                return
            }

            showNextEndlessQuestion()
            return
        }

        // Обычная тренировка — прежняя логика
        results.add(isCorrect)

        if (isCorrect) {
            tvFeedback.text = "Правильно!"
            tvFeedback.setTextColor(correctColor)
            button.background = createPracticeAnswerBackground(true)
            button.setTextColor(Color.rgb(38, 58, 112))
        }else {
            tvFeedback.text =
                "Неправильно. Правильный ответ: ${formatNumber(correctAnswer)}"
            tvFeedback.setTextColor(wrongColor)

            button.background = createPracticeAnswerBackground(false)
            button.setTextColor(Color.rgb(38, 58, 112))

            answerButtons.forEach { answerButton ->
                val answerText = answerButton.text.toString()
                    .replace(',', '.')
                    .toDoubleOrNull()

                if (answerText != null &&
                    kotlin.math.abs(answerText - correctAnswer) < 0.001
                ) {
                    answerButton.background = createPracticeAnswerBackground(true)
                    answerButton.setTextColor(Color.rgb(38, 58, 112))
                }
            }
        }

        answerButtons.forEach {
            it.isEnabled = false
        }

        dotViews[currentQuestion].background =
            createDotBackground(if (isCorrect) correctColor else wrongColor)

        btnNext.text = if (currentQuestion == questionCount - 1) {
            "Завершить тренировку"
        } else {
            "Следующий пример"
        }

        btnNext.visibility = View.VISIBLE
    }

    private fun createProgressDots() {
        llProgressDots.removeAllViews()
        dotViews.clear()

        repeat(questionCount) {
            val dot = View(this)

            val size = (14 * resources.displayMetrics.density).toInt()

            val params = LinearLayout.LayoutParams(size, size)
            params.marginStart = 5
            params.marginEnd = 5

            dot.background = createDotBackground(neutralColor)

            llProgressDots.addView(dot, params)
            dotViews.add(dot)
        }
    }

    private fun createDotBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
    }

    private fun createButtonBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = 20 * resources.displayMetrics.density
            setStroke(
                (1 * resources.displayMetrics.density).toInt(),
                Color.rgb(225, 229, 240)
            )
        }
    }

    private fun createPracticeAnswerBackground(isCorrect: Boolean): GradientDrawable {
        val fillColor = if (isCorrect) {
            Color.rgb(229, 244, 233)
        } else {
            Color.rgb(249, 232, 232)
        }

        val strokeColor = if (isCorrect) {
            Color.rgb(85, 169, 107)
        } else {
            Color.rgb(214, 107, 107)
        }

        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = 20 * resources.displayMetrics.density
            setStroke(
                (2 * resources.displayMetrics.density).toInt(),
                strokeColor
            )
        }
    }

    private fun updateEndlessLives() {
        tvEndlessLives.text = when (lives) {
            3 -> "❤️ ❤️ ❤️"
            2 -> "❤️ ❤️ 🤍"
            1 -> "❤️ 🤍 🤍"
            else -> "🤍 🤍 🤍"
        }
    }

    private fun startEndlessTimer() {
        countDownTimer?.cancel()

        timeLeft = 30
        tvEndlessTimer.text = "30 сек."

        countDownTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = (millisUntilFinished / 1000).toInt()
                tvEndlessTimer.text = "$timeLeft сек."
            }

            override fun onFinish() {
                if (gameFinished || answered) return

                answered = true
                lives--
                updateEndlessLives()

                answerButtons.forEach {
                    it.isEnabled = false
                }

                tvFeedback.visibility = View.VISIBLE
                tvFeedback.text =
                    "Время вышло! Правильный ответ: ${formatNumber(correctAnswer)}"
                tvFeedback.setTextColor(wrongColor)

                if (lives <= 0) {
                    finishEndlessGame()
                    return
                }

                showNextEndlessQuestion()
            }
        }.start()
    }

    private fun showNextEndlessQuestion() {
        countDownTimer?.cancel()

        answerButtons.forEach {
            it.isEnabled = false
        }

        tvFeedback.visibility = View.VISIBLE

        tvFeedback.postDelayed({
            if (!gameFinished) {
                difficulty = listOf("easy", "medium", "hard").random()
                showQuestion()
            }
        }, 1200)
    }
    private fun finishEndlessGame() {
        if (gameFinished) return

        gameFinished = true
        countDownTimer?.cancel()

        val duration = System.currentTimeMillis() - sessionStartTime

        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("gameMode", "endless")
            putExtra("score", score)
            putExtra("duration", duration)
        }

        startActivity(intent)
        finish()
    }
    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }
}
