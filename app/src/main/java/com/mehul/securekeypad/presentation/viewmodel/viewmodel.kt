package com.mehul.securekeypad.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {

    private val _createPin = MutableStateFlow("")
    val createPin = _createPin.asStateFlow()

    fun updateCreatePin(value: String) {
        _createPin.update { value }
    }
}
