package com.example.appexemplo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appexemplo.ui.*
import com.example.appexemplo.ui.theme.LoanManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.loanDao()

        setContent {
            LoanManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(dao)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(loanDao: LoanDao) {
    val navController = rememberNavController()

    val viewModel: MainViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(loanDao) as T
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login")    { LoginScreen(navController) }
        composable("home")     { HomeScreen(navController, viewModel) }
        composable("extrato")  { HistoryScreen(navController, viewModel) }
        composable("adicionar"){ AddLoanScreen(navController, viewModel) }
    }
}