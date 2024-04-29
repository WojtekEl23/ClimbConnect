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
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.FindCurrentPlaceRequest

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var mMap: GoogleMap
    private lateinit var locationService: LocationService
    private lateinit var permissionsHandler: PermissionsHandler
    private lateinit var locationStatusTextView: TextView
    private lateinit var placesClient: PlacesClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Places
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
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 12f))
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
        val placeFields = listOf(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG)
        val request = FindCurrentPlaceRequest.newInstance(placeFields)

        placesClient.findCurrentPlace(request).addOnSuccessListener { response ->
            Log.d("PlacesAPI", "Found ${response.placeLikelihoods.size} places")
            for (likelihood in response.placeLikelihoods) {
                Log.d("PlacesAPI", "Place: ${likelihood.place.name}, Types: ${likelihood.place.types}")
                if (likelihood.place.types?.contains(Place.Type.GYM) == true && likelihood.place.name?.contains("Boulders") == true) {
                    likelihood.place.latLng?.let {
                        mMap.addMarker(
                            MarkerOptions()
                                .position(it)
                                .title(likelihood.place.name)
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                        )
                        Log.d("PlacesAPI", "Marker added: ${likelihood.place.name}")
                    }
                }
            }
        }.addOnFailureListener { exception ->
            Log.e("PlacesAPI", "Error finding places: ${exception.message}")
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

