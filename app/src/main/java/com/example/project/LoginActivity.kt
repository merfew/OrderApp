package com.example.project

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var notificationHelper: NotificationHelper

    companion object {
        private const val TAG = "LoginActivity"
        private const val PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.authorization)

        // Инициализируем Firebase Auth и NotificationHelper
        auth = FirebaseAuth.getInstance()
        notificationHelper = NotificationHelper(this)

        // Находим кнопку входа
        val loginButton = findViewById<CardView>(R.id.loginButton)
        val registerTextView = findViewById<TextView>(R.id.registerTextView)

        // Находим поля ввода
        val emailEditText = findViewById<EditText>(R.id.emailEditText)
        val passwordEditText = findViewById<EditText>(R.id.passwordEditText)

        // Обработчик нажатия на кнопку "Войти"
        loginButton.setOnClickListener {
            // Получаем введенные данные
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            // Простая валидация
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isValidEmail(email)) {
                Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Проверяем разрешение на уведомления перед входом
            checkNotificationPermissionAndLogin(email, password)
        }

        // Переход на экран регистрации
        registerTextView.setOnClickListener {
            val intent = Intent(this, RegistrationActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun checkNotificationPermissionAndLogin(email: String, password: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    performLogin(email, password)
                }

                ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) -> {
                    Toast.makeText(
                        this,
                        R.string.permission_rationale,
                        Toast.LENGTH_LONG
                    ).show()

                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        PERMISSION_CODE
                    )
                }

                else -> {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        PERMISSION_CODE
                    )
                }
            }
        } else {
            performLogin(email, password)
        }
    }

    private fun performLogin(email: String, password: String) {
        // Аутентификация через Firebase
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Вход успешен
                    Log.d(TAG, "signInWithEmail:success")
                    val user = auth.currentUser

                    // Показываем уведомление
                    showLoginNotification(user)

                    updateUI(user)
                } else {
                    // Если вход не удался
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    Toast.makeText(
                        baseContext,
                        "Ошибка аутентификации: ${task.exception?.message ?: "Неизвестная ошибка"}",
                        Toast.LENGTH_SHORT,
                    ).show()
                    updateUI(null)
                }
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, R.string.permission_granted, Toast.LENGTH_SHORT).show()
                    // Разрешение получено, можно выполнить вход при следующем нажатии
                } else {
                    Toast.makeText(
                        this,
                        R.string.permission_denied,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun showLoginNotification(user: FirebaseUser?) {
        val userName = user?.displayName ?: "Пользователь"

        // Проверяем, включены ли уведомления
        if (notificationHelper.areNotificationsEnabled()) {
            notificationHelper.showLoginNotification(userName)
            Toast.makeText(this, R.string.notification_sent, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this,
                R.string.notifications_disabled,
                Toast.LENGTH_LONG
            ).show()
        }

        // Всегда показываем Toast для мгновенной обратной связи
        Toast.makeText(this, "Добро пожаловать, $userName!", Toast.LENGTH_SHORT).show()
    }

    public override fun onStart() {
        super.onStart()
        // Проверяем, вошел ли пользователь
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Показываем приветственное уведомление при возвращении в приложение
            if (notificationHelper.areNotificationsEnabled()) {
                notificationHelper.showWelcomeNotification(currentUser.displayName ?: "Пользователь")
            }
            updateUI(currentUser)
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            // Пользователь аутентифицирован, переходим на главную страницу
            navigateToMainActivity()
        }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
