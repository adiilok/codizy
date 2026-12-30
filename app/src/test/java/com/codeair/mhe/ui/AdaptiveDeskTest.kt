package com.codeair.mhe.ui

import org.junit.Assert.*
import org.junit.Test

class AdaptiveDeskTest {
    @Test fun phoneCoverSplitAndTablet() {
        assertEquals(DeskMode.DOCK, deskMode(320f, 700f, false))
        assertEquals(DeskMode.FOCUS, deskMode(390f, 820f, true))
        assertEquals(DeskMode.RAIL, deskMode(550f, 390f, false))
        assertEquals(DeskMode.DOCK, deskMode(320f, 390f, false))
        assertEquals(DeskMode.RAIL, deskMode(600f, 800f, false))
        assertEquals(DeskMode.RAIL, deskMode(840f, 390f, true))
        assertEquals(DeskMode.SIDEBAR, deskMode(1280f, 800f, false))
    }

    @Test fun avoidsOcclusionAndIgnoresStaleBounds() {
        assertEquals(510, panelInset(1000, 490, 510))
        assertEquals(-420, panelInset(1000, 400, 420))
        assertEquals(400, panelInset(800, 400, 400))
        assertEquals(0, panelInset(390, 480, 510))
    }

    @Test fun streamEqualsFullParseAtEveryCharacterAndAfterEdits() {
        val stream = MarkdownTail()
        val text = "# Test\n\nintro\n\n```kt\nfoo()\n\nbar()\n```\n\n|x|y|\n|--|--|\n|1|2|\n\n1. hello\n\nend"
        for (message in listOf(text, text.replace("\n", "\r\n"), "a\r\rb\n\nc")) {
            for (n in 0..message.length) {
                val prefix = message.take(n)
                assertEquals(prefix, parseMarkdown(prefix), stream.update(prefix))
            }
            assertEquals(parseMarkdown("new\n\ntext"), stream.update("new\n\ntext"))
        }
    }

    @Test fun completedParagraphIsNotParsedAgain() {
        val stream = MarkdownTail()
        val paragraph = stream.update("hello\n\nworld").first()
        assertSame(paragraph, stream.update("hello\n\nworld!").first())
    }
}
