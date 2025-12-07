package com.example.traveljournal

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.location.Address

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_VERSION = 3
        private const val DATABASE_NAME = "travelJournal.db"

        //      Table: coordinates
        private const val TABLE_COORDINATES = "coordinates"
        private const val COORDINATES_ID = "crdntsID"
        private const val COORDINATES_ADDRESS = "address"
        private const val COORDINATES_LATITUDE = "latitude"
        private const val COORDINATES_LONGITUDE = "longitude"

        //        Table travelled
        private const val TABLE_TRAVELLED = "travelled"
        private const val TRAVELLED_ID = "trvlldID"
        private const val LOCATION_NAME = "locationName"
        private const val NOTE = "note"

        //        travelled_coordinates
        private const val TABLETRAVELLED_COORDINATES = "travelled_coordinates"
        private const val TRAVELLED_COORDINATESID = "trvlld_crdntsID"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableCoordinates =
            "CREATE TABLE $TABLE_COORDINATES($COORDINATES_ID INTEGER PRIMARY KEY, $COORDINATES_ADDRESS TEXT, $COORDINATES_LATITUDE REAL, $COORDINATES_LONGITUDE REAL)"
        db?.execSQL(createTableCoordinates)

        val createTableTravelled =
            "CREATE TABLE $TABLE_TRAVELLED($TRAVELLED_ID INTEGER PRIMARY KEY, $LOCATION_NAME TEXT, $NOTE TEXT)"
        db?.execSQL(createTableTravelled)

        val createTableTravelledCoordinates =
            "CREATE TABLE $TABLETRAVELLED_COORDINATES($TRAVELLED_COORDINATESID INTEGER PRIMARY KEY, $COORDINATES_ID INTEGER, $TRAVELLED_ID INTEGER," +
                    "FOREIGN KEY($COORDINATES_ID) REFERENCES $TABLE_COORDINATES($COORDINATES_ID)," +
                    "FOREIGN KEY($TRAVELLED_ID) REFERENCES $TABLE_TRAVELLED($TRAVELLED_ID)," +
                    "UNIQUE($COORDINATES_ID, $TRAVELLED_ID))"
        db?.execSQL(createTableTravelledCoordinates)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLETRAVELLED_COORDINATES")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TRAVELLED")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_COORDINATES")
        onCreate(db)
    }

    fun insertTableCoordinates(coordinates: Coordinates): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COORDINATES_ADDRESS, coordinates.address)
            put(COORDINATES_LATITUDE, coordinates.latitude)
            put(COORDINATES_LONGITUDE, coordinates.longitude)
        }
        val newCoordinatesRow = db.insert(TABLE_COORDINATES, null, values)
        db.close()
        return newCoordinatesRow
    }

    fun insertTableTravelled(travelled: Travelled): Long {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(LOCATION_NAME, travelled.locationName)
            put(NOTE, travelled.note)
        }
        val newTravelledRow = db.insert(TABLE_TRAVELLED, null, values)
        db.close()
        return newTravelledRow
    }

    fun insertTableTravelledCoordinates(travelledCoordinates: Travelled_Coordinates): Long {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(COORDINATES_ID, travelledCoordinates.crdntsID)
            put(TRAVELLED_ID, travelledCoordinates.trvlldID)
        }
        val newTravelledCoordinatesRow = db.insert(TABLETRAVELLED_COORDINATES, null, values, )
        db.close()
        return newTravelledCoordinatesRow
    }

    fun getAllCoordinates(): List<Coordinates> {

        val coordinatesList = mutableListOf<Coordinates>()

        val db = readableDatabase

        val listCoordinatesQuery = "SELECT * FROM $TABLE_COORDINATES"

        val cursor = db.rawQuery(listCoordinatesQuery, null)

        while (cursor.moveToNext()) {
            val cdrntsID = cursor.getInt(cursor.getColumnIndexOrThrow(COORDINATES_ID))
            val address = cursor.getString(cursor.getColumnIndexOrThrow(COORDINATES_ADDRESS))
            val latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COORDINATES_LATITUDE))
            val longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COORDINATES_LONGITUDE))

            val coordinates = Coordinates(cdrntsID, address, latitude, longitude)
            coordinatesList.add(coordinates)
        }
        cursor.close()
        db.close()
        return coordinatesList
    }

    fun getAllTravelled(): List<Travelled> {

        val travelledList = mutableListOf<Travelled>()

        val db = readableDatabase

        val listTravelledQuery = "SELECT * FROM $TABLE_TRAVELLED"

        val cursor = db.rawQuery(listTravelledQuery, null)

        while (cursor.moveToNext()) {
            val trvlldID = cursor.getInt(cursor.getColumnIndexOrThrow(TRAVELLED_ID))
            val locationName = cursor.getString(cursor.getColumnIndexOrThrow(LOCATION_NAME))
            val note = cursor.getString(cursor.getColumnIndexOrThrow(NOTE))

            val travelled = Travelled(trvlldID, locationName, note)
            travelledList.add(travelled)
        }
        cursor.close()
        db.close()
        return travelledList
    }

    fun getAllTravelledCoordinates(): List<Travelled_Coordinates> {

        val travelledCoordinatesList = mutableListOf<Travelled_Coordinates>()

        val db = readableDatabase

        val listTravelledCoordinatesQuery = "SELECT * FROM $TABLETRAVELLED_COORDINATES"

        val cursor = db.rawQuery(listTravelledCoordinatesQuery, null)

        while (cursor.moveToNext()) {
            val trvlldCrdntsID =
                cursor.getInt(cursor.getColumnIndexOrThrow(TRAVELLED_COORDINATESID))
            val crdntsID = cursor.getInt(cursor.getColumnIndexOrThrow(COORDINATES_ID))
            val trvlldID = cursor.getInt(cursor.getColumnIndexOrThrow(TRAVELLED_ID))

            val travelledCoordinates = Travelled_Coordinates(trvlldCrdntsID, crdntsID, trvlldID)
            travelledCoordinatesList.add(travelledCoordinates)
        }
        cursor.close()
        db.close()
        return travelledCoordinatesList
    }

    fun getCoordinatesByTrvlldCrdntsID(trvlldCrdntsID: Int): Coordinates? {
        val db = readableDatabase

        var coordinates: Coordinates? = null

        val query =
            "SELECT * FROM $TABLE_COORDINATES WHERE $COORDINATES_ID IN (SELECT $COORDINATES_ID FROM $TABLETRAVELLED_COORDINATES WHERE $TRAVELLED_COORDINATESID = ?)"

        val cursor = db.rawQuery(query, arrayOf(trvlldCrdntsID.toString()))

        if (cursor.moveToFirst()) {
            val cdrntsID = cursor.getInt(cursor.getColumnIndexOrThrow(COORDINATES_ID))
            val address = cursor.getString(cursor.getColumnIndexOrThrow(COORDINATES_ADDRESS))
            val latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COORDINATES_LATITUDE))
            val longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COORDINATES_LONGITUDE))

            coordinates = Coordinates(cdrntsID, address, latitude, longitude)
        }
        cursor.close()
        db.close()
        return coordinates
    }

    fun getTravelledByTrvlldID(trvlldCrdntsID: Int): Travelled? {
        val db = readableDatabase

        var travelled: Travelled? = null

        val query =
            "SELECT * FROM $TABLE_TRAVELLED WHERE $TRAVELLED_ID IN (SELECT $TRAVELLED_ID FROM $TABLETRAVELLED_COORDINATES WHERE $TRAVELLED_COORDINATESID = ?)"

        val cursor = db.rawQuery(query, arrayOf(trvlldCrdntsID.toString()))

        if (cursor.moveToFirst()) {
            val trvlldID = cursor.getInt(cursor.getColumnIndexOrThrow(TRAVELLED_ID))
            val locationName = cursor.getString(cursor.getColumnIndexOrThrow(LOCATION_NAME))
            val note = cursor.getString(cursor.getColumnIndexOrThrow(NOTE))

            travelled = Travelled(trvlldID, locationName, note)
        }
        cursor.close()
        db.close()
        return travelled
    }

    fun updateTravelled(travelled: Travelled){
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(LOCATION_NAME, travelled.locationName)
            put(NOTE, travelled.note)
        }

        val whereClause = "$TRAVELLED_ID = ?"
        val whereArgs = arrayOf(travelled.trvlldID.toString())

        db.update(TABLE_TRAVELLED, values, whereClause, whereArgs)


        db.close()

    }

    fun deleteTravelled(trvlldID: Int): Boolean {
        val db = this.writableDatabase
        return try {
            db.beginTransaction()

            // Get related Coordinates IDs before deletion
            val coordinatesQuery = "SELECT $COORDINATES_ID FROM $TABLETRAVELLED_COORDINATES WHERE $TRAVELLED_ID = ?"
            val cursor = db.rawQuery(coordinatesQuery, arrayOf(trvlldID.toString()))
            val coordinatesIDs = mutableListOf<Int>()
            while (cursor.moveToNext()) {
                coordinatesIDs.add(cursor.getInt(cursor.getColumnIndexOrThrow(COORDINATES_ID)))
            }
            cursor.close()

            // Delete from Travelled_Coordinates table
            val travelledCoordinatesWhereClause = "$TRAVELLED_ID = ?"
            val travelledCoordinatesWhereArgs = arrayOf(trvlldID.toString())
            db.delete(TABLETRAVELLED_COORDINATES, travelledCoordinatesWhereClause, travelledCoordinatesWhereArgs)

            // Check if any of the Coordinates are still referenced by other Travelled_Coordinates entries
            for (coordinatesID in coordinatesIDs) {
                val checkQuery = "SELECT COUNT(*) FROM $TABLETRAVELLED_COORDINATES WHERE $COORDINATES_ID = ?"
                val checkCursor = db.rawQuery(checkQuery, arrayOf(coordinatesID.toString()))
                if (checkCursor.moveToFirst() && checkCursor.getInt(0) == 0) {
                    // No other references to this coordinatesID, so it can be safely deleted
                    val coordinatesWhereClause = "$COORDINATES_ID = ?"
                    val coordinatesWhereArgs = arrayOf(coordinatesID.toString())
                    db.delete(TABLE_COORDINATES, coordinatesWhereClause, coordinatesWhereArgs)
                }
                checkCursor.close()
            }

            // Delete from Travelled table
            val travelledWhereClause = "$TRAVELLED_ID = ?"
            val travelledWhereArgs = arrayOf(trvlldID.toString())
            db.delete(TABLE_TRAVELLED, travelledWhereClause, travelledWhereArgs)

            db.setTransactionSuccessful()
            true
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
            db.close()
        }
    }
}