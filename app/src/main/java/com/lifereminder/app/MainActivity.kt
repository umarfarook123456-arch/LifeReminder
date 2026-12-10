
package com.lifereminder.app

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import androidx.activity.ComponentActivity
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        webView.addJavascriptInterface(
            ReminderBridge(),
            "AndroidReminder"
        )

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class ReminderBridge {

        @JavascriptInterface
        fun schedule(
            id: Long,
            title: String,
            message: String,
            date: String,
            time: String
        ) {
            try {
                val formatter = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm",
                    Locale.US
                )

                formatter.timeZone = TimeZone.getDefault()

                val parsedDate = formatter.parse("$date $time")
                    ?: return

                val triggerTime = parsedDate.time

                if (triggerTime <= System.currentTimeMillis()) return

                runOnUiThread {
                    ReminderScheduler.scheduleReminder(
                        this@MainActivity,
                        id.hashCode(),
                        title,
                        message,
                        triggerTime
                    )
                }
            } catch (_: Exception) {
                // Invalid date or time.
            }
        }

        @JavascriptInterface
        fun cancel(id: Long) {
            runOnUiThread {
                ReminderScheduler.cancelReminder(
                    this@MainActivity,
                    id.hashCode()
                )
            }
        }
    }
}
