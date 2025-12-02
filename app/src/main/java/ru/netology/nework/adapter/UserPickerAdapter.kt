package ru.netology.nework.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.databinding.ItemUserBinding
import ru.netology.nework.dto.UserResponse
import ru.netology.nework.util.loadAvatar

class UserPickerAdapter(
    private val onUserInteractionListener: OnUserInteractionListener,
) : ListAdapter<UserResponse, UserPickerAdapter.UserPickerViewHolder>(UserPickerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserPickerViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserPickerViewHolder(binding, onUserInteractionListener)
    }

    override fun onBindViewHolder(holder: UserPickerViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class UserPickerViewHolder(
        private val binding: ItemUserBinding,
        private val onUserInteractionListener: OnUserInteractionListener,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: UserResponse) {
            binding.apply {
                login.text = user.login
                name.text = user.name
                avatar.loadAvatar(user.avatar)
                checkbox.visibility = View.VISIBLE // Make checkbox visible
                checkbox.isChecked = onUserInteractionListener.isUserSelected(user.id)

                root.setOnClickListener {
                    onUserInteractionListener.onUserClicked(user)
                }

                checkbox.setOnClickListener {
                    onUserInteractionListener.onUserClicked(user)
                }
            }
        }
    }

    interface OnUserInteractionListener {
        fun onUserClicked(user: UserResponse)
        fun isUserSelected(userId: Long): Boolean
    }
}

class UserPickerDiffCallback : DiffUtil.ItemCallback<UserResponse>() {
    override fun areItemsTheSame(oldItem: UserResponse, newItem: UserResponse): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: UserResponse, newItem: UserResponse): Boolean {
        return oldItem == newItem
    }
}
