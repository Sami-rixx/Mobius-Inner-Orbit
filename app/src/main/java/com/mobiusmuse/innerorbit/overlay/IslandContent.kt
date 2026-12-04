package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.content.ContentSelection

/** Display projection only; domain identity/favourites/storage never enter the drawing/input code. */
internal data class IslandContent(val shortText: String, val text: String, val collectionName: String) {
    companion object {
        fun from(context: Context, selection: ContentSelection): IslandContent {
            val affirmation = selection.affirmation
            return if (affirmation != null) IslandContent(affirmation.shortText, affirmation.text,
                checkNotNull(selection.collection).name)
            else IslandContent(context.getString(R.string.no_matching_thought_short),
                context.getString(R.string.no_matching_thought),
                selection.collection?.name ?: context.getString(R.string.app_name))
        }
    }
}
