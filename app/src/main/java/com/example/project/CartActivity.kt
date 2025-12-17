package com.example.project

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CartActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.basket)

        // Находим элементы
        val shopButton = findViewById<LinearLayout>(R.id.shopButton)
        val homeIcon = findViewById<ImageView>(R.id.homeIcon)
        val profileIcon = findViewById<ImageView>(R.id.profileIcon)
        val basketIcon = findViewById<ImageView>(R.id.basketIcon)


        // Обработчик кнопки "Перейти к покупкам"
        shopButton.setOnClickListener {
            navigateToMain()
        }

        // Обработчики нижней навигации
        homeIcon.setOnClickListener {
            navigateToMain()
        }

        profileIcon.setOnClickListener {
            navigateToProfile()
        }

        basketIcon.setOnClickListener {
            // Уже на экране корзины
            Toast.makeText(this, "Вы в корзине", Toast.LENGTH_SHORT).show()

        }
    }


    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

}