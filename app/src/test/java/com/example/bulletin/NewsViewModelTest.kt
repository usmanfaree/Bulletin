
package com.example.bulletin

import com.example.bulletin.repository.NewsRepository
import com.example.bulletin.viewmodels.NewsViewModel
import com.example.bulletin.utils.Resource
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class NewsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: NewsRepository
    private lateinit var viewModel: NewsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk(relaxed = true)
        viewModel = NewsViewModel(repository)
    }

    @Test
    fun test_loading_state() = runTest {

        every {
            repository.getBreakingNews(any(), any())
        } returns flowOf(Resource.Loading())

        viewModel.getNews("general", "key")

        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.newsState.value

        assertTrue(result is Resource.Loading)
    }

    @Test
    fun test_error_state() = runTest {

        every {
            repository.getBreakingNews(any(), any())
        } returns flowOf(Resource.Error("Something went wrong"))

        viewModel.getNews("general", "key")

        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.newsState.value

        assertTrue(result is Resource.Error)
    }

    @Test
    fun test_success_state() = runTest {

        every {
            repository.getBreakingNews(any(), any())
        } returns flowOf(Resource.Success(emptyList()))

        viewModel.getNews("general", "key")

        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.newsState.value

        assertTrue(result is Resource.Success)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
