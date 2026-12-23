package app.finalrun.android.action

/** The parts of a focused input field that clearing needs; lets the logic run in JVM tests. */
interface ClearableField {
    /** Re-reads the field from the app; false when it no longer exists. */
    fun refresh(): Boolean
    val isEditable: Boolean
    val isShowingHint: Boolean
    val text: String?
    fun selectAll(): Boolean
}

/**
 * Lives in `main` rather than beside the driver in `androidTest` because JVM
 * unit tests cannot see `androidTest` sources.
 */
class TextFieldClearer(private val pressBackspace: (count: Int) -> Unit) {

    /**
     * Empties [field]. An explicit [eraseCount] means "delete exactly this many
     * characters", so it always takes the backspace path.
     */
    fun clear(field: ClearableField?, eraseCount: Int? = null) {
        if (eraseCount != null) {
            pressBackspace(eraseCount)
            return
        }
        if (field == null || !clearBySelection(field)) {
            pressBackspace(FALLBACK_ERASE_COUNT)
        }
    }

    private fun clearBySelection(field: ClearableField): Boolean {
        if (!field.refresh() || !field.isEditable) return false
        if (field.isShowingHint) return true
        // A blank value is not proof of an empty field: web contenteditable nodes
        // can keep their text in child nodes.
        if (field.text.isNullOrEmpty() || !field.selectAll()) return false

        pressBackspace(1)
        return field.refresh() && (field.isShowingHint || field.text.isNullOrEmpty())
    }

    companion object {
        const val FALLBACK_ERASE_COUNT = 100
    }
}
