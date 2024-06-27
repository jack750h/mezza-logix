package com.example.mezzalogix.common

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import com.example.mezzalogix.R
import com.google.android.material.snackbar.Snackbar

object Utils {
    fun View.showError(context: Context, message: String) {
        val snackbar = Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        val red = ContextCompat.getColor(context, R.color.red)
        snackbar.view.setBackgroundColor(red)
        val textView = snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        textView.setTextColor(Color.WHITE)
        snackbar.show()
    }

    fun View.showSuccess(context: Context, message: String) {
        val snackbar = Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        val green = ContextCompat.getColor(context, R.color.green)
        snackbar.view.setBackgroundColor(green)
        val textView = snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        textView.setTextColor(Color.WHITE)
        snackbar.show()
    }
}