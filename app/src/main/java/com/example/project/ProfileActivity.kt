package com.example.project

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.profil)

        // Инициализируем Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Загружаем данные пользователя
        loadUserData()

        // Находим элементы
        val logoutButton = findViewById<LinearLayout>(R.id.logoutButton)
        val homeIcon = findViewById<ImageView>(R.id.homeIcon)
        val profileIcon = findViewById<ImageView>(R.id.profileIcon)
        val basketIcon = findViewById<ImageView>(R.id.basketIcon)

        val ordersItem = findViewById<LinearLayout>(R.id.ordersItem)
        val favoritesItem = findViewById<LinearLayout>(R.id.favoritesItem)
        val settingsItem = findViewById<LinearLayout>(R.id.settingsItem)
        val helpItem = findViewById<LinearLayout>(R.id.helpItem)

        // Обработчик выхода
        logoutButton.setOnClickListener {
            logout()
        }

        // Обработчики пунктов меню
        ordersItem.setOnClickListener {
            Toast.makeText(this, "Мои заказы", Toast.LENGTH_SHORT).show()
            // Переход на экран заказов
        }

        favoritesItem.setOnClickListener {
            Toast.makeText(this, "Избранное", Toast.LENGTH_SHORT).show()
            // Переход на экран избранного
        }

        settingsItem.setOnClickListener {
            Toast.makeText(this, "Настройки", Toast.LENGTH_SHORT).show()
            // Переход на экран настроек
        }

        helpItem.setOnClickListener {
            Toast.makeText(this, "Помощь", Toast.LENGTH_SHORT).show()
            // Переход на экран помощи
        }

        // Обработчики нижней навигации
        homeIcon.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        profileIcon.setOnClickListener {
            // Уже на экране профиля
            Toast.makeText(this, "Вы в своем профиле", Toast.LENGTH_SHORT).show()
        }

        basketIcon.setOnClickListener {
            Toast.makeText(this, "Корзина", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun logout() {
        auth.signOut()

        Toast.makeText(this, "Выход из аккаунта", Toast.LENGTH_SHORT).show()

        clearUserData()

        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun clearUserData() {
        val prefs = getSharedPreferences("user_data", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // Получаем данные из Firebase Auth
            val userName = currentUser.displayName ?: "Пользователь"
            val userEmail = currentUser.email ?: "email@example.com"

            // Обновляем UI
            val userNameTextView = findViewById<TextView>(R.id.userNameTextView)
            val emailTextView = findViewById<TextView>(R.id.emailTextView)

            userNameTextView.text = userName
            emailTextView.text = userEmail

            // Также можно сохранить в SharedPreferences для офлайн доступа
            saveUserData(userName, userEmail)
        }
    }

    private fun saveUserData(name: String, email: String) {
        val prefs = getSharedPreferences("user_data", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("user_name", name)
        editor.putString("user_email", email)
        editor.apply()
    }
}