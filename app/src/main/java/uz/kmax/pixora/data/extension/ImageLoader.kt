package uz.kmax.pixora.data.extension

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.firebase.Firebase
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.storage

object ImageLoader {
    fun loadImage(path: String,imageName : String, onImageLoaded: (Bitmap?) -> Unit) {
        val storage = Firebase.storage.getReference("Pixora")
        val imageRef: StorageReference =
            storage.child(path).child(imageName)

        imageRef.getBytes(1024 * 1024)
            .addOnSuccessListener { image ->
                onImageLoaded(BitmapFactory.decodeByteArray(
                    image,
                    0,
                    image.size
                ))
            }
    }
}