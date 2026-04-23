package com.example.myroutecompanion

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.example.myroutecompanion.ui.theme.MyRouteCompanionTheme
import com.example.myroutecompanion.data.db.AppDatabase
import com.example.myroutecompanion.data.preferences.UserPreferences
import com.example.myroutecompanion.ui.navigation.AppNavigation
import com.example.myroutecompanion.viewmodel.WorkEntryViewModel

class MainActivity : ComponentActivity() {

    private lateinit var db: AppDatabase
    private lateinit var viewModel: WorkEntryViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.TRANSPARENT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.decorView.systemUiVisibility = 0 // iconos blancos
        }

        val prefs = UserPreferences(applicationContext)

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "horas_db"
        ).build()

        viewModel = WorkEntryViewModel(
            db.registerDao(),
            db.reportDao(),
            prefs
        )

        setContent {
            MyRouteCompanionTheme (
                dynamicColor = false
            ) {
                AppNavigation(viewModel)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyRouteCompanionTheme {
        Greeting("Android")
    }
}