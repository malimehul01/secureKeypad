package com.mehul.securekeypad.data.LocalDataSource

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SharedPrefs {

    private const val LOCKOUT_KEY = "lockout_end_time"
    private const val INCORRECTATTEMPTS_PIN_KEY="incorrect_pin"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences("keypad_prefs", Context.MODE_PRIVATE)
    }

    fun saveLockoutEndTime(context: Context, endTimeMillis: Long) {
        prefs(context).edit {
            putLong(LOCKOUT_KEY, endTimeMillis)
        }
    }

    fun getLockoutEndTime(context: Context): Long {
        return prefs(context).getLong(LOCKOUT_KEY, 0L)
    }

    fun clearLockout(context: Context) {
        prefs(context).edit {
            remove(LOCKOUT_KEY)
        }
    }

    fun setIncorrectAttempts(context: Context,value: Int){
        prefs(context).edit {
            putInt(INCORRECTATTEMPTS_PIN_KEY,value)
        }
    }
    fun getIncorrectAttempts(context: Context): Int{
        return prefs(context).getInt(INCORRECTATTEMPTS_PIN_KEY,0)
    }

}
