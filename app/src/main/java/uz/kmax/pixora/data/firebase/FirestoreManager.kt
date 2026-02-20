package uz.kmax.pixora.data.firebase

import com.google.firebase.firestore.*
import kotlinx.coroutines.tasks.await

/**
 * Pixora uchun 100% PROFESSIONAL Firestore Manager
 * - Generic (Type-safe)
 * - CRUD
 * - Query
 * - Pagination
 * - Increment / Transaction
 * - Coroutine + Result
 */
object FirestoreManager {

    val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    /* =========================
       CREATE (TYPE SAFE)
       ========================= */
    suspend fun <T : Any> create(
        collection: String,
        documentId: String,
        data: T
    ): Result<Unit> = runCatching {
        db.collection(collection)
            .document(documentId)
            .set(data)
            .await()
    }

    /* =========================
       READ (TYPE SAFE)
       ========================= */
    suspend inline fun <reified T : Any> read(
        collection: String,
        documentId: String
    ): Result<T> = runCatching {
        val snapshot = db.collection(collection)
            .document(documentId)
            .get()
            .await()

        snapshot.toObject(T::class.java)
            ?: throw Exception("Document not found")
    }

    /* =========================
       READ ALL (COLLECTION)
       ========================= */
    suspend inline fun <reified T : Any> readAll(
        collection: String
    ): Result<List<T>> = runCatching {
        db.collection(collection)
            .get()
            .await()
            .toObjects(T::class.java)
    }

    /* =========================
       QUERY (FILTER + LIMIT)
       ========================= */
    suspend inline fun <reified T : Any> query(
        collection: String,
        field: String,
        value: Any,
        limit: Long = 20
    ): Result<List<T>> = runCatching {
        db.collection(collection)
            .whereEqualTo(field, value)
            .limit(limit)
            .get()
            .await()
            .toObjects(T::class.java)
    }

    /* =========================
       PAGINATION
       ========================= */
    suspend inline fun <reified T : Any> paginate(
        collection: String,
        orderBy: String,
        lastSnapshot: DocumentSnapshot?,
        limit: Long = 20
    ): Result<Pair<List<T>, DocumentSnapshot?>> = runCatching {
        var query = db.collection(collection)
            .orderBy(orderBy)
            .limit(limit)

        if (lastSnapshot != null) {
            query = query.startAfter(lastSnapshot)
        }

        val snapshot = query.get().await()
        val newLast = snapshot.documents.lastOrNull()

        snapshot.toObjects(T::class.java) to newLast
    }

    /* =========================
       UPDATE (MERGE)
       ========================= */
    suspend fun update(
        collection: String,
        documentId: String,
        data: Map<String, Any>
    ): Result<Unit> = runCatching {
        db.collection(collection)
            .document(documentId)
            .set(data, SetOptions.merge())
            .await()
    }

    /* =========================
       INCREMENT (COIN / XP)
       ========================= */
    suspend fun increment(
        collection: String,
        documentId: String,
        field: String,
        value: Long
    ): Result<Unit> = runCatching {
        db.collection(collection)
            .document(documentId)
            .update(field, FieldValue.increment(value))
            .await()
    }

    /* =========================
       TRANSACTION (SAFE UPDATE)
       ========================= */
    suspend fun transaction(
        collection: String,
        documentId: String,
        block: (DocumentSnapshot) -> Map<String, Any>
    ): Result<Unit> = runCatching {
        val ref = db.collection(collection).document(documentId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(ref)
            val updateData = block(snapshot)
            transaction.set(ref, updateData, SetOptions.merge())
        }.await()
    }

    /* =========================
       DELETE
       ========================= */
    suspend fun delete(
        collection: String,
        documentId: String
    ): Result<Unit> = runCatching {
        db.collection(collection)
            .document(documentId)
            .delete()
            .await()
    }
}
