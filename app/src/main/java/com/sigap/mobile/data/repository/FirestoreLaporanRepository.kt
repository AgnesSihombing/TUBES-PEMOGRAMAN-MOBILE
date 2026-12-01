package com.sigap.mobile.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.sigap.mobile.data.model.LaporanDto
import com.sigap.mobile.data.model.LaporanStatus
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class FirestoreLaporanRepository(
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : LaporanRepository {

    private val col = db.collection("laporan")

    override suspend fun buatLaporan(laporan: LaporanDto): Result<String> = runCatching {
        val doc = col.document()
        val data = laporan.copy(
            id = doc.id,
            status = LaporanStatus.MenungguVerifikasi.name,
            tanggal = System.currentTimeMillis()
        )
        doc.set(data).await()
        doc.id
    }


    override suspend fun getLaporanSaya(uid: String): Result<List<LaporanDto>> = runCatching {
        col.whereEqualTo("idPelapor", uid).get().await()
            .toObjects(LaporanDto::class.java)
            .sortedByDescending { it.tanggal }
    }

    override suspend fun getSemuaLaporan(status: LaporanStatus?): Result<List<LaporanDto>> = runCatching {
        val query = if (status == null) col else col.whereEqualTo("status", status.name)
        query.get().await()
            .toObjects(LaporanDto::class.java)
            .sortedByDescending { it.tanggal }
    }

    override suspend fun getLaporan(id: String): Result<LaporanDto?> = runCatching {
        col.document(id).get().await().toObject(LaporanDto::class.java)
    }

    override suspend fun updateStatus(
        id: String,
        status: LaporanStatus,
        tanggapan: String,
        alasanPenolakan: String,
        prioritas: String?
    ): Result<Unit> = runCatching {
        val data = mutableMapOf<String, Any>(
            "status" to status.name,
            "tanggapan" to tanggapan,
            "alasanPenolakan" to alasanPenolakan
        )
        if (prioritas != null) data["prioritas"] = prioritas
        col.document(id).update(data).await()
        Unit
    }
}

// Pengganti await() supaya tidak perlu menambah dependency di Gradle.
private suspend fun <T> Task<T>.await(): T = suspendCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}

