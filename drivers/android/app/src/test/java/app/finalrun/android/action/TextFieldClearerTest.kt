package app.finalrun.android.action

import org.junit.Assert.assertEquals
import org.junit.Test

class TextFieldClearerTest {

    private val presses = mutableListOf<Int>()

    private inner class FakeField(
        override var text: String?,
        override val isEditable: Boolean = true,
        override val isShowingHint: Boolean = false,
        private val exists: Boolean = true,
        private val supportsSelection: Boolean = true,
        private val textAfterDelete: String? = "",
    ) : ClearableField {
        private var selected = false

        override fun refresh(): Boolean {
            if (selected && presses.isNotEmpty()) text = textAfterDelete
            return exists
        }

        override fun selectAll(): Boolean {
            selected = supportsSelection
            return supportsSelection
        }
    }

    private fun clear(field: ClearableField?, eraseCount: Int? = null): List<Int> {
        TextFieldClearer { presses.add(it) }.clear(field, eraseCount)
        return presses
    }

    @Test
    fun selectsAllAndDeletesOnce() {
        assertEquals(listOf(1), clear(FakeField("old value")))
    }

    @Test
    fun clearsTextLongerThanTheFallbackCount() {
        assertEquals(listOf(1), clear(FakeField("x".repeat(250))))
    }

    @Test
    fun pressesNothingWhenOnlyTheHintIsShowing() {
        assertEquals(emptyList<Int>(), clear(FakeField("Search", isShowingHint = true)))
    }

    @Test
    fun explicitEraseCountDeletesExactlyThatMany() {
        assertEquals(listOf(3), clear(FakeField("old value"), eraseCount = 3))
    }

    @Test
    fun fallsBackWhenNoFieldIsFocused() {
        assertEquals(listOf(100), clear(null))
    }

    @Test
    fun fallsBackWhenTheFieldIsGone() {
        assertEquals(listOf(100), clear(FakeField("old value", exists = false)))
    }

    @Test
    fun fallsBackWhenTheFocusedNodeIsNotEditable() {
        assertEquals(listOf(100), clear(FakeField("old value", isEditable = false)))
    }

    @Test
    fun fallsBackWhenTheFieldReportsNoText() {
        assertEquals(listOf(100), clear(FakeField("")))
    }

    @Test
    fun fallsBackWhenSelectionIsUnsupported() {
        assertEquals(listOf(100), clear(FakeField("old value", supportsSelection = false)))
    }

    @Test
    fun fallsBackWhenTextSurvivesTheDelete() {
        assertEquals(listOf(1, 100), clear(FakeField("old value", textAfterDelete = "old valu")))
    }
}
