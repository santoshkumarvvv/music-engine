package com.metrolist.innertube

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.metrolist.music.MainActivity as IrideMainActivity

/**
 * Clean launcher entry point delegating directly to Iride's verbatim MainActivity
 * (hosting Iride's NavigationBuilder root composable).
 */
class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_RECOGNITION = "com.mikasa.music.ACTION_RECOGNITION"
        const val EXTRA_AUTO_START_RECOGNITION = "extra_auto_start_recognition"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val forward = Intent(this, IrideMainActivity::class.java).apply {
            action = intent?.action
            data = intent?.data
            intent?.extras?.let { putExtras(it) }
            addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        startActivity(forward)
        finish()
    }
}
