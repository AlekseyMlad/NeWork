//package ru.netology.nework.util
//
//import android.graphics.Rect
//import android.view.View
//import androidx.recyclerview.widget.RecyclerView
//
//class OverlapItemDecoration(private val overlapWidth: Int) : RecyclerView.ItemDecoration() {
//    override fun getItemOffsets(
//        outRect: Rect,
//        view: View,
//        parent: RecyclerView,
//        state: RecyclerView.State
//    ) {
//        val itemPosition = parent.getChildAdapterPosition(view)
//        if (itemPosition == RecyclerView.NO_POSITION) {
//            return
//        }
//
//        if (itemPosition > 0) {
//            outRect.left = -overlapWidth
//        }
//    }
//}