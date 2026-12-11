package com.arrazyfathan.kbbi.feature.home.data

import com.arrazyfathan.kbbi.core.domain.model.AppResult
import com.arrazyfathan.kbbi.core.domain.model.DataError
import com.arrazyfathan.kbbi.feature.home.data.mapper.toDomain
import com.arrazyfathan.kbbi.feature.home.data.mapper.toEntity
import com.arrazyfathan.kbbi.feature.home.data.mapper.toHistoryModels
import com.arrazyfathan.kbbi.feature.home.data.mapper.toWordEntities
import com.arrazyfathan.kbbi.feature.home.data.source.local.WordLocalDataSource
import com.arrazyfathan.kbbi.feature.home.data.source.local.entity.ListWordEntity
import com.arrazyfathan.kbbi.feature.home.data.source.remote.TopWordsRemoteDataSource
import com.arrazyfathan.kbbi.feature.home.data.source.remote.WordRemoteDataSource
import com.arrazyfathan.kbbi.feature.home.domain.model.HistoryModel
import com.arrazyfathan.kbbi.feature.home.domain.model.ListWordModel
import com.arrazyfathan.kbbi.feature.home.domain.model.TopWordModel
import com.arrazyfathan.kbbi.feature.home.domain.model.TranslateModel
import com.arrazyfathan.kbbi.feature.home.domain.model.WordModel
import com.arrazyfathan.kbbi.feature.home.domain.repository.BookmarkRepository
import com.arrazyfathan.kbbi.feature.home.domain.repository.SearchHistoryRepository
import com.arrazyfathan.kbbi.feature.home.domain.repository.TopWordsRepository
import com.arrazyfathan.kbbi.feature.home.domain.repository.TranslateRepository
import com.arrazyfathan.kbbi.feature.home.domain.repository.WordSearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

/**
 * Created by Ar Razy Fathan Rabbani on 17/03/23.
 */
class WordRepository(
    private val remoteDataSource: WordRemoteDataSource,
    private val topWordsRemoteDataSource: TopWordsRemoteDataSource,
    private val localDataSource: WordLocalDataSource,
) : WordSearchRepository,
    BookmarkRepository,
    SearchHistoryRepository,
    TranslateRepository,
    TopWordsRepository {
    override suspend fun getMeaningOfWord(word: String): AppResult<ListWordModel, DataError> {
        val remoteResult = remoteDataSource.getMeaningOfWord(word)
        if (remoteResult is AppResult.Success) {
            val remoteWord = remoteResult.data
            withContext(Dispatchers.IO) {
                val existingWord =
                    localDataSource.getWord(remoteWord.word)
                        ?: word.takeIf { it != remoteWord.word }?.let { localDataSource.getWord(it) }
                localDataSource.insertWord(
                    ListWordEntity(
                        word = remoteWord.word,
                        listWords = remoteWord.listWords.toWordEntities(),
                        visitorCount = remoteWord.visitorCount,
                        isSaved = existingWord?.isSaved ?: false,
                        aiGenerated = remoteWord.aiGenerated,
                    ),
                )
            }
            return remoteResult
        }

        val cachedWord =
            withContext(Dispatchers.IO) {
                localDataSource.getWord(word) ?: localDataSource.getWord(word.lowercase())
            }

        if (cachedWord != null) {
            return AppResult.Success(cachedWord.toDomain())
        }

        return remoteResult
    }

    override suspend fun bookmarkWord(
        word: String,
        result: List<WordModel>,
        visitorCount: Int?,
        aiGenerated: Boolean,
    ): Boolean =
        withContext(Dispatchers.IO) {
            localDataSource.insertWord(
                ListWordEntity(
                    word = word,
                    listWords = result.toWordEntities(),
                    visitorCount = visitorCount,
                    isSaved = true,
                    aiGenerated = aiGenerated,
                ),
            )
            true
        }

    override suspend fun addToHistory(history: HistoryModel) =
        withContext(Dispatchers.IO) {
            return@withContext localDataSource.insertHistory(history.toEntity())
        }

    override fun getAllHistories(): Flow<List<HistoryModel>> =
        localDataSource.getAllHistories().map {
            it.toHistoryModels()
        }

    override suspend fun clearHistory() =
        withContext(Dispatchers.IO) {
            localDataSource.clearHistory()
        }

    override suspend fun deleteWord(word: String) =
        withContext(Dispatchers.IO) {
            return@withContext localDataSource.unbookmarkWord(word)
        }

    override fun checkIfWordIsSaved(word: String): Flow<Boolean> = localDataSource.checkWordIsExist(word)

    override fun getBookmarks(): Flow<List<ListWordModel>> =
        localDataSource.getSavedWords().map {
            it.map { entity -> entity.toDomain() }
        }

    override suspend fun getTranslation(word: String): AppResult<TranslateModel, DataError> =
        remoteDataSource.translate(word)

    override suspend fun getTopWords(limit: Int): AppResult<List<TopWordModel>, DataError> =
        when (val remoteResult = topWordsRemoteDataSource.getTopWords(limit)) {
            is AppResult.Success -> {
                try {
                    withContext(Dispatchers.IO) {
                        localDataSource.replaceTopWords(
                            remoteResult.data.mapIndexed { index, topWord ->
                                topWord.toEntity(position = index)
                            },
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Best-effort cache write; preserve the successful remote response.
                }
                remoteResult
            }

            is AppResult.Error -> {
                val cachedTopWords =
                    runCatching {
                        withContext(Dispatchers.IO) { localDataSource.getTopWords() }
                    }.getOrDefault(emptyList())

                if (cachedTopWords.isNotEmpty()) {
                    AppResult.Success(cachedTopWords.map { it.toDomain() })
                } else {
                    remoteResult
                }
            }
        }

    /**
     * Emits the locally cached top words immediately (offline-first), falling back to an empty list
     * when nothing is cached yet. Used to paint the UI before the network refresh completes.
     */
    override suspend fun getCachedTopWords(limit: Int): List<TopWordModel> =
        withContext(Dispatchers.IO) {
            runCatching { localDataSource.getTopWords() }
                .getOrDefault(emptyList())
                .take(limit)
                .map { it.toDomain() }
        }
}
