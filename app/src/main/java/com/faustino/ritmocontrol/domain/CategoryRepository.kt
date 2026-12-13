package com.faustino.ritmocontrol.domain

import java.util.UUID
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    fun observeActive(): Flow<List<Category>>

    fun observeAll(): Flow<List<Category>>

    suspend fun getById(id: UUID): Category?

    suspend fun create(name: String, color: Long): Category

    suspend fun update(category: Category)

    suspend fun setArchived(id: UUID, isArchived: Boolean)
}
