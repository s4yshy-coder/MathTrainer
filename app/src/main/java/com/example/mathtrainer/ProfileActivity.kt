package com.example.mathtrainer

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var tvProfileName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()

        // Находим элементы интерфейса
        tvProfileName = findViewById(R.id.tvProfileName)

        val tvProfileEmail =
            findViewById<TextView>(R.id.tvProfileEmail)

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Получаем данные пользователя
        val user = auth.currentUser

        tvProfileName.text = user?.displayName ?: "Пользователь"
        tvProfileEmail.text = user?.email ?: ""

        // Нажатие на имя открывает окно изменения имени
        tvProfileName.setOnClickListener {
            showChangeNameDialog()
        }

        // Возвращение в главное меню
        btnBack.setOnClickListener {
            finish()
        }

        // Выход из аккаунта
        btnLogout.setOnClickListener {

            auth.signOut()

            val intent = Intent(this, AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    // Всплывающее окно изменения имени
    private fun showChangeNameDialog() {

        val editText = EditText(this)

        editText.hint = "Введите новое имя"
        editText.setSingleLine(true)
        editText.inputType =
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_WORDS

        editText.setText(auth.currentUser?.displayName ?: "")

        val dialog = AlertDialog.Builder(this)
            .setTitle("Изменить имя")
            .setMessage("Введите новое имя пользователя")
            .setView(editText)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val newName =
                        editText.text.toString().trim()

                    if (newName.isEmpty()) {
                        editText.error = "Введите имя"
                        return@setOnClickListener
                    }

                    val user = auth.currentUser

                    if (user == null) {
                        Toast.makeText(
                            this,
                            "Пользователь не авторизован",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val profileUpdates =
                        UserProfileChangeRequest.Builder()
                            .setDisplayName(newName)
                            .build()

                    user.updateProfile(profileUpdates)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                tvProfileName.text = newName

                                Toast.makeText(
                                    this,
                                    "Имя успешно изменено!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                dialog.dismiss()

                            } else {
                                Toast.makeText(
                                    this,
                                    "Не удалось изменить имя",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
        }

        dialog.show()
    }
}
