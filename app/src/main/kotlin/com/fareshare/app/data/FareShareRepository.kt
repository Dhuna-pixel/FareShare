package com.fareshare.app.data

import android.content.Context
import com.fareshare.app.model.FareShareSnapshot
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

interface FareShareRepository {
  val snapshot: StateFlow<FareShareSnapshot>

  suspend fun refresh()
  suspend fun addRider(name: String, isActive: Boolean = true): Long
  suspend fun updateRider(id: Long, name: String, isActive: Boolean)
  suspend fun addPreset(label: String, amount: Double, iconKey: String, makeDefault: Boolean): Long
  suspend fun updatePreset(
    id: Long,
    label: String,
    amount: Double,
    iconKey: String,
    makeDefault: Boolean,
  )
  suspend fun setDefaultPreset(id: Long)
  suspend fun deletePreset(id: Long)
  suspend fun saveRide(
    existingId: Long? = null,
    dateIso: String,
    isSolo: Boolean,
    payerId: Long,
    participantIds: List<Long>,
    amount: Double,
    presetLabel: String,
    note: String,
  ): Long
  suspend fun deleteRide(rideId: Long)
}

class SqliteFareShareRepository(
  context: Context,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : FareShareRepository {

  private val database = FareShareDatabase(context.applicationContext)
  private val _snapshot = MutableStateFlow(FareShareSnapshot())
  override val snapshot: StateFlow<FareShareSnapshot> = _snapshot.asStateFlow()

  private fun readSnapshotSync(): FareShareSnapshot {
    return FareShareSnapshot(
      riders = database.getAllRiders(),
      presets = database.getAllPresets(),
      rides = database.getAllRides(),
    )
  }

  override suspend fun refresh() {
    val latest = withContext(ioDispatcher) { readSnapshotSync() }
    _snapshot.value = latest
  }

  override suspend fun addRider(name: String, isActive: Boolean): Long = withContext(ioDispatcher) {
    val id = database.insertRider(name, isActive)
    _snapshot.value = readSnapshotSync()
    id
  }

  override suspend fun updateRider(id: Long, name: String, isActive: Boolean) =
    withContext(ioDispatcher) {
      database.updateRider(id, name, isActive)
      _snapshot.value = readSnapshotSync()
    }

  override suspend fun addPreset(
    label: String,
    amount: Double,
    iconKey: String,
    makeDefault: Boolean,
  ): Long = withContext(ioDispatcher) {
    val id = database.insertPreset(label, amount, iconKey, makeDefault)
    _snapshot.value = readSnapshotSync()
    id
  }

  override suspend fun updatePreset(
    id: Long,
    label: String,
    amount: Double,
    iconKey: String,
    makeDefault: Boolean,
  ) = withContext(ioDispatcher) {
    database.updatePreset(id, label, amount, iconKey, makeDefault)
    _snapshot.value = readSnapshotSync()
  }

  override suspend fun setDefaultPreset(id: Long) = withContext(ioDispatcher) {
    database.setDefaultPreset(id)
    _snapshot.value = readSnapshotSync()
  }

  override suspend fun deletePreset(id: Long) = withContext(ioDispatcher) {
    database.deletePreset(id)
    _snapshot.value = readSnapshotSync()
  }

  override suspend fun saveRide(
    existingId: Long?,
    dateIso: String,
    isSolo: Boolean,
    payerId: Long,
    participantIds: List<Long>,
    amount: Double,
    presetLabel: String,
    note: String,
  ): Long = withContext(ioDispatcher) {
    val id = database.upsertRide(
      existingId = existingId,
      dateIso = dateIso,
      isSolo = isSolo,
      payerId = payerId,
      participantIds = participantIds,
      amount = amount,
      presetLabel = presetLabel,
      note = note,
    )
    _snapshot.value = readSnapshotSync()
    id
  }

  override suspend fun deleteRide(rideId: Long) = withContext(ioDispatcher) {
    database.deleteRide(rideId)
    _snapshot.value = readSnapshotSync()
  }

  companion object {
    @Volatile private var INSTANCE: SqliteFareShareRepository? = null

    fun getInstance(context: Context): SqliteFareShareRepository {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: SqliteFareShareRepository(context.applicationContext).also { INSTANCE = it }
      }
    }
  }
}
