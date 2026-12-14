
package com.example.mathtrainer
import com.google.firebase.firestore.ListenerRegistration
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class EndlessLeaderboardActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var leaderboardListener: ListenerRegistration? = null
    private lateinit var leaderboard: LinearLayout
    private lateinit var emptyText: TextView
    private lateinit var lastResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_endless_leaderboard)

        leaderboard = findViewById(R.id.llLeaderboard)
        emptyText = findViewById(R.id.tvEmptyLeaderboard)
        lastResult = findViewById(R.id.tvLastResult)

        val btnStartEndless = findViewById<Button>(R.id.btnStartEndless)
        val btnBackToModes = findViewById<Button>(R.id.btnBackToModes)

        btnBackToModes.setOnClickListener {
            finish()
        }

        btnStartEndless.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("gameMode", "endless")
            startActivity(intent)
        }
    }

    // Обновляем таблицу при каждом возвращении на экран
    override fun onResume() {
        super.onResume()
        loadLeaderboard()
    }


    private fun loadLeaderboard() {

        leaderboardListener?.remove()

        val currentUserId = auth.currentUser?.uid

        emptyText.text = "Загрузка таблицы..."
        lastResult.text = "Твой последний результат: 0 очков"

        leaderboardListener = db.collection("leaderboard")
            .orderBy("bestScore", Query.Direction.DESCENDING)
            .addSnapshotListener { documents, error ->

                if (error != null) {
                    if (leaderboard.childCount == 0) {
                        emptyText.text = "Не удалось загрузить таблицу"
                        emptyText.visibility = TextView.VISIBLE
                        leaderboard.addView(emptyText)
                    }

                    return@addSnapshotListener
                }

                if (documents == null) return@addSnapshotListener


                leaderboard.removeAllViews()

                if (documents.isEmpty) {
                    emptyText.text = "Пока нет участников. Стань первым!"
                    emptyText.visibility = TextView.VISIBLE
                    leaderboard.addView(emptyText)
                    return@addSnapshotListener
                }

                emptyText.visibility = TextView.GONE

                var place = 1

                for (document in documents) {

                    val name = document.getString("name") ?: "Игрок"
                    val email = document.getString("email") ?: ""
                    val score = document.getLong("bestScore") ?: 0L
                    val lastScore = document.getLong("lastScore") ?: 0L

                    val isCurrentUser = document.id == currentUserId

                    val rowColor = when {
                        isCurrentUser -> Color.rgb(220, 232, 255)
                        place == 1 -> Color.rgb(255, 243, 205)
                        place == 2 -> Color.rgb(232, 237, 243)
                        place == 3 -> Color.rgb(251, 229, 214)
                        else -> Color.WHITE
                    }

                    val medal = when (place) {
                        1 -> "🥇 "
                        2 -> "🥈 "
                        3 -> "🥉 "
                        else -> ""
                    }

                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(12, 16, 12, 16)

                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(rowColor)

                            val radius = 50f

                            cornerRadii = when {
                                documents.size() == 1 -> floatArrayOf(
                                    radius, radius, radius, radius,
                                    radius, radius, radius, radius
                                )

                                place == 1 -> floatArrayOf(
                                    radius, radius, radius, radius,
                                    0f, 0f, 0f, 0f
                                )

                                place == documents.size() -> floatArrayOf(
                                    0f, 0f, 0f, 0f,
                                    radius, radius, radius, radius
                                )

                                else -> floatArrayOf(
                                    0f, 0f, 0f, 0f,
                                    0f, 0f, 0f, 0f
                                )
                            }
                        }

                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            topMargin = if (place == 1) 6 else 3
                            bottomMargin = 3
                            leftMargin = 6
                            rightMargin = 6
                        }
                    }

                    val playerInfo = TextView(this).apply {
                        text = "$medal$place. $name\n$email"
                        textSize = 14f
                        setTextColor(Color.rgb(38, 58, 112))

                        if (isCurrentUser || place <= 3) {
                            setTypeface(null, Typeface.BOLD)
                        }

                        layoutParams = LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                    }

                    val playerScore = TextView(this).apply {
                        text = "$score очков"
                        textSize = 16f
                        setTextColor(Color.rgb(38, 58, 112))

                        if (isCurrentUser || place <= 3) {
                            setTypeface(null, Typeface.BOLD)
                        }
                    }

                    row.addView(playerInfo)
                    row.addView(playerScore)
                    leaderboard.addView(row)

                    if (isCurrentUser) {
                        lastResult.text =
                            "Твой последний результат: $lastScore очков"
                    }

                    place++
                }
            }
    }

    override fun onPause() {
        super.onPause()
        leaderboardListener?.remove()
        leaderboardListener = null
    }

}
