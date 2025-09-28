package com.example.chat.data

import android.content.Context
import com.example.chat.db.AppDatabase
import com.example.chat.db.MessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(ctx: Context) {
    private val dao = AppDatabase.get(ctx).messages()

    val history: Flow<List<MessageEntity>> = dao.all()

    suspend fun add(role: String, text: String) =
        dao.insert(MessageEntity(role = role, text = text))

    suspend fun clear() = dao.clear()
}
