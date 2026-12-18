package dev.japt.framedate.data

import android.content.Context
import dev.japt.framedate.domain.BatchUndoSnapshot
import dev.japt.framedate.domain.UndoSnapshotSerializer

class UndoHistoryRepository(context: Context) {

    private val prefs = context.getSharedPreferences("framedate_undo", Context.MODE_PRIVATE)

    fun loadLast(): BatchUndoSnapshot? {
        val raw = prefs.getString(KEY_LAST_SNAPSHOT, "").orEmpty()
        return UndoSnapshotSerializer.deserialize(raw)
    }

    fun saveLast(snapshot: BatchUndoSnapshot) {
        prefs.edit().putString(KEY_LAST_SNAPSHOT, UndoSnapshotSerializer.serialize(snapshot)).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_LAST_SNAPSHOT).apply()
    }

    companion object {
        private const val KEY_LAST_SNAPSHOT = "last_batch_snapshot_v1"
    }
}
