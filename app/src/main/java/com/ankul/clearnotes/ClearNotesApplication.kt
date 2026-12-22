package com.ankul.clearnotes

import android.app.Application

class ClearNotesApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize PDFBox
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(this)
    }
}