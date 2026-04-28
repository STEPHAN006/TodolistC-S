package com.stephan.todoappcs.data.local

import android.content.Context
import androidx.room.*
import com.stephan.todoappcs.data.model.Tache
import com.stephan.todoappcs.data.model.Priorite

// TypeConverter : convertit Priorite (enum) ↔ String pour SQLite
class Converters {
    @TypeConverter
    fun fromPriorite(priorite: Priorite): String = priorite.name

    @TypeConverter
    fun toPriorite(value: String): Priorite = Priorite.valueOf(value)
}

@Database(
    entities = [Tache::class],      // toutes les @Entity du projet
    version = 1,                    // incrémenter si on modifie le schéma
    exportSchema = false            // désactiver pour simplifier (cours uniquement)
)
@TypeConverters(Converters::class)  // active la conversion Priorite ↔ String
abstract class AppDatabase : RoomDatabase() {

    abstract fun tacheDao(): TacheDao

    companion object {
        @Volatile  // garantit la visibilité entre threads
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todolist_database"   // nom du fichier .db
                )
                .fallbackToDestructiveMigration() // recrée si version++
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
