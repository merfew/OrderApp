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
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class RegistrationActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var notificationHelper: NotificationHelper

    companion object {
        private const val TAG = "RegistrationActivity"
        private const val MIN_PASSWORD_LENGTH = 6
        private const val PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registration)

        // Инициализируем Firebase Auth, Firestore и NotificationHelper
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        notificationHelper = NotificationHelper(this)

        // Находим элементы
        val registerButton = findViewById<CardView>(R.id.registerButton)
        val loginTextView = findViewById<TextView>(R.id.loginTextView)

        // Находим поля ввода
        val nameEditText = findViewById<EditText>(R.id.nameEditText)
        val emailEditText = findViewById<EditText>(R.id.emailEditText)
        val passwordEditText = findViewById<EditText>(R.id.passwordEditText)

        // Обработчик нажатия на кнопку "Зарегистрироваться"
        registerButton.setOnClickListener {
            // Получаем введенные данные
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            // Валидация данных
            when {
                name.isEmpty() -> {
                    showToast("Введите ваше имя")
                    return@setOnClickListener
                }
                email.isEmpty() -> {
                    showToast("Введите email")
                    return@setOnClickListener
                }
                password.isEmpty() -> {
                    showToast("Введите пароль")
                    return@setOnClickListener
                }
                !isValidEmail(email) -> {
                    showToast("Введите корректный email")
                    return@setOnClickListener
                }
                password.length < MIN_PASSWORD_LENGTH -> {
                    showToast("Пароль должен содержать минимум $MIN_PASSWORD_LENGTH символов")
                    return@setOnClickListener
                }
                else -> {
                    // Проверяем разрешение на уведомления перед регистрацией
                    checkNotificationPermissionAndRegister(name, email, password)
                }
            }
        }

        // Переход на экран входа
        loginTextView.setOnClickListener {
            navigateToLoginActivity()
        }
    }

    private fun checkNotificationPermissionAndRegister(name: String, email: String, password: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    performRegistration(name, email, password)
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
            performRegistration(name, email, password)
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
                    // Разрешение получено, можно выполнить регистрацию при следующем нажатии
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

    private fun performRegistration(name: String, email: String, password: String) {
        // Показываем прогресс
        showToast("Регистрация...")

        // Создаем пользователя в Firebase Auth
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Регистрация успешна
                    Log.d(TAG, "createUserWithEmail:success")
                    val user = auth.currentUser

                    // Обновляем профиль пользователя (добавляем имя)
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()

                    user?.updateProfile(profileUpdates)
                        ?.addOnCompleteListener { profileTask ->
                            if (profileTask.isSuccessful) {
                                Log.d(TAG, "User profile updated.")
                            }
                        }

                    // Сохраняем дополнительную информацию в Firestore
                    saveUserToFirestore(user, name, email)

                    // Показываем уведомление об успешной регистрации
                    showRegistrationNotification(name, email)

                    // Переходим на главную страницу
                    updateUI(user)
                } else {
                    // Если регистрация не удалась
                    Log.w(TAG, "createUserWithEmail:failure", task.exception)

                    val errorMessage = when {
                        task.exception?.message?.contains("email address is already in use") == true -> {
                            "Этот email уже зарегистрирован"
                        }
                        task.exception?.message?.contains("network error") == true -> {
                            "Проблемы с сетью. Проверьте подключение"
                        }
                        else -> {
                            "Ошибка регистрации: ${task.exception?.message ?: "Неизвестная ошибка"}"
                        }
                    }

                    showToast(errorMessage)
                    updateUI(null)
                }
            }
    }

    private fun showRegistrationNotification(name: String, email: String) {
        // Проверяем, включены ли уведомления
        if (notificationHelper.areNotificationsEnabled()) {
            notificationHelper.showRegistrationNotification(name, email)
            Toast.makeText(this, R.string.notification_sent, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this,
                R.string.notifications_disabled,
                Toast.LENGTH_LONG
            ).show()
        }

        // Всегда показываем Toast для мгновенной обратной связи
        Toast.makeText(
            this,
            "Регистрация успешна! Добро пожаловать, $name!",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun saveUserToFirestore(user: FirebaseUser?, name: String, email: String) {
        user?.let {
            val userData = hashMapOf(
                "uid" to user.uid,
                "name" to name,
                "email" to email,
                "createdAt" to com.google.firebase.Timestamp.now(),
                "isEmailVerified" to false
            )

            db.collection("users").document(user.uid)
                .set(userData)
                .addOnSuccessListener {
                    Log.d(TAG, "User data saved to Firestore")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Error saving user data to Firestore", e)
                }
        }
    }

    public override fun onStart() {
        super.onStart()
        // Если пользователь уже авторизован, переходим на главную
        val currentUser = auth.currentUser
        if (currentUser != null) {
            updateUI(currentUser)
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            // Пользователь зарегистрирован, переходим на главную страницу
            navigateToMainActivity()
        }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun navigateToLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}