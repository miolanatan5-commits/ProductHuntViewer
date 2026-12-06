package com.natam.producthunt.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.natam.producthunt.data.ProductHuntApi
import com.natam.producthunt.data.FavoritesStore
import com.natam.producthunt.data.TokenStore

class MainViewModelFactory(
    private val tokenStore: TokenStore,
    private val api: ProductHuntApi,
    private val favoritesStore: FavoritesStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(tokenStore, api, favoritesStore) as T
    }
}
