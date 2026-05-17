package com.example.vidyavahini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.vidyavahini.data.AppDatabase
import com.example.vidyavahini.data.VahiniRepository
import com.example.vidyavahini.ui.navigation.NavGraph
import com.example.vidyavahini.ui.theme.VidyaVahiniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val repository = VahiniRepository(database.routeDao(), database.busPingDao())

        setContent {
            VidyaVahiniTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(repository)
                }
            }
        }
    }
}
