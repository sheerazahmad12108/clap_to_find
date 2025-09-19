package com.example.findmydevice.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedViewModel: ViewModel() {
    val uiUpdate: LiveData<Boolean> = SharedRepository.uiUpdate

    fun updateData(newData: Boolean) {
        SharedRepository.updateData(newData)
    }
}