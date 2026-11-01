package com.example.sozo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sozo.data.db.AppDatabase
import com.example.sozo.data.repo.PostRepository
import com.example.sozo.ui.navigation.SozoNavigation
import com.example.sozo.ui.theme.SozoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = PostRepository(applicationContext, database.postDao())
        setContent {
            SozoTheme {
                SozoNavigation(repository = repository)
            }
        }
    }
}