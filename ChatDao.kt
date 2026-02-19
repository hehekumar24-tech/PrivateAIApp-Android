package com.privateai.app

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    suspend fun getAllMessages(): List<ChatEntity>

    @Insert
    suspend fun insertMessage(chat: ChatEntity)

    @Query("DELETE FROM chat_history")
    suspend fun clearChat()
}
