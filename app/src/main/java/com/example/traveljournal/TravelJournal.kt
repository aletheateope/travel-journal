package com.example.traveljournal

data class Coordinates(
    val crdntsID: Int,
    val address: String,
    val latitude: Double,
    val longitude: Double,
)
data class Travelled(
    val trvlldID: Int,
    val locationName: String,
    val note: String,
)

data class Travelled_Coordinates(
    val trvlldCrdntsID: Int,
    val crdntsID: Int,
    val trvlldID: Int
)
