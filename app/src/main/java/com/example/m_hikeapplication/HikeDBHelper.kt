package com.example.m_hikeapplication.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class HikeDBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        // Database setup constants
        private const val DATABASE_NAME = "MHikeDB.db"
        private const val DATABASE_VERSION = 2

        // Hikes table columns
        const val HIKE_TABLE = "hikes"
        const val HIKE_ID = "id"
        const val HIKE_NAME = "name"
        const val HIKE_LOCATION = "location"
        const val HIKE_DATE = "date"
        const val HIKE_PARKING = "parking_available"
        const val HIKE_LENGTH = "length"
        const val HIKE_DIFFICULTY = "difficulty"
        const val HIKE_DESCRIPTION = "description"
        const val HIKE_DURATION = "duration"
        const val HIKE_WATER = "water_available"
        const val HIKE_EQUIPMENT = "equipment"

        // Observations table columns
        const val OBSERVATION_TABLE = "observations"
        const val OBS_ID = "id"
        const val OBS_HIKE_ID = "hike_id"
        const val OBS_TEXT = "observation"
        const val OBS_TIME = "time_of_observation"
        const val OBS_COMMENTS = "additional_comments"
        const val OBS_PHOTO = "photo_path"
        const val OBS_LATITUDE = "latitude"
        const val OBS_LONGITUDE = "longitude"
    }

    // Create database tables
    override fun onCreate(db: SQLiteDatabase?) {

        // Create hikes table
        var sql = """
            CREATE TABLE $HIKE_TABLE (
                $HIKE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $HIKE_NAME TEXT NOT NULL,
                $HIKE_LOCATION TEXT NOT NULL,
                $HIKE_DATE INTEGER NOT NULL,
                $HIKE_PARKING INTEGER NOT NULL,
                $HIKE_LENGTH REAL NOT NULL,
                $HIKE_DIFFICULTY TEXT NOT NULL,
                $HIKE_DESCRIPTION TEXT,
                $HIKE_DURATION REAL NOT NULL,
                $HIKE_WATER INTEGER NOT NULL,
                $HIKE_EQUIPMENT TEXT NOT NULL
            )
        """.trimIndent()

        db?.execSQL(sql)
        Log.i("MHike DB", "*** Hikes table created! ***")

        // Create observations table
        sql = """
            CREATE TABLE $OBSERVATION_TABLE (
                $OBS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $OBS_HIKE_ID INTEGER NOT NULL,
                $OBS_TEXT TEXT NOT NULL,
                $OBS_TIME INTEGER NOT NULL,
                $OBS_COMMENTS TEXT,
                $OBS_PHOTO TEXT,
                $OBS_LATITUDE REAL,
                $OBS_LONGITUDE REAL,
                FOREIGN KEY ($OBS_HIKE_ID) REFERENCES $HIKE_TABLE($HIKE_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db?.execSQL(sql)
        Log.i("MHike DB", "*** Observations table created! ***")
    }

    // Enable foreign key support
    override fun onOpen(db: SQLiteDatabase?) {
        super.onOpen(db)
        db?.execSQL("PRAGMA foreign_keys=ON")
    }

    // Add new columns for upgrade
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE $OBSERVATION_TABLE ADD COLUMN $OBS_PHOTO TEXT")
            db?.execSQL("ALTER TABLE $OBSERVATION_TABLE ADD COLUMN $OBS_LATITUDE REAL")
            db?.execSQL("ALTER TABLE $OBSERVATION_TABLE ADD COLUMN $OBS_LONGITUDE REAL")
        }
    }

    // Insert new hike
    fun insertHike(name: String, location: String, date: Long, parkingAvailable: Boolean,
                   length: Double, difficulty: String, description: String?, duration: Double,
                   waterAvailable: Boolean, equipment: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(HIKE_NAME, name)
            put(HIKE_LOCATION, location)
            put(HIKE_DATE, date)
            put(HIKE_PARKING, if (parkingAvailable) 1 else 0)
            put(HIKE_LENGTH, length)
            put(HIKE_DIFFICULTY, difficulty)
            put(HIKE_DESCRIPTION, description)
            put(HIKE_DURATION, duration)
            put(HIKE_WATER, if (waterAvailable) 1 else 0)
            put(HIKE_EQUIPMENT, equipment)
        }
        return db.insert(HIKE_TABLE, null, values)
    }

    // Get all hikes list
    fun getAllHikes(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $HIKE_TABLE ORDER BY $HIKE_DATE DESC", null)
    }

    // Get single hike by ID
    fun getHikeById(id: Long): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $HIKE_TABLE WHERE $HIKE_ID = ?", arrayOf(id.toString()))
    }


    // Update existing hike
    fun updateHike(id: Long, name: String, location: String, date: Long, parkingAvailable: Boolean,
                   length: Double, difficulty: String, description: String?, duration: Double,
                   waterAvailable: Boolean, equipment: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(HIKE_NAME, name)
            put(HIKE_LOCATION, location)
            put(HIKE_DATE, date)
            put(HIKE_PARKING, if (parkingAvailable) 1 else 0)
            put(HIKE_LENGTH, length)
            put(HIKE_DIFFICULTY, difficulty)
            put(HIKE_DESCRIPTION, description)
            put(HIKE_DURATION, duration)
            put(HIKE_WATER, if (waterAvailable) 1 else 0)
            put(HIKE_EQUIPMENT, equipment)
        }
        return db.update(HIKE_TABLE, values, "$HIKE_ID = ?", arrayOf(id.toString()))
    }

    // Delete hike by ID
    fun deleteHike(id: Long): Int {
        val db = writableDatabase
        return db.delete(HIKE_TABLE, "$HIKE_ID = ?", arrayOf(id.toString()))
    }

    // Delete all hikes
    fun deleteAllHikes(): Int {
        val db = writableDatabase
        return db.delete(HIKE_TABLE, null, null)
    }

    // Search hikes by name/location
    fun searchHikes(query: String): Cursor {
        val db = readableDatabase
        val searchPattern = "%$query%"
        return db.rawQuery(
            "SELECT * FROM $HIKE_TABLE WHERE $HIKE_NAME LIKE ? OR $HIKE_LOCATION LIKE ? ORDER BY $HIKE_DATE DESC",
            arrayOf(searchPattern, searchPattern)
        )
    }

    // Filter by difficulty level
    fun getHikesByDifficulty(difficulty: String): Cursor {
        val db = readableDatabase
        return db.rawQuery(
            "SELECT * FROM $HIKE_TABLE WHERE $HIKE_DIFFICULTY = ? ORDER BY $HIKE_DATE DESC",
            arrayOf(difficulty)
        )
    }

    // Filter by parking availability
    fun getHikesByParking(hasParking: Boolean): Cursor {
        val db = readableDatabase
        val parkingValue = if (hasParking) 1 else 0
        return db.rawQuery(
            "SELECT * FROM $HIKE_TABLE WHERE $HIKE_PARKING = ? ORDER BY $HIKE_DATE DESC",
            arrayOf(parkingValue.toString())
        )
    }


    // Insert new observation
    fun insertObservation(
        hikeId: Long,
        observationText: String,
        timeOfObservation: Long,
        comments: String?,
        photoPath: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(OBS_HIKE_ID, hikeId)
            put(OBS_TEXT, observationText)
            put(OBS_TIME, timeOfObservation)
            put(OBS_COMMENTS, comments)
            put(OBS_PHOTO, photoPath)
            put(OBS_LATITUDE, latitude)
            put(OBS_LONGITUDE, longitude)
        }
        return db.insert(OBSERVATION_TABLE, null, values)
    }


    // Get observations for hike
    fun getObservationsByHikeId(hikeId: Long): Cursor {
        val db = readableDatabase
        return db.rawQuery(
            "SELECT * FROM $OBSERVATION_TABLE WHERE $OBS_HIKE_ID = ? ORDER BY $OBS_TIME ASC",
            arrayOf(hikeId.toString())
        )
    }

    // Count observations for hike
    fun getObservationCount(hikeId: Long): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $OBSERVATION_TABLE WHERE $OBS_HIKE_ID = ?",
            arrayOf(hikeId.toString())
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    // Get single observation by ID
    fun getObservationById(id: Long): Cursor {
        val db = readableDatabase
        return db.query(
            OBSERVATION_TABLE,
            null,
            "$OBS_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )
    }

    // Update existing observation
    fun updateObservation(
        id: Long,
        observationText: String,
        timeOfObservation: Long,
        comments: String?,
        photoPath: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(OBS_TEXT, observationText)
            put(OBS_TIME, timeOfObservation)
            put(OBS_COMMENTS, comments)
            put(OBS_PHOTO, photoPath)
            put(OBS_LATITUDE, latitude)
            put(OBS_LONGITUDE, longitude)
        }
        return db.update(OBSERVATION_TABLE, values, "$OBS_ID = ?", arrayOf(id.toString()))
    }


    // Delete observation by ID
    fun deleteObservation(id: Long): Int {
        val db = writableDatabase
        return db.delete(OBSERVATION_TABLE, "$OBS_ID = ?", arrayOf(id.toString()))
    }

}

