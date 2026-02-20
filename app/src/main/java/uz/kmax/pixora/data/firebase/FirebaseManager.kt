package uz.kmax.pixora.data.firebase

import android.util.Log
import com.google.firebase.database.*
import uz.kmax.pixora.domain.level.LevelData
import kotlin.collections.count

class FirebaseManager() {

    private val database = FirebaseDatabase.getInstance().getReference("Pixora")

    // Bir martalik ma'lumot o'qish
    fun <T> readData(path: String, clazz: Class<T>, onComplete: (T?, String?) -> Unit) {
        database.child(path).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = snapshot.getValue(clazz)
                onComplete(data, null)
            }

            override fun onCancelled(error: DatabaseError) {
                onComplete(null, error.message)
            }
        })
    }

    fun <T> writeData(path: String, data: T, onComplete: (Boolean, String?) -> Unit) {
        database.child(path).setValue(data)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { error ->
                onComplete(false, "Exception Error ${error.message}")
            }
    }

    // Real vaqtda ma'lumot qabul qilish //
    fun <T> observeList(path: String, clazz: Class<T>, onDataChange: (ArrayList<T>?) -> Unit) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = kotlin.collections.ArrayList<T>()
                for (child in snapshot.children) {
                    val item = child.getValue(clazz)
                    if (item != null) {
                        list.add(item)
                    }
                }
                onDataChange(list)
            }

            override fun onCancelled(error: DatabaseError) {
                onDataChange(null)
            }
        })
    }

    fun observeListVisibly(path: String, onDataChange: (Boolean) -> Unit) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val count = snapshot.children.count()
                if (count > 0){
                    onDataChange(true)
                }else{
                    onDataChange(false)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                onDataChange(false)
            }
        })
    }

    fun getChildCount(path: String,onDataChange: (count : Long) -> Unit) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onDataChange(snapshot.childrenCount)
            }

            override fun onCancelled(error: DatabaseError) {
                onDataChange(0)
            }
        })
    }

    fun checkUser(path : String, onDataChange: (Int, Boolean) -> Unit){
        database.child(path).addListenerForSingleValueEvent(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()){
                    onDataChange.invoke(1,true)
                }else{
                    onDataChange.invoke(2,false)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                onDataChange.invoke(3,false)
            }
        })
    }

    fun <T> createUser(path : String,data: T,onDataChange: (Boolean, String?) -> Unit){
        database.child(path).setValue(data).addOnSuccessListener {
            onDataChange.invoke(true,null)
        }.addOnFailureListener { error->
            onDataChange.invoke(false,"$error")
        }
    }

    fun getLevels(startLevel: Int, count: Int, onResult: (List<LevelData>) -> Unit) {
        database.child("Level").orderByKey()
            .startAt("Level$startLevel")
            .limitToFirst(count)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val levelList = mutableListOf<LevelData>()

                    for (levelSnapshot in snapshot.children) {
                        val levelData = levelSnapshot.getValue(LevelData::class.java)
                        levelData?.let { levelList.add(it) }
                    }
                    onResult(levelList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseData", "Xato: ${error.message}")
                    onResult(emptyList())
                }
            })
    }
}
