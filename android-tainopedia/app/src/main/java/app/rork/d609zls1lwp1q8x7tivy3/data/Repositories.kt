package app.rork.d609zls1lwp1q8x7tivy3.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The one door to content. The shared backend replaces [SampleContentRepository] behind it. */
interface ContentRepository {
    suspend fun load(): Catalog
}

class SampleContentRepository : ContentRepository {
    override suspend fun load(): Catalog = SampleContent.catalog
}

interface BookmarkRepository {
    /** Keys in the form TYPE:id, oldest first. */
    val saved: StateFlow<List<String>>
    fun toggle(key: String)
}

/** Bookmarks live on this phone only and need no account. */
class LocalBookmarkRepository(context: Context) : BookmarkRepository {
    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(prefs.getString(KEY, null)?.split('\n')?.filter { it.isNotBlank() }.orEmpty())
    override val saved = state.asStateFlow()

    override fun toggle(key: String) {
        state.update { if (key in it) it - key else it + key }
        prefs.edit { putString(KEY, state.value.joinToString("\n")) }
    }

    private companion object { const val KEY = "saved_items" }
}

object LanguagePreference {
    private const val FILE = "settings"
    private const val KEY = "language"
    /** "en", "es", or null to follow the phone. */
    fun get(context: Context): String? = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
    fun set(context: Context, language: String?) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit { putString(KEY, language) }
}
