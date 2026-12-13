package com.faustino.ritmocontrol.data.repository

import com.faustino.ritmocontrol.data.local.CategoryDao
import com.faustino.ritmocontrol.data.local.CategoryEntity
import com.faustino.ritmocontrol.data.local.toDomain
import com.faustino.ritmocontrol.data.local.toEntity
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.CategoryRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun observeActive(): Flow<List<Category>> =
        dao.observeActive().map { entities -> entities.map { it.toDomain() } }

    override fun observeAll(): Flow<List<Category>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: UUID): Category? =
        dao.getById(id)?.toDomain()

    override suspend fun create(name: String, color: Long): Category {
        val entity = CategoryEntity(
            id = UUID.randomUUID(),
            name = name,
            color = color
        )
        dao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun update(category: Category) {
        dao.update(category.toEntity())
    }

    override suspend fun setArchived(id: UUID, isArchived: Boolean) {
        dao.setArchived(id, isArchived)
    }
}
