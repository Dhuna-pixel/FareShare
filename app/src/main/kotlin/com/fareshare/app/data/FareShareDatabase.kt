package com.fareshare.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.fareshare.app.domain.FareShareCalculator
import com.fareshare.app.model.FarePreset
import com.fareshare.app.model.RideEntry
import com.fareshare.app.model.Rider

class FareShareDatabase(context: Context) :
  SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

  override fun onConfigure(db: SQLiteDatabase) {
    super.onConfigure(db)
    db.setForeignKeyConstraintsEnabled(true)
  }

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE riders (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        is_me INTEGER NOT NULL DEFAULT 0,
        is_active INTEGER NOT NULL DEFAULT 1,
        avatar_color INTEGER NOT NULL,
        created_at INTEGER NOT NULL
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE fare_presets (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        label TEXT NOT NULL,
        amount REAL NOT NULL,
        icon_key TEXT NOT NULL DEFAULT 'auto',
        is_default INTEGER NOT NULL DEFAULT 0,
        sort_order INTEGER NOT NULL DEFAULT 0
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE rides (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        date_iso TEXT NOT NULL,
        created_at INTEGER NOT NULL,
        is_solo INTEGER NOT NULL DEFAULT 0,
        payer_id INTEGER NOT NULL,
        amount REAL NOT NULL,
        preset_label TEXT NOT NULL,
        note TEXT NOT NULL DEFAULT '',
        FOREIGN KEY (payer_id) REFERENCES riders(id) ON DELETE RESTRICT
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE ride_participants (
        ride_id INTEGER NOT NULL,
        rider_id INTEGER NOT NULL,
        PRIMARY KEY (ride_id, rider_id),
        FOREIGN KEY (ride_id) REFERENCES rides(id) ON DELETE CASCADE,
        FOREIGN KEY (rider_id) REFERENCES riders(id) ON DELETE RESTRICT
      )
      """.trimIndent()
    )

    db.execSQL("CREATE INDEX idx_rides_date ON rides(date_iso DESC, created_at DESC)")

    seedDefaults(db)
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    // Reserved for future schema migrations while preserving offline user data
  }

  private fun seedDefaults(db: SQLiteDatabase) {
    val now = System.currentTimeMillis()
    val meValues = ContentValues().apply {
      put("name", "You")
      put("is_me", 1)
      put("is_active", 1)
      put("avatar_color", AVATAR_PALETTE[0])
      put("created_at", now)
    }
    db.insert("riders", null, meValues)

    val defaultPresets = listOf(
      Triple("Daily Auto", 60.0, "auto") to true,
      Triple("Cab", 150.0, "cab") to false,
      Triple("Metro / Bus", 30.0, "metro") to false,
    )
    defaultPresets.forEachIndexed { index, (triple, isDefault) ->
      val cv = ContentValues().apply {
        put("label", triple.first)
        put("amount", triple.second)
        put("icon_key", triple.third)
        put("is_default", if (isDefault) 1 else 0)
        put("sort_order", index)
      }
      db.insert("fare_presets", null, cv)
    }
  }

  fun getAllRiders(): List<Rider> {
    val db = readableDatabase
    val list = mutableListOf<Rider>()
    db.rawQuery(
      "SELECT id, name, is_me, is_active, avatar_color, created_at FROM riders ORDER BY is_me DESC, is_active DESC, created_at ASC",
      null,
    ).use { cursor ->
      while (cursor.moveToNext()) {
        list.add(
          Rider(
            id = cursor.getLong(0),
            name = cursor.getString(1),
            isMe = cursor.getInt(2) == 1,
            isActive = cursor.getInt(3) == 1,
            avatarColorHex = cursor.getLong(4),
            createdAtMillis = cursor.getLong(5),
          )
        )
      }
    }
    return list
  }

  fun insertRider(name: String, isActive: Boolean = true): Long {
    val db = writableDatabase
    val existingCount = getAllRiders().size
    val color = AVATAR_PALETTE[existingCount % AVATAR_PALETTE.size]
    val cv = ContentValues().apply {
      put("name", name.trim())
      put("is_me", 0)
      put("is_active", if (isActive) 1 else 0)
      put("avatar_color", color)
      put("created_at", System.currentTimeMillis())
    }
    return db.insertOrThrow("riders", null, cv)
  }

  fun updateRider(id: Long, name: String, isActive: Boolean) {
    val db = writableDatabase
    val cv = ContentValues().apply {
      put("name", name.trim())
      put("is_active", if (isActive) 1 else 0)
    }
    db.update("riders", cv, "id = ?", arrayOf(id.toString()))
  }

  fun getAllPresets(): List<FarePreset> {
    val db = readableDatabase
    val list = mutableListOf<FarePreset>()
    db.rawQuery(
      "SELECT id, label, amount, icon_key, is_default, sort_order FROM fare_presets ORDER BY is_default DESC, sort_order ASC, id ASC",
      null,
    ).use { cursor ->
      while (cursor.moveToNext()) {
        list.add(
          FarePreset(
            id = cursor.getLong(0),
            label = cursor.getString(1),
            amount = cursor.getDouble(2),
            iconKey = cursor.getString(3),
            isDefault = cursor.getInt(4) == 1,
            sortOrder = cursor.getInt(5),
          )
        )
      }
    }
    return list
  }

  fun insertPreset(label: String, amount: Double, iconKey: String, makeDefault: Boolean): Long {
    val db = writableDatabase
    val newId: Long
    db.beginTransaction()
    try {
      if (makeDefault) {
        val clear = ContentValues().apply { put("is_default", 0) }
        db.update("fare_presets", clear, null, null)
      }
      val nextOrder = getAllPresets().size
      val cv = ContentValues().apply {
        put("label", label.trim())
        put("amount", amount)
        put("icon_key", iconKey)
        put("is_default", if (makeDefault) 1 else 0)
        put("sort_order", nextOrder)
      }
      newId = db.insertOrThrow("fare_presets", null, cv)
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
    return newId
  }

  fun updatePreset(id: Long, label: String, amount: Double, iconKey: String, makeDefault: Boolean) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      if (makeDefault) {
        val clear = ContentValues().apply { put("is_default", 0) }
        db.update("fare_presets", clear, null, null)
      }
      val cv = ContentValues().apply {
        put("label", label.trim())
        put("amount", amount)
        put("icon_key", iconKey)
        put("is_default", if (makeDefault) 1 else 0)
      }
      db.update("fare_presets", cv, "id = ?", arrayOf(id.toString()))
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  fun setDefaultPreset(id: Long) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      val clear = ContentValues().apply { put("is_default", 0) }
      db.update("fare_presets", clear, null, null)
      val set = ContentValues().apply { put("is_default", 1) }
      db.update("fare_presets", set, "id = ?", arrayOf(id.toString()))
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  fun deletePreset(id: Long) {
    val db = writableDatabase
    db.delete("fare_presets", "id = ?", arrayOf(id.toString()))
  }

  fun getAllRides(): List<RideEntry> {
    val db = readableDatabase
    val participantsByRide = mutableMapOf<Long, MutableList<Long>>()
    db.rawQuery("SELECT ride_id, rider_id FROM ride_participants", null).use { cursor ->
      while (cursor.moveToNext()) {
        val rideId = cursor.getLong(0)
        val riderId = cursor.getLong(1)
        participantsByRide.getOrPut(rideId) { mutableListOf() }.add(riderId)
      }
    }

    val rides = mutableListOf<RideEntry>()
    db.rawQuery(
      "SELECT id, date_iso, created_at, is_solo, payer_id, amount, preset_label, note FROM rides",
      null,
    ).use { cursor ->
      while (cursor.moveToNext()) {
        val id = cursor.getLong(0)
        val payerId = cursor.getLong(4)
        val participants = participantsByRide[id]?.distinct() ?: listOf(payerId)
        rides.add(
          RideEntry(
            id = id,
            dateIso = cursor.getString(1),
            createdAtMillis = cursor.getLong(2),
            isSolo = cursor.getInt(3) == 1,
            payerId = payerId,
            participantIds = participants,
            amount = cursor.getDouble(5),
            presetLabel = cursor.getString(6),
            note = cursor.getString(7),
          )
        )
      }
    }
    return FareShareCalculator.sortRidesNewestFirst(rides)
  }

  fun upsertRide(
    existingId: Long?,
    dateIso: String,
    isSolo: Boolean,
    payerId: Long,
    participantIds: List<Long>,
    amount: Double,
    presetLabel: String,
    note: String,
  ): Long {
    val db = writableDatabase
    val normalizedParticipants =
      if (isSolo) listOf(payerId) else (participantIds + payerId).distinct()
    var savedId = existingId ?: -1L

    db.beginTransaction()
    try {
      val cv = ContentValues().apply {
        put("date_iso", dateIso)
        put("is_solo", if (isSolo) 1 else 0)
        put("payer_id", payerId)
        put("amount", amount)
        put("preset_label", presetLabel.trim())
        put("note", note.trim())
      }

      if (existingId == null) {
        cv.put("created_at", System.currentTimeMillis())
        savedId = db.insertOrThrow("rides", null, cv)
      } else {
        db.update("rides", cv, "id = ?", arrayOf(existingId.toString()))
        db.delete("ride_participants", "ride_id = ?", arrayOf(existingId.toString()))
      }

      for (riderId in normalizedParticipants) {
        val pCv = ContentValues().apply {
          put("ride_id", savedId)
          put("rider_id", riderId)
        }
        db.insertWithOnConflict(
          "ride_participants",
          null,
          pCv,
          SQLiteDatabase.CONFLICT_IGNORE,
        )
      }

      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
    return savedId
  }

  fun deleteRide(rideId: Long) {
    val db = writableDatabase
    db.delete("rides", "id = ?", arrayOf(rideId.toString()))
  }

  companion object {
    private const val DATABASE_NAME = "fareshare.db"
    private const val DATABASE_VERSION = 1

    // Blue and green avatar palette
    val AVATAR_PALETTE = listOf(
      0xFF3B6FD8L, // Strawberry Milk Pink
      0xFF2E8B6EL,
      0xFF1E88A8L,
      0xFF5468C9L,
      0xFF3A9D8FL,
      0xFF2F6690L,
      0xFF4A90C2L,
      0xFF3E7F5BL,
    )
  }
}
