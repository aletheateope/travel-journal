package com.example.traveljournal

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class AddActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val REQUEST_CODE_MAP = 100
    private val REQUEST_LOCATION_PERMISSION = 101

    private lateinit var smallMapView: MapView

    private lateinit var address: TextView
    private lateinit var latitude: TextView
    private lateinit var longitude: TextView
    private lateinit var locationName: EditText
    private lateinit var note: EditText
    private lateinit var date: EditText

    private var receivedLatitude: Double? = null
    private var receivedLongitude: Double? = null

    private val images = mutableListOf<Uri>()

    private val PICK_IMAGE_REQUEST = 200

    private lateinit var recyclerView2: RecyclerView

    private var hasShownRemoveToast = false

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)

        recyclerView2 = findViewById<RecyclerView>(R.id.recyclerView2)

        dbHelper = DatabaseHelper(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        getCurrentLocation()

        address = findViewById<TextView>(R.id.getAddress)
        latitude = findViewById<TextView>(R.id.getLatitude)
        longitude = findViewById<TextView>(R.id.getLongitude)
        locationName = findViewById<EditText>(R.id.inputLocationName)
        note = findViewById<EditText>(R.id.inputNote)

        smallMapView = findViewById<MapView>(R.id.smallMapsView)
        smallMapView.onCreate(savedInstanceState)
        smallMapView.getMapAsync { googleMap ->
            // Disable all gestures on the small map view
            googleMap.uiSettings.setAllGesturesEnabled(false)

            receivedLatitude?.let { lat ->
                receivedLongitude?.let { lng ->
                    val location = LatLng(lat, lng)
                    googleMap.addMarker(MarkerOptions().position(location))
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 10f))
                }
            }
        }

        val markLocationButton: Button = findViewById(R.id.markLocationButton)
        markLocationButton.setOnClickListener {
            val intent = Intent(this, BigMapsActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_MAP)
        }

        val insertButton: Button = findViewById(R.id.insertButton)
        insertButton.setOnClickListener {

            val address = address.text.toString()
            val latitudeText = latitude.text.toString()
            val longitudeText = longitude.text.toString()
            val locationName = locationName.text.toString()
            val note = note.text.toString()

            val latitude = latitudeText.toDoubleOrNull()
            val longitude = longitudeText.toDoubleOrNull()

            if (address == null || note == null || latitude == null || longitude == null) {
                showToast("Latitude or longitude is invalid.")
                return@setOnClickListener
            } else {
                val coordinates = Coordinates(crdntsID = 0, address, latitude, longitude)
                val travelled = Travelled(trvlldID = 0, locationName = locationName, note = note)

                val newRowCoordinatesId = dbHelper.insertTableCoordinates(coordinates)
                val newRowTravelledId = dbHelper.insertTableTravelled(travelled)

                if (newRowCoordinatesId != -1L && newRowTravelledId != -1L) {
                    val travelledCoordinates = Travelled_Coordinates(
                        trvlldCrdntsID = 0,
                        crdntsID = newRowCoordinatesId.toInt(),
                        trvlldID = newRowTravelledId.toInt()
                    )
                    val newRowTravelledCoordinatesId =
                        dbHelper.insertTableTravelledCoordinates(travelledCoordinates)

                    if (newRowTravelledCoordinatesId != -1L) {
                        showToast("Data inserted successfully")
                    } else {
                        showToast("Failed to insert data.")
                    }
                } else {
                    showToast("Failed to insert data.")
                }
            }
        }

        val adapter = ImageGridAdapter(images,
            onAddClick = {
                openImagePicker()
            },
            onRemoveClick = { position ->
                images.removeAt(position)
                recyclerView2.adapter?.notifyItemRemoved(position)
            }
        )
        recyclerView2.layoutManager = GridLayoutManager(this, 3)
        recyclerView2.adapter = adapter
    }

    private fun getCurrentLocation() {
        if (hasLocationPermission()) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            fusedLocationClient.lastLocation
                .addOnSuccessListener(this) { location ->
                    // Store the current location
                    MyApplication.currentLocation = location
                }
        } else {
            // Request location permission if not granted
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                showToast("Location permission denied.")
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                images.add(uri)
                recyclerView2.adapter?.notifyItemInserted(images.size - 1)

                if (!hasShownRemoveToast) {
                    Toast.makeText(this, "Long press an image to remove it", Toast.LENGTH_SHORT)
                        .show()
                    hasShownRemoveToast = true
                }
            }
        }
        if (requestCode == REQUEST_CODE_MAP && resultCode == Activity.RESULT_OK) {
            val resultAddress = data?.getStringExtra("address")
            val resultLatitude = data?.getDoubleExtra("latitude", 0.0)
            val resultLongitude = data?.getDoubleExtra("longitude", 0.0)

            // Set the text views with the received data
            address.text = resultAddress
            latitude.text = resultLatitude.toString()
            longitude.text = resultLongitude.toString()

            // Save received location data
            receivedLatitude = resultLatitude
            receivedLongitude = resultLongitude

            // Update the marker on the small map view if it's already initialized
            smallMapView.getMapAsync { googleMap ->
                receivedLatitude?.let { lat ->
                    receivedLongitude?.let { lng ->
                        val location = LatLng(lat, lng)
                        googleMap.clear() // Clear existing marker
                        googleMap.addMarker(MarkerOptions().position(location))
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 10f))
                    }
                }
            }
        }
    }
}