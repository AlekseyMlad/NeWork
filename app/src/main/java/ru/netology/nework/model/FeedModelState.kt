package ru.netology.nework.model

import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.error.AppError

data class FeedModelState(
    val items: List<DisplayableItem> = emptyList(),
    val loading: Boolean = false,
    val error: AppError? = null,
    val empty: Boolean = false,
)
