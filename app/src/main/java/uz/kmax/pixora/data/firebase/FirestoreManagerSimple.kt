package uz.kmax.pixora.data.firebase

import com.google.firebase.firestore.FirebaseFirestore

object FirestoreManagerSimple {
    private val db = FirebaseFirestore.getInstance()

    /* 1. MA'LUMOT QO'SHISH (CREATE) */
    fun saveData(collection: String, docId: String, data: Any, onComplete: (Boolean) -> Unit) {
        db.collection(collection)
            .document(docId)
            .set(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    /* 2. MA'LUMOTNI O'QISH (READ) */
    fun <T> getData(collection: String, docId: String, clazz: Class<T>, onSuccess: (T?) -> Unit) {
        db.collection(collection)
            .document(docId)
            .get()
            .addOnSuccessListener { snapshot ->
                val result = snapshot.toObject(clazz)
                onSuccess(result)
            }
            .addOnFailureListener {
                onSuccess(null)
            }
    }

    /* 3. MA'LUMOTNI O'CHIRISH (DELETE) */
    fun deleteData(collection: String, docId: String, onComplete: (Boolean) -> Unit) {
        db.collection(collection)
            .document(docId)
            .delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    /* 4. RO'YXATNI O'QISH (GET ALL) */
    fun <T> getAllData(collection: String, clazz: Class<T>, onSuccess: (List<T>) -> Unit) {
        db.collection(collection)
            .get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.toObjects(clazz)
                onSuccess(list)
            }
            .addOnFailureListener {
                onSuccess(emptyList())
            }
    }
}