package com.example.findmydevice.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object SharedRepository {
    private val _uiUpdate = MutableLiveData<Boolean>()
    val uiUpdate: LiveData<Boolean> get() = _uiUpdate

    private val _uiUpdateDialog = MutableLiveData<Boolean>()
    val uiUpdateDialog: LiveData<Boolean> get() = _uiUpdateDialog

    fun updateData(newData: Boolean) {
        _uiUpdate.value = newData
    }

    fun updateDialog(newData: Boolean) {
        _uiUpdateDialog.value = newData
    }
}