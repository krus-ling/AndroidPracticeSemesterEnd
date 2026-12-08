package ru.urfu.android.practice_semester_end.notes.impl.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [NoteEntity::class], version = 3, exportSchema = false)
abstract class NotesDatabase : RoomDatabase() {

    abstract fun notesDao(): NotesDao

    companion object {
        private fun migrationTo3(from: Int) = object : Migration(from, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // The photo and event-link builds each used version 2.
                val columns = db.query("PRAGMA table_info(notes)").use { cursor ->
                    val name = cursor.getColumnIndexOrThrow("name")
                    buildSet {
                        while (cursor.moveToNext()) add(cursor.getString(name))
                    }
                }
                if ("imagePath" !in columns) db.execSQL("ALTER TABLE notes ADD COLUMN imagePath TEXT")
                if ("event_id" !in columns) db.execSQL("ALTER TABLE notes ADD COLUMN event_id INTEGER")
                if ("event_title" !in columns) db.execSQL("ALTER TABLE notes ADD COLUMN event_title TEXT")
            }
        }

        fun build(context: Context): NotesDatabase =
            Room.databaseBuilder(context, NotesDatabase::class.java, "notes.db")
                .addMigrations(migrationTo3(1), migrationTo3(2))
                .build()
    }
}
