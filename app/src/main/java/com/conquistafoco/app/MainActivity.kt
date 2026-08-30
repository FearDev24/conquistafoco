package com.conquistafoco.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.conquistafoco.app.core.design.ConquistaFocoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ConquistaFocoTheme {
                ConquistaFocoApp((application as ConquistaFocoApplication).container)
            }
        }
    }
}

