package ru.netology.nework.util

import android.widget.ImageView
import coil.load
import coil.transform.CircleCropTransformation
import ru.netology.nework.R

fun ImageView.loadAvatar(url: String?) {
    load(url) {
        placeholder(R.drawable.ic_account)
        error(R.drawable.ic_account)
        transformations(CircleCropTransformation())
    }
}
