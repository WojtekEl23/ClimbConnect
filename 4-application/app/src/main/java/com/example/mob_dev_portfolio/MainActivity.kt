package com.example.mob_dev_portfolio

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import org.json.JSONObject

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var mMap: GoogleMap
    private lateinit var locationService: LocationService
    private lateinit var permissionsHandler: PermissionsHandler
    private lateinit var locationStatusTextView: TextView
    private lateinit var placesClient: PlacesClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Places API
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, "AIzaSyBohZ9Pz0Uqnk8P4h1Ie0v3zWNtCdtRANw")
        }
        placesClient = Places.createClient(this)

        locationService = LocationService(this)
        permissionsHandler = PermissionsHandler(this)
        locationStatusTextView = findViewById(R.id.location_status_text_view)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        findViewById<Button>(R.id.location_button).setOnClickListener {
            handleLocation()
        }
        findViewById<Button>(R.id.notebook_button).setOnClickListener {
            startActivity(Intent(this, NotebookActivity::class.java))
        }
        findViewById<Button>(R.id.schedule_button).setOnClickListener {
            startActivity(Intent(this, ScheduleActivity::class.java))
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
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 10f))
                mMap.addMarker(MarkerOptions().position(userLatLng).title("Your Location"))
                locationStatusTextView.text = "Location: ${location.latitude}, ${location.longitude}"
                findNearbyGyms(userLatLng)
            } else {
                locationStatusTextView.text = "Location not available"
            }
        }, onFailure = {
            locationStatusTextView.text = "Failed to fetch location"
        }, onPermissionNeeded = {
            permissionsHandler.requestLocationPermissions(this)
        })
    }

    private fun findNearbyGyms(location: LatLng) {
        val apiKey = "AIzaSyBohZ9Pz0Uqnk8P4h1Ie0v3zWNtCdtRANw"
        val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=${location.latitude},${location.longitude}" +
                "&radius=10000" +
                "&keyword=Rock climbing gym" +
                "&key=$apiKey"

        NetworkUtils().makeHttpRequest(url) { response ->
            response?.let { handlePlacesResponse(it) }
        }
    }

    private fun handlePlacesResponse(response: String) {
        try {
            val jsonObject = JSONObject(response)
            val results = jsonObject.getJSONArray("results")
            Log.d("PlacesAPI", "Number of places found: ${results.length()}")  // count of places found

            for (i in 0 until results.length()) {
                val place = results.getJSONObject(i)
                val name = place.getString("name")
                val locationJson = place.getJSONObject("geometry").getJSONObject("location")
                val lat = locationJson.getDouble("lat")
                val lng = locationJson.getDouble("lng")
                val latLng = LatLng(lat, lng)

                runOnUiThread {
                    mMap.addMarker(
                        MarkerOptions()
                            .position(latLng)
                            .title(name)
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                    )
                }
                Log.d("PlacesAPI", "Marker added for: $name")  // Confirm each marker was added
            }
        } catch (e: Exception) {
            Log.e("PlacesAPI", "Error parsing the response", e)  // Log parsing errors if any occur
        }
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

