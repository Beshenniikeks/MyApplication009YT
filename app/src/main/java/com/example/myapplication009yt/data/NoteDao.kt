package com.example.myapplication009yt.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // CREATE - Vloží novou poznámku do databáze
    @Insert
    suspend fun insert(note: Note)

    // READ - Načte všechny poznámky a vrátí je jako Flow, které umožňuje pozorování změn
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // UPDATE - Aktualizuje existující poznámku
    @Update
    suspend fun update(note: Note)

    // Smaže konkrétní poznámku z tabulky
    @Delete
    suspend fun deleteRaw(note: Note)

    // Vymaže počítadlo autoincrement z interne tabulky sqlite_sequence
    @Query("DELETE FROM sqlite_sequence WHERE name = 'note_table'")
    suspend fun resetPrimaryKeySequence()

    // Vrátí celkový počet poznámek v databázi
    @Query("SELECT COUNT(*) FROM note_table")
    suspend fun getNoteCount(): Int

    // DELETE - Smaže poznámku a pokud nezbyla žádná, resetuje autoincrement ID na 1
    @Transaction
    suspend fun delete(note: Note) {
        deleteRaw(note)
        if (getNoteCount() == 0) {
            resetPrimaryKeySequence()
        }
    }
}
