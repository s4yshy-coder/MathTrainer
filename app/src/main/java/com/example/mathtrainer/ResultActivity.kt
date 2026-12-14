
package com.example.mathtrainer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ResultActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val tvResultHeader = findViewById<TextView>(R.id.tvResultHeader)
        val tvResultTitle = findViewById<TextView>(R.id.tvResultTitle)

        val tvTotalQuestionsLabel =
            findViewById<TextView>(R.id.tvTotalQuestionsLabel)
        val tvCorrectAnswersLabel =
            findViewById<TextView>(R.id.tvCorrectAnswersLabel)
        val tvWrongAnswersLabel =
            findViewById<TextView>(R.id.tvWrongAnswersLabel)

        val tvTotalQuestions = findViewById<TextView>(R.id.tvTotalQuestions)
        val tvCorrectAnswers = findViewById<TextView>(R.id.tvCorrectAnswers)
        val tvWrongAnswers = findViewById<TextView>(R.id.tvWrongAnswers)

        val btnReturnMenu = findViewById<Button>(R.id.btnReturnMenu)

        val gameMode = intent.getStringExtra("gameMode") ?: "practice"

        if (gameMode == "endless") {

            tvResultHeader.text = "БЕСКОНЕЧНЫЙ РЕЖИМ"
            tvResultTitle.text = "Игра окончена!"

            tvTotalQuestionsLabel.text = "Заработанные очки"
            tvCorrectAnswersLabel.text = "Время игры"

            val score = intent.getIntExtra("score", 0)
            val duration = intent.getLongExtra("duration", 0L)

            val minutes = duration / 60000
            val seconds = (duration % 60000) / 1000

            tvTotalQuestions.text = "$score"
            tvCorrectAnswers.text = String.format(
                "%02d:%02d",
                minutes,
                seconds
            )

            tvWrongAnswersLabel.visibility = View.GONE
            tvWrongAnswers.visibility = View.GONE

            // Сохраняем результат в Firestore
            saveEndlessResult(score)

            btnReturnMenu.text = "Вернуться к таблице лидеров"

            btnReturnMenu.setOnClickListener {
                val leaderboardIntent = Intent(
                    this,
                    EndlessLeaderboardActivity::class.java
                )

                leaderboardIntent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                startActivity(leaderboardIntent)
                finish()
            }

        } else {

            val total = intent.getIntExtra("totalQuestions", 0)
            val correct = intent.getIntExtra("correctAnswers", 0)
            val wrong = intent.getIntExtra("wrongAnswers", 0)

            tvTotalQuestions.text = total.toString()
            tvCorrectAnswers.text = correct.toString()
            tvWrongAnswers.text = wrong.toString()

            btnReturnMenu.text = "Вернуться в меню"

            btnReturnMenu.setOnClickListener {
                val menuIntent = Intent(this, MainActivity::class.java)

                menuIntent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                startActivity(menuIntent)
                finish()
            }
        }
    }

    private fun saveEndlessResult(score: Int) {

        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(
                this,
                "Войди в аккаунт, чтобы сохранить результат",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val userId = user.uid
        val documentRef = db.collection("leaderboard").document(userId)

        val playerName = user.displayName
            ?: user.email?.substringBefore("@")
            ?: "Игрок"

        val playerEmail = user.email ?: ""

        db.runTransaction { transaction ->

            val snapshot = transaction.get(documentRef)

            val oldBestScore =
                snapshot.getLong("bestScore") ?: 0L

            val newBestScore = maxOf(
                oldBestScore,
                score.toLong()
            )

            val playerData = hashMapOf(
                "uid" to userId,
                "name" to playerName,
                "email" to playerEmail,
                "bestScore" to newBestScore,
                "lastScore" to score.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            transaction.set(
                documentRef,
                playerData,
                SetOptions.merge()
            )
        }.addOnSuccessListener {

            Toast.makeText(
                this,
                "Результат сохранён!",
                Toast.LENGTH_SHORT
            ).show()

        }.addOnFailureListener { exception ->

            Toast.makeText(
                this,
                "Ошибка сохранения: ${exception.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
