package com.example.toiletsiheung

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap

    // 시흥시 대략적인 중심 좌표 (지도 초기 위치용)
    private val siheungCenter = LatLng(37.3800, 126.8028)

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(siheungCenter, 13f))
        checkLocationPermissionAndShowUserLocation()
        loadSiheungRestrooms()
    }

    private fun loadSiheungRestrooms() {
        Toast.makeText(this, "시흥시 공중화장실 데이터를 불러오는 중...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            try {
                val restrooms = SiheungRestroomRepository.fetchSiheungRestrooms()

                if (restrooms.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "시흥시 화장실 데이터를 찾지 못했어요. 인증키를 확인해주세요.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                for (restroom in restrooms) {
                    val position = LatLng(restroom.latitude, restroom.longitude)
                    map.addMarker(
                        MarkerOptions()
                            .position(position)
                            .title(restroom.name)
                            .snippet("${restroom.address} · ${restroom.openHours}")
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                    )
                }

                Toast.makeText(
                    this@MainActivity,
                    "화장실 ${restrooms.size}곳을 지도에 표시했어요.",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "데이터를 불러오는 중 오류가 발생했어요: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun checkLocationPermissionAndShowUserLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            map.isMyLocationEnabled = true
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (::map.isInitialized) {
                    map.isMyLocationEnabled = true
                }
            }
        }
    }
}