package com.japt.metashift.data

import android.content.Context
import com.japt.metashift.domain.BatchUndoSnapshot
import com.japt.metashift.domain.UndoSnapshotSerializer

class UndoHistoryRepository(context: Context) {

    private val prefs = context.getSharedPreferences("metashift_undo", Context.MODE_PRIVATE)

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
