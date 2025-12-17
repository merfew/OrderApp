package com.example.project

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.cardview.widget.CardView
import android.widget.ImageView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Находим CardView по их ID
        val cardView1 = findViewById<CardView>(R.id.cardView)
        val cardView2 = findViewById<CardView>(R.id.cardView2)
        val cardView3 = findViewById<CardView>(R.id.cardView3)


        cardView2.setOnClickListener {

            Toast.makeText(this, "Вязаные изделия на заказ", Toast.LENGTH_SHORT).show()
        }

        cardView3.setOnClickListener {
            Toast.makeText(this, "Вышивка на заказ", Toast.LENGTH_SHORT).show()
        }

        val profileIcon = findViewById<ImageView>(R.id.profIcon)
        val menuIcon = findViewById<ImageView>(R.id.homeIcon)
        val basketIcon = findViewById<ImageView>(R.id.basketIcon)

        profileIcon.setOnClickListener {
            Toast.makeText(this, "Профиль", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        menuIcon.setOnClickListener {
            Toast.makeText(this, "Меню", Toast.LENGTH_SHORT).show()
        }

        basketIcon.setOnClickListener {
            Toast.makeText(this, "Корзина", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}