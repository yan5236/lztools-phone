package com.slcatwujian.lztools.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoritesViewModel(private val context: Context) : ViewModel() {
    
    private val sharedPreferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    
    private val _favoriteTools = MutableStateFlow<Set<String>>(emptySet())
    val favoriteTools: StateFlow<Set<String>> = _favoriteTools.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    private fun loadFavorites() {
        val favorites = sharedPreferences.getStringSet("favorite_tools", emptySet()) ?: emptySet()
        _favoriteTools.value = favorites
    }
    
    fun toggleFavorite(toolId: String) {
        val currentFavorites = _favoriteTools.value.toMutableSet()
        if (currentFavorites.contains(toolId)) {
            currentFavorites.remove(toolId)
        } else {
            currentFavorites.add(toolId)
        }
        _favoriteTools.value = currentFavorites
        saveFavorites(currentFavorites)
    }
    
    fun isFavorite(toolId: String): Boolean {
        return _favoriteTools.value.contains(toolId)
    }
    
    fun removeFavorite(toolId: String) {
        val currentFavorites = _favoriteTools.value.toMutableSet()
        currentFavorites.remove(toolId)
        _favoriteTools.value = currentFavorites
        saveFavorites(currentFavorites)
    }
    
    private fun saveFavorites(favorites: Set<String>) {
        sharedPreferences.edit()
            .putStringSet("favorite_tools", favorites)
            .apply()
    }
    
    companion object {
        fun Factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FavoritesViewModel(context)
            }
        }
    }
}