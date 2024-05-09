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
            Places.initialize(applicationContext, "AIzaSyAx3gyQvB28uaB5Fb7UMMEtpCbj9uUnDdQ") // google api key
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
        findViewById<Button>(R.id.tracker_button).setOnClickListener {
            startActivity(Intent(this, TrackingActivity::class.java))
        }
        findViewById<Button>(R.id.social_button).setOnClickListener {
            startActivity(Intent(this, SocialActivity::class.java))
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.mapType = GoogleMap.MAP_TYPE_NORMAL // loads map
    }

    private fun handleLocation() {
        if (permissionsHandler.hasLocationPermission()) {
            fetchCurrentLocation()
        } else {
            permissionsHandler.requestLocationPermissions(this)
        }
    }

    private fun findNearbyGyms(location: LatLng) {

        val apiKey = "AIzaSyAx3gyQvB28uaB5Fb7UMMEtpCbj9uUnDdQ"
        val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +  // format url to include current location
                "?location=${location.latitude},${location.longitude}" +
                "&radius=10000" +  // 10km radius
                "&keyword=Rock+Climbing" +  // keyword
                "&key=$apiKey"

        NetworkUtils().makeHttpRequest(url) { response ->
            response?.let { handlePlacesResponse(it) }  // make http request to google maps api
        }
    }
    private fun fetchCurrentLocation() {
        Log.d("LocationService", "Fetching current location...")

        locationService.getLastLocation(
            onSuccess = { location ->
                if (location != null) {
                    Log.d("LocationService", "Location fetched successfully: $location")

                    val userLatLng = LatLng(location.latitude, location.longitude)
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 10f)) // set camera
                    mMap.addMarker(MarkerOptions().position(userLatLng).title("Your Location"))
                    locationStatusTextView.text = "Location: ${location.latitude}, ${location.longitude}"  // uses lng lat for last location
                    findNearbyGyms(userLatLng)
                } else {
                    Log.d("LocationService", "Location is null")
                    locationStatusTextView.text = "Location not available"
                }
            },
            onFailure = {
                Log.e("LocationService", "Failed to fetch location")
                locationStatusTextView.text = "Failed to fetch location"  // error handling if location not found
            },
            onPermissionNeeded = {
                Log.d("LocationService", "Location permission needed")
                permissionsHandler.requestLocationPermissions(this)
            }
        )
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
                // if returned parsable json, format into markers on the map object
                runOnUiThread {
                    mMap.addMarker(
                        MarkerOptions()
                            .position(latLng)
                            .title(name)
                            .icon(BitmapDescriptorFactory.defaultMarker(140F))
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
        } else {  // further permission handling for user privacy/executes logic based on the check passing
            locationStatusTextView.text = "Location permission denied"
            }
        }
    }
}

