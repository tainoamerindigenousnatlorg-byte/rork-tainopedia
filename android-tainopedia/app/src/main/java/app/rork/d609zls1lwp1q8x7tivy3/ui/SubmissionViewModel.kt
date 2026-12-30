package app.rork.d609zls1lwp1q8x7tivy3.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rork.d609zls1lwp1q8x7tivy3.data.Contribution
import app.rork.d609zls1lwp1q8x7tivy3.data.SubmissionService
import app.rork.d609zls1lwp1q8x7tivy3.data.SubmissionType
import app.rork.d609zls1lwp1q8x7tivy3.data.SubmitField
import app.rork.d609zls1lwp1q8x7tivy3.data.SubmitResult
import kotlinx.coroutines.launch
import java.util.UUID

/** Keeps what was typed through rotation, failure and the system closing the app, until the database accepts it. */
class SubmissionViewModel(private val state: SavedStateHandle, private val service: SubmissionService) : ViewModel() {
    var values by mutableStateOf<Map<String, String>>(state.get<HashMap<String, String>>("values").orEmpty()); private set
    var consent by mutableStateOf(state["consent"] ?: false); private set
    var reference by mutableStateOf(state.get<String>("reference")); private set
    var mode by mutableStateOf<String?>(null); private set
    var isSending by mutableStateOf(false); private set
    var problem by mutableStateOf<SubmitResult.Refused?>(null); private set
    var tried by mutableStateOf(state["tried"] ?: false); private set
    private var clientKey: String = state["key"] ?: newKey()

    val isDirty get() = reference == null && (consent || state.get<Boolean>("edited") == true)

    init {
        viewModelScope.launch { mode = service.mode() }
    }

    /** Fills the name of the listing the person came from, once. */
    fun prefill(title: String?) {
        if (title != null && values.isEmpty() && state.get<Boolean>("edited") != true) store(mapOf(SubmitField.TITLE.key to title))
    }

    fun edit(field: SubmitField, value: String) {
        if (isSending) return
        // A changed entry is a new one. Only an unchanged retry keeps its key.
        if (problem != null) clientKey = newKey()
        state["edited"] = true
        store(values + (field.key to value))
        problem = null
    }

    fun agree(value: Boolean) {
        if (isSending) return
        consent = value
        state["consent"] = value
    }

    fun missing(type: SubmissionType) = type.required.filter { values[it.key].isNullOrBlank() }.toSet()

    fun wrong(type: SubmissionType) = type.fields.filter { field ->
        val value = values[field.key].orEmpty()
        value.trim().length > field.max || !field.accepts(value)
    }.toSet() + listOfNotNull(SubmitField.ENDS_ON.takeIf { endsTooEarly() })

    fun endsTooEarly(): Boolean {
        val start = values[SubmitField.STARTS_ON.key].orEmpty()
        val end = values[SubmitField.ENDS_ON.key].orEmpty()
        return start.isNotEmpty() && end.isNotEmpty() && end < start
    }

    fun send(type: SubmissionType, relatedId: String?, language: String) {
        if (isSending || reference != null) return
        tried = true
        state["tried"] = true
        if (!consent || missing(type).isNotEmpty() || wrong(type).isNotEmpty()) return
        isSending = true
        problem = null
        viewModelScope.launch {
            when (val result = service.submit(Contribution(type, values, relatedId, language, clientKey))) {
                is SubmitResult.Accepted -> {
                    reference = result.reference
                    state["reference"] = result.reference
                    store(emptyMap())
                }
                is SubmitResult.Refused -> {
                    problem = result
                    if (result.code == "closed") mode = "closed"
                }
            }
            isSending = false
        }
    }

    private fun store(next: Map<String, String>) {
        values = next
        state["values"] = HashMap(next)
    }

    private fun newKey() = UUID.randomUUID().toString().also { state["key"] = it }
}
