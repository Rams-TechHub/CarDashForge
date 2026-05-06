package com.qilabs.cardashforge.startup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.qilabs.cardashforge.MainActivity

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val startIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(startIntent)
    }
}
