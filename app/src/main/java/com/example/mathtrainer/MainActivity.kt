
package com.example.mathtrainer

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)
        val btnPractice = findViewById<Button>(R.id.btnPractice)
        val btnEndless = findViewById<Button>(R.id.btnEndless)

        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        btnPractice.setOnClickListener {
            val intent = Intent(this, PracticeSettingsActivity::class.java)
            startActivity(intent)
        }

        btnEndless.setOnClickListener {
            val intent = Intent(this, EndlessLeaderboardActivity::class.java)
            startActivity(intent)
        }
    }
}
