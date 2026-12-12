package com.homnay.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.homnay.todo.ui.AppScreen
import com.homnay.todo.ui.HomNayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as TodoApp).repo
        setContent { HomNayTheme { AppScreen(repo) } }
    }
}
