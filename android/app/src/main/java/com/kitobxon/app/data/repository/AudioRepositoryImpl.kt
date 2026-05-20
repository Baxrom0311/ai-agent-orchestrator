package com.kitobxon.app.data.repository

import com.kitobxon.app.data.api.AudioApi
import com.kitobxon.app.data.api.BaseUrlProvider
import com.kitobxon.app.data.api.dto.AudioProgressUpdateDto
import com.kitobxon.app.data.mapper.toDomain
import com.kitobxon.app.domain.model.AudioMetadata
import com.kitobxon.app.domain.repository.AudioRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val audioApi: AudioApi,
    private val baseUrlProvider: BaseUrlProvider,
) : AudioRepository {

    override suspend fun metadata(bookId: Long): Result<AudioMetadata> = runCatching {
        audioApi.metadata(bookId).toDomain(streamUrl = streamUrl(bookId))
    }

    override suspend fun loadProgress(bookId: Long): Result<Double> = runCatching {
        audioApi.progress(bookId).positionSeconds
    }

    override suspend fun saveProgress(bookId: Long, positionSeconds: Double): Result<Unit> =
        runCatching { audioApi.saveProgress(bookId, AudioProgressUpdateDto(positionSeconds)); Unit }

    override fun streamUrl(bookId: Long): String =
        "${baseUrlProvider.url}books/$bookId/audio/stream"
}
