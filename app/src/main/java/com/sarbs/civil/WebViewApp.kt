package com.sarbs.civil

import android.app.Application
import android.webkit.CookieManager

class WebViewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Ensure CookieManager accepts cookies globally
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
    }
}
