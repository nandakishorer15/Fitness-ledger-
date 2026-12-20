package com.nandakishore.fitnessledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nandakishore.fitnessledger.data.AndroidLedgerStorage
import com.nandakishore.fitnessledger.data.LedgerRepository
import com.nandakishore.fitnessledger.health.StepsSource
import com.nandakishore.fitnessledger.ui.FitnessLedgerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LedgerViewModel by lazy {
        val repository = LedgerRepository(AndroidLedgerStorage(applicationContext))
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LedgerViewModel(repository) as T
            }
        }
        ViewModelProvider(this, factory)[LedgerViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val stepsSource = StepsSource(applicationContext)
        setContent {
            FitnessLedgerTheme {
                LedgerApp(viewModel = viewModel, stepsSource = stepsSource)
            }
        }
    }
}
