package com.istarvin.skinscriptinstaller.domain

import com.istarvin.skinscriptinstaller.data.catalog.HeroCatalogFallbackAssetDataSource
import com.istarvin.skinscriptinstaller.data.network.api.HeroApiService
import com.istarvin.skinscriptinstaller.data.network.dto.HeroCatalogItem
import com.istarvin.skinscriptinstaller.data.network.dto.toHeroCatalogItems
import com.istarvin.skinscriptinstaller.data.repository.ScriptRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FetchHeroCatalogUseCase @Inject constructor(
    private val heroApiService: HeroApiService,
    private val repository: ScriptRepository,
    private val heroCatalogFallbackAssetDataSource: HeroCatalogFallbackAssetDataSource
) {
    suspend fun execute(): Result<Int> = runCatching {
        val items = fetchRemoteItemsOrFallback()
        repository.syncHeroCatalog(items)
        items.size
    }

    private suspend fun fetchRemoteItemsOrFallback(): List<HeroCatalogItem> {
        return try {
            val response = heroApiService.getHeroes(size = 1000)
            response.toHeroCatalogItems()
        } catch (error: Exception) {
            if (repository.getCatalogHeroCount() != 0) {
                throw error
            }
            val fallbackItems = heroCatalogFallbackAssetDataSource.loadItems()
            if (fallbackItems.isEmpty()) {
                throw error
            }
            fallbackItems
        }
    }
}
