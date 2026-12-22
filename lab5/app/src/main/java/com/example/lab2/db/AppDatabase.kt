package com.example.lab2.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PlanetEntity::class, CharacterEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planetDao(): PlanetDao
    abstract fun characterDao(): CharacterDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(database: AppDatabase) {
            val planetDao = database.planetDao()
            val charDao = database.characterDao()

            if (planetDao.getCount() == 0) {
                val p1 = PlanetEntity(id = 1, name = "Tatooine", climate = "Arid")
                val p2 = PlanetEntity(id = 2, name = "Naboo", climate = "Temperate")
                val p3 = PlanetEntity(id = 3, name = "Coruscant", climate = "Temperate")
                val p4 = PlanetEntity(id = 4, name = "Kamino", climate = "Ocean")
                val p5 = PlanetEntity(id = 5, name = "Geonosis", climate = "Arid")
                val p6 = PlanetEntity(id = 6, name = "Hoth", climate = "Frozen")
                val p7 = PlanetEntity(id = 7, name = "Endor", climate = "Forest")

                planetDao.insertPlanet(p1)
                planetDao.insertPlanet(p2)
                planetDao.insertPlanet(p3)
                planetDao.insertPlanet(p4)
                planetDao.insertPlanet(p5)
                planetDao.insertPlanet(p6)
                planetDao.insertPlanet(p7)

                charDao.insertCharacter(CharacterEntity(name = "Luke Skywalker", species = "Human", planetId = 1))
                charDao.insertCharacter(CharacterEntity(name = "Darth Vader", species = "Human", planetId = 1))
                charDao.insertCharacter(CharacterEntity(name = "Obi-Wan Kenobi", species = "Human", planetId = null))
                charDao.insertCharacter(CharacterEntity(name = "Yoda", species = "Unknown", planetId = null))
                charDao.insertCharacter(CharacterEntity(name = "Padmé Amidala", species = "Human", planetId = 2))
                charDao.insertCharacter(CharacterEntity(name = "Boba Fett", species = "Human", planetId = 4))
            }
        }
    }
}
