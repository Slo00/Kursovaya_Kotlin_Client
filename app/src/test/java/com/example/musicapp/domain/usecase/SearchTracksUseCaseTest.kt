package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.Track
import com.example.musicapp.fake.FakeMusicRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchTracksUseCaseTest {

    private lateinit var repository: FakeMusicRepository
    private lateinit var useCase: SearchTracksUseCase

    @Before
    fun setUp() {
        repository = FakeMusicRepository().apply {
            tracks.add(Track(id = 1, title = "Sunrise", artist = "Demo"))
            tracks.add(Track(id = 2, title = "Sunset", artist = "Demo"))
            tracks.add(Track(id = 3, title = "Night Drive", artist = "Demo"))
        }
        useCase = SearchTracksUseCase(repository)
    }

    @Test
    fun `blank query returns empty list without hitting repository`() = runTest {
        val result = useCase("   ")
        assertTrue(result.isSuccess)
        assertEquals(emptyList<Track>(), result.getOrNull())
    }

    @Test
    fun `query filters tracks by title`() = runTest {
        val result = useCase("sun")
        assertTrue(result.isSuccess)
        assertEquals(listOf(1L, 2L), result.getOrNull()?.map { it.id })
    }

    @Test
    fun `repository failure is propagated`() = runTest {
        repository.shouldFail = true
        val result = useCase("sun")
        assertTrue(result.isFailure)
    }
}
