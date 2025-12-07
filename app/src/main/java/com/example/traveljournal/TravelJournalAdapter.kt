package com.example.traveljournal

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class TravelJournalAdapter(private var travelJournal: List<Travelled_Coordinates>, context: Context) :
    RecyclerView.Adapter<TravelJournalAdapter.TravelJournalViewHolder>() {

    private val dbHelper = DatabaseHelper(context)

    inner class TravelJournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),
        OnMapReadyCallback {
        val locationName: TextView = itemView.findViewById(R.id.locationName)
        val mapView: MapView = itemView.findViewById(R.id.listMapView)
        lateinit var googleMap: GoogleMap

        val updateButton : ImageView = itemView.findViewById(R.id.editIcon)
        val deleteButton = itemView.findViewById<ImageView>(R.id.deleteIcon)

        init {
            mapView.onCreate(null)
            mapView.getMapAsync(this)
        }

        override fun onMapReady(map: GoogleMap) {
            googleMap = map
            val coordinates = getCoordinatesByPosition(adapterPosition)
            coordinates?.let {
                googleMap.uiSettings.setAllGesturesEnabled(false)
                setMapLocation(it)
            }
        }

        fun setMapLocation(coordinates: Coordinates) {
            val latLng = LatLng(coordinates.latitude, coordinates.longitude)
            if (::googleMap.isInitialized) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 10f))
                googleMap.addMarker(MarkerOptions().position(latLng))
            }
        }

        fun bind(travelled: Travelled, coordinates: Coordinates) {
            val displayLocationName = travelled.locationName
            locationName.text = displayLocationName
            setMapLocation(coordinates)
        }

        fun bindData(travelledCoordinates: Travelled_Coordinates) {
            val coordinates = getCoordinatesByPosition(adapterPosition)
            val travelled = dbHelper.getTravelledByTrvlldID(travelledCoordinates.trvlldID)
            if (coordinates != null && travelled != null) {
                bind(travelled, coordinates)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TravelJournalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.traveljournal_itemlist, parent, false)
        return TravelJournalViewHolder(view)
    }

    override fun getItemCount(): Int {
        return travelJournal.size
    }

    override fun onBindViewHolder(holder: TravelJournalViewHolder, position: Int) {
        val travelledCoordinates = travelJournal[position]
        holder.bindData(travelJournal[position])
        holder.mapView.onResume()

        holder.updateButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, UpdateActivity::class.java).apply {
                putExtra("trvlldID", travelledCoordinates.trvlldCrdntsID)
            }
            holder.itemView.context.startActivity(intent)
        }

        holder.deleteButton.setOnClickListener {
            val result = dbHelper.deleteTravelled(travelledCoordinates.trvlldID)
            if (result) {
                refreshData(dbHelper.getAllTravelledCoordinates())
                Toast.makeText(holder.itemView.context, "Successfully Deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(holder.itemView.context, "Deletion Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getCoordinatesByPosition(position: Int): Coordinates? {
        val travelledCoordinates = travelJournal[position]
        return dbHelper.getCoordinatesByTrvlldCrdntsID(travelledCoordinates.trvlldCrdntsID)
    }

    fun refreshData(newTravelJournal: List<Travelled_Coordinates>) {
        travelJournal = newTravelJournal
        notifyDataSetChanged()
    }


}