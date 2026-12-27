package com.example.bulletin.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import com.example.bulletin.model.Article
import com.example.bulletin.repository.NewsRepository
import com.example.bulletin.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val repository: NewsRepository

) : ViewModel()


{

    private var newsJob: Job? = null
    private var searchJob: Job? = null

    private val _newsState = MutableStateFlow<Resource<List<Article>>>(Resource.Loading())
    val newsState: StateFlow<Resource<List<Article>>> = _newsState

    fun getNews(category: String, apiKey: String) {
        if (newsJob?.isActive == true) return
        newsJob=viewModelScope.launch {
            repository.getBreakingNews(category, apiKey).collect { resource ->
                _newsState.value = resource
            }
        }
    }




    fun searchArticles(query: String) {
        searchJob?.cancel()
        searchJob=viewModelScope.launch {
            repository.searchArticles(query).collect { articles ->
                _newsState.value = Resource.Success(articles)
            }
        }
    }

}