package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {

            // User is already logged in
            startActivity(Intent(this, HomeActivity::class.java))

        } else {

            // User is not logged in
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish()
    }
}