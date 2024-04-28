package com.example.mob_dev_portfolio

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var mMap: GoogleMap
    private lateinit var locationService: LocationService
    private lateinit var permissionsHandler: PermissionsHandler
    private lateinit var locationStatusTextView: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        locationService = LocationService(this)
        permissionsHandler = PermissionsHandler(this)
        locationStatusTextView = findViewById(R.id.location_status_text_view)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        findViewById<Button>(R.id.location_button).setOnClickListener {
            handleLocation()
        }
        // Set up the Notebook button
        findViewById<Button>(R.id.notebook_button).setOnClickListener {
            val intent = Intent(this, NotebookActivity::class.java)
            startActivity(intent)
        }

        // Set up the Schedule button
        findViewById<Button>(R.id.schedule_button).setOnClickListener {
            val intent = Intent(this, ScheduleActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.mapType = GoogleMap.MAP_TYPE_NORMAL
    }

    private fun handleLocation() {
        if (permissionsHandler.hasLocationPermission()) {
            fetchCurrentLocation()
        } else {
            permissionsHandler.requestLocationPermissions(this)
        }
    }

    private fun fetchCurrentLocation() {
        locationService.getLastLocation(onSuccess = { location ->
            if (location != null) {
                val userLatLng = LatLng(location.latitude, location.longitude)
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f))
                mMap.addMarker(MarkerOptions().position(userLatLng).title("Your Location"))
                locationStatusTextView.text = "Location: ${location.latitude}, ${location.longitude}"
            } else {
                locationStatusTextView.text = "Location not available"
            }
        }, onFailure = {
            locationStatusTextView.text = "Failed to fetch location"
        }, onPermissionNeeded = {
            permissionsHandler.requestLocationPermissions(this)
        })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionsHandler.LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation()
            } else {
                locationStatusTextView.text = "Location permission denied"
            }
        }
    }
}
