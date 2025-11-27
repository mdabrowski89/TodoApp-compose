package com.example.todo.lib.mvi

import android.os.Parcelable
import androidx.lifecycle.viewModelScope
import com.example.todo.lib.mvi.ConflictResolver.REPLACE
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * Representation of the UI state. By convention it is implemented by data classes where each field represents the state of one UI element.
 */
interface MviViewState : Parcelable

/**
 * Alias for the function which "reduces" [MviViewState] (changes one [MviViewState] into a different one)
 */
typealias Reducer<VS> = VS.() -> VS

/**
 * Representation of an asynchronous operation with results in one or multiple UI changes.
 * Each UI change is represented by the [Reducer] which is executed on the latest [MviViewState] object.
 * Action are processed by the [MviActionsProcessor] - thanks to the usage of coroutines multiple actions can run at the same time.
 *
 * @param id - identification string of this action (can be any string)
 * @param dispatcher - dispatcher for new coroutine on which action body is invoked.
 * @param process - action body, it is invoked in new a coroutine, on a [dispatcher] and in [viewModelScope].
 * @param onConflict - specified what to do with newly emitted action if previous one is still in processing (for actions with the same [id])
 * The [Reducer]s which are emitted from the resulted flow are executed on a main thread ([Dispatchers.Main]).
 */
class Action<VS : MviViewState>(
    val id: String,
    val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    val onConflict: ConflictResolver = REPLACE,
    val process: () -> Flow<Reducer<VS>>,
)

/**
 * Only one [Action] with specific id can be processed at once. This enum specified what to do with newly emitted action if previous one is still in
 * processing (for actions with the same [Action.id])
 * - [REPLACE] - cancel the currently processed action and start the processing of new action
 * - [DROP] - continue the processing of the current action and ignore the new action
 */
enum class ConflictResolver { REPLACE, DROP }

interface SideEffect

/**
 * When added to the viewState this object allows to force emission of new viewState (or recomposition if Jetpack Compose is uses)
 * simply by creating new instance of this object. Internally it generates a random UUID which ensure that new instance
 * of a viewState (or any other object) will always be different then the previous one.
 */
@JvmInline
@Parcelize
value class RefreshEvent(val value: UUID = UUID.randomUUID()) : Parcelable
