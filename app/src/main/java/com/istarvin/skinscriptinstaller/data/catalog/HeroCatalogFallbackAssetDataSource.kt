package com.istarvin.skinscriptinstaller.data.catalog

import android.content.Context
import com.google.gson.Gson
import com.istarvin.skinscriptinstaller.data.network.dto.HeroCatalogItem
import com.istarvin.skinscriptinstaller.data.network.dto.HeroCatalogResponse
import com.istarvin.skinscriptinstaller.data.network.dto.toHeroCatalogItems
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val FALLBACK_ASSET_FILE_NAME = "heroes_fallback.json"

@Singleton
class HeroCatalogFallbackAssetDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val gson = Gson()

    fun loadItems(): List<HeroCatalogItem> {
        val json = context.assets.open(FALLBACK_ASSET_FILE_NAME)
            .bufferedReader()
            .use { it.readText() }

        val response = gson.fromJson(json, HeroCatalogResponse::class.java)
        return response?.toHeroCatalogItems().orEmpty()
    }
}
