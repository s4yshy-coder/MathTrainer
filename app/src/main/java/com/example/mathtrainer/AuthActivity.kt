
package com.example.mathtrainer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class AuthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        auth = FirebaseAuth.getInstance()

        // Находим элементы интерфейса
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        // При запуске поле имени скрыто
        etName.visibility = View.GONE

        // РЕГИСТРАЦИЯ
        btnRegister.setOnClickListener {

            // Первый клик открывает режим регистрации
            if (!isRegisterMode) {
                isRegisterMode = true
                etName.visibility = View.VISIBLE
                etName.requestFocus()

                Toast.makeText(
                    this,
                    "Введите имя и нажмите «Регистрация» ещё раз",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Заполни все поля",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->

                    if (task.isSuccessful) {

                        val profileUpdates =
                            UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build()

                        auth.currentUser?.updateProfile(profileUpdates)
                            ?.addOnCompleteListener { updateTask ->

                                if (updateTask.isSuccessful) {
                                    Toast.makeText(
                                        this,
                                        "Регистрация успешна!",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    openMainMenu()
                                } else {
                                    Toast.makeText(
                                        this,
                                        "Не удалось сохранить имя",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                    } else {
                        Toast.makeText(
                            this,
                            task.exception?.message ?: "Ошибка регистрации",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        // ВХОД
        btnLogin.setOnClickListener {

            // Переключаемся в режим входа
            isRegisterMode = false
            etName.visibility = View.GONE

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Введи почту и пароль",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->

                    if (task.isSuccessful) {

                        Toast.makeText(
                            this,
                            "Вход выполнен успешно!",
                            Toast.LENGTH_SHORT
                        ).show()

                        openMainMenu()

                    } else {
                        Toast.makeText(
                            this,
                            task.exception?.message ?: "Ошибка входа",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    // Переход в главное меню
    private fun openMainMenu() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
