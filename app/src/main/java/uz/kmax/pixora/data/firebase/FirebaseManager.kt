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
    fun <T> observeList(path: String, clazz: Class<T>, onDataChange: (ArrayList<T>?) -> Unit): ValueEventListener {
        val listener = object : ValueEventListener {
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
        }
        database.child(path).addValueEventListener(listener)
        return listener
    }

    fun observeListVisibly(path: String, onDataChange: (Boolean) -> Unit): ValueEventListener {
        val listener = object : ValueEventListener {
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
        }
        database.child(path).addValueEventListener(listener)
        return listener
    }

    fun getChildCount(path: String, onDataChange: (count : Long) -> Unit): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onDataChange(snapshot.childrenCount)
            }

            override fun onCancelled(error: DatabaseError) {
                onDataChange(0)
            }
        }
        database.child(path).addValueEventListener(listener)
        return listener
    }

    fun removeListener(path: String, listener: ValueEventListener) {
        database.child(path).removeEventListener(listener)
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
        database.child("Level").orderByChild("level")
            .startAt(startLevel.toDouble())
            .limitToFirst(count)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val levelList = mutableListOf<LevelData>()
                    for (levelSnapshot in snapshot.children) {
                        val levelData = levelSnapshot.getValue(LevelData::class.java)
                        if (levelData != null) {
                            // Agar bazada level maydoni bo'lmasa, key dan olishga harakat qilamiz
                            if (levelData.level == 0) {
                                val keyLevel = levelSnapshot.key?.replace("Level", "")?.toIntOrNull()
                                if (keyLevel != null) levelData.level = keyLevel
                            }
                            levelList.add(levelData)
                        }
                    }
                    // Darajalar raqami bo'yicha tartiblanganligiga ishonch hosil qilamiz
                    levelList.sortBy { it.level }
                    onResult(levelList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseData", "Xato: ${error.message}")
                    onResult(emptyList())
                }
            })
    }

    fun addCoinsTransaction(userId: String, amount: Int, onComplete: (Boolean, Long?) -> Unit) {
        val coinsRef = database.child("Users").child(userId).child("coins")
        coinsRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                val value = currentData.value
                val currentCoins = when (value) {
                    is Long -> value
                    is Int -> value.toLong()
                    is Number -> value.toLong()
                    else -> 0L
                }
                currentData.value = currentCoins + amount
                return Transaction.success(currentData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (error != null) {
                    onComplete(false, null)
                } else {
                    onComplete(committed, currentData?.getValue(Long::class.java))
                }
            }
        })
    }
}
