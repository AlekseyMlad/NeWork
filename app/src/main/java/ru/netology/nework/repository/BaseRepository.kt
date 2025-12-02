package ru.netology.nework.repository

import retrofit2.Response
import ru.netology.nework.util.processResponse

abstract class BaseRepository {

    protected suspend fun <T, E> fetchAndCacheAll(
        apiCall: suspend () -> Response<List<T>>,
        daoInsert: suspend (List<E>) -> Unit,
        mapper: (List<T>) -> List<E>
    ) {
        val body = processResponse(apiCall)
        if (body.isNotEmpty()) {
            daoInsert(mapper(body))
        }
    }

    protected suspend fun <T, E> fetchAndCacheSingle(
        apiCall: suspend () -> Response<T>,
        daoInsert: suspend (E) -> Unit,
        mapper: (T) -> E
    ): T {
        val body = processResponse(apiCall)
        daoInsert(mapper(body))
        return body
    }
}
