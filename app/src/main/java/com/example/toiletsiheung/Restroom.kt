package com.example.toiletsiheung

/** 지도에 표시할 최종 화장실 정보 */
data class Restroom(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openHours: String
)