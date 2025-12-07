package com.example.traveljournal

import android.app.Application
import android.location.Location

class MyApplication  : Application() {
    companion object {
        var currentLocation: Location? = null
    }
}
