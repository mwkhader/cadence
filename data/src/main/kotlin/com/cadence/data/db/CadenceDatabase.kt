package com.cadence.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [CycleEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CadenceDatabase : RoomDatabase() {

    abstract fun cycleDao(): CycleDao

    companion object {
        fun create(context: Context): CadenceDatabase {
            val passphrase = DatabasePassphraseManager.getOrCreatePassphrase(context)
            val factory = SupportFactory(SQLiteDatabase.getBytes(
                String(passphrase, Charsets.ISO_8859_1).toCharArray()
            ))
            // Zero passphrase from memory immediately after use
            passphrase.fill(0)

            return Room.databaseBuilder(context, CadenceDatabase::class.java, "cadence.db")
                .openHelperFactory(factory)
                .fallbackToDestructiveMigrationFrom()
                .build()
        }
    }
}
