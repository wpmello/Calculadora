package com.example.pekus_calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pekus_calculator.ui.calculator.CalculatorScreen
import com.example.pekus_calculator.ui.theme.PekuscalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PekuscalculatorTheme {
                CalculatorScreen()
            }
        }
    }
}