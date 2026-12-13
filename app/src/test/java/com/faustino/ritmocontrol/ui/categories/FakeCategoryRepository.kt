package com.faustino.ritmocontrol.ui.categories

import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.CategoryRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCategoryRepository : CategoryRepository {

    private val categories = MutableStateFlow<List<Category>>(emptyList())

    val created = mutableListOf<Category>()
    val updated = mutableListOf<Category>()
    val archivedChanges = mutableListOf<Pair<UUID, Boolean>>()

    fun setCategories(value: List<Category>) {
        categories.value = value
    }

    override fun observeActive(): Flow<List<Category>> =
        categories.map { list ->
            list.filterNot { it.isArchived }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }

    override fun observeAll(): Flow<List<Category>> =
        categories.map { list ->
            list.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }

    override suspend fun getById(id: UUID): Category? =
        categories.value.firstOrNull { it.id == id }

    override suspend fun create(name: String, color: Long): Category {
        val category = Category(
            id = UUID.randomUUID(),
            name = name,
            color = color
        )
        created += category
        categories.value = categories.value + category
        return category
    }

    override suspend fun update(category: Category) {
        updated += category
        categories.value = categories.value.map {
            if (it.id == category.id) category else it
        }
    }

    override suspend fun setArchived(id: UUID, isArchived: Boolean) {
        archivedChanges += id to isArchived
        categories.value = categories.value.map {
            if (it.id == id) it.copy(isArchived = isArchived) else it
        }
    }
}
