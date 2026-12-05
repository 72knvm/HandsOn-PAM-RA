package com.itera.pam.p11.latihan

import com.itera.pam.p11.ClockProvider
import com.itera.pam.p11.SessionLogger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource

// Hands-on 2: Test Double — Fake ClockProvider
class FakeClockProvider(val source: TestTimeSource = TestTimeSource()) : ClockProvider, TimeSource by source

class SessionLoggerTest {

    @Test
    fun endSessionMengembalikanDurasiYangDimajukanPadaFakeClock() {
        // Arrange
        val fakeClock = FakeClockProvider()
        val logger = SessionLogger(fakeClock)
        logger.startSession()

        // Act
        fakeClock.source += 5.seconds

        // Assert
        assertEquals(5.seconds, logger.endSession())
    }

    @Test
    fun endSessionTanpaStartSessionMelemparError() {
        val fakeClock = FakeClockProvider()
        val logger = SessionLogger(fakeClock)

        assertFailsWith<IllegalStateException> {
            logger.endSession()
        }
    }
}
