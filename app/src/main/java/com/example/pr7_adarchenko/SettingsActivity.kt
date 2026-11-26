package com.example.pr7_adarchenko

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.pr7_adarchenko.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        binding.darkSwitch.isChecked = prefs.getBoolean("dark", false)
        binding.sortDateSwitch.isChecked = prefs.getBoolean("sortDate", true)

        binding.darkSwitch.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("dark", checked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.sortDateSwitch.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("sortDate", checked).apply()
        }
    }
}