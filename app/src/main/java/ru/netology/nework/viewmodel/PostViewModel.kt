package ru.netology.nework.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ru.netology.nework.dto.Post
import ru.netology.nework.dto.PostItem
import ru.netology.nework.repository.PostRepository
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(
    repository: PostRepository
) : BaseViewModel<Post, PostRepository>(repository, { PostItem(post = it) })
