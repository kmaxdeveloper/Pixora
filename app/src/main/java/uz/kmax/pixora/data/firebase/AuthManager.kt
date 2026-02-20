package uz.kmax.pixora.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import uz.kmax.pixora.domain.user.UserData

object AuthManager {
    var db = FirebaseFirestore.getInstance().collection("users")
    fun checkAndHandleUser(
        userData: UserData,
        onResult: (UserData?,type : Int) -> Unit
    ) {
        db.document(userData.id).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val existingUser = snapshot.toObject(UserData::class.java)
                    onResult(existingUser,1)
                } else {
                    db.document(userData.id).set(userData)
                        .addOnSuccessListener { onResult(userData,1) }
                        .addOnFailureListener { onResult(null,2) }
                }
            }
            .addOnFailureListener {
                onResult(null,3) // Tarmoq yoki boshqa xato
            }
    }
}