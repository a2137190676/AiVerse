package com.aiverse.feature.agent.domain.provider

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class RetryClassificationContractTest {
    @Test fun exponentialDelayDoublesAndCapsAtMax() {
        assertEquals(500L, exponentialDelayMillis(0))
        assertEquals(1_000L, exponentialDelayMillis(1))
        assertEquals(2_000L, exponentialDelayMillis(2))
        assertEquals(4_000L, exponentialDelayMillis(3))
        assertEquals(8_000L, exponentialDelayMillis(4))
        assertEquals(10_000L, exponentialDelayMillis(5))
        assertEquals(10_000L, exponentialDelayMillis(20))
    }

    @Test fun exponentialDelayClampsInvalidInputs() {
        assertEquals(1L, exponentialDelayMillis(0, baseDelayMs = 0, maxDelayMs = 0))
        assertEquals(100L, exponentialDelayMillis(0, baseDelayMs = 100, maxDelayMs = 50))
        assertEquals(1L, exponentialDelayMillis(-5, baseDelayMs = 50, maxDelayMs = 50))
    }

    @Test fun ioFailuresAreRetriableButCancellationIsNot() {
        assertTrue(isRetriableNetworkError(IOException("boom")))
        assertTrue(isRetriableNetworkError(SocketTimeoutException()))
        assertTrue(isRetriableNetworkError(UnknownHostException()))
        assertTrue(isRetriableNetworkError(ConnectException()))
        assertTrue(isRetriableNetworkError(SSLException("tls")))
        assertFalse(isRetriableNetworkError(CancellationException("stop")))
    }

    @Test fun transientMessageFallbackIsCaseInsensitive() {
        listOf("Load failed", "Network Connection Was Lost", "network request failed", "Failed to fetch", "ECONNRESET", "econnrefused", "ETIMEDOUT", "Socket Hang Up")
            .forEach { assertTrue(it, isRetriableNetworkError(RuntimeException(it))) }
        assertFalse(isRetriableNetworkError(RuntimeException("bad request")))
        assertFalse(isRetriableNetworkError(RuntimeException("something odd")))
    }

    @Test fun streamApiErrorCodesSplitRetryableAndNonRetryable() {
        listOf(null, "server_error", "server_is_overloaded", "overloaded", "internal_error", "unknown_code")
            .forEach { assertTrue(it ?: "null", isRetriableNetworkError(StreamApiException(it, "m"))) }
        listOf("cyber_policy", "invalid_request_error", "invalid_request", "context_window_exceeded", "quota_exceeded", "usage_not_included", "usage_limit_reached", "insufficient_quota", "rate_limit_exceeded", "rate_limit_error", "invalid_image_request", "response_too_large")
            .forEach { assertFalse(it, isRetriableNetworkError(StreamApiException(it, "m"))) }
    }

    @Test fun rateLimitDetectionCoversStreamAndMessage() {
        listOf("rate_limit_exceeded", "rate_limit_error", "too_many_requests").forEach {
            assertTrue(it, isRateLimitError(StreamApiException(it, "x")))
        }
        assertFalse(isRateLimitError(StreamApiException("server_error", "x")))
        listOf("Rate limit hit", "Too Many Requests", "HTTP 429 from upstream").forEach {
            assertTrue(it, isRateLimitError(RuntimeException(it)))
        }
        assertFalse(isRateLimitError(RuntimeException("no such thing")))
        assertTrue(isRateLimitError(StreamApiException("rate_limit_exceeded", "x", retryAfterMillis = 5000).let { RuntimeException("outer", it) }))
        assertTrue(isRateLimitError(IllegalStateException("wrapped", StreamApiException("rate_limit_exceeded", "x"))))
    }

    @Test fun keySwitchFailureMatchesKnownMessagesAndCustomStatusText() {
        listOf("Invalid API Key", "incorrect api key", "insufficient_quota", "insufficient balance", "quota exceeded", "authentication_error", "permission_denied", "http 429")
            .forEach { assertTrue(it, RuntimeException(it).isKeySwitchFailure()) }
        assertFalse(RuntimeException("HTTP 429").isKeySwitchFailure(setOf(401)))
        assertTrue(RuntimeException("HTTP 401").isKeySwitchFailure(setOf(401)))
        assertFalse(RuntimeException("socket timeout").isKeySwitchFailure())
        assertFalse(RuntimeException().isKeySwitchFailure())
    }

    @Test fun keySwitchFailureWalksCauseChain() {
        val leaf = StreamApiException("invalid_api_key", "bad")
        val wrapped = IllegalStateException("outer", IOException("mid", leaf))
        assertTrue(wrapped.isKeySwitchFailure())
        val tooDeep = (1..7).fold<Int, Throwable>(leaf) { acc, _ -> RuntimeException("layer", acc) }
        assertFalse(tooDeep.isKeySwitchFailure())
    }

    @Test fun retryErrorInfoClassifiesExceptions() {
        assertEquals(RetryErrorKind.TIMEOUT, SocketTimeoutException().toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.DNS_FAILED, UnknownHostException().toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.CONNECTION_REFUSED, ConnectException().toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.SSL_ERROR, SSLException("x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.CONNECTION_RESET, IOException("Connection reset by peer").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.CONNECTION_RESET, IOException("unexpected end of stream").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.NETWORK, IOException("generic").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.UNKNOWN, RuntimeException("x").toRetryErrorInfo().kind)
    }

    @Test fun streamErrorsMapToRetryKinds() {
        assertEquals(RetryErrorKind.RATE_LIMIT, StreamApiException("rate_limit_exceeded", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.RATE_LIMIT, StreamApiException("insufficient_quota", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.SERVER_OVERLOADED, StreamApiException("server_is_overloaded", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.SERVER_OVERLOADED, StreamApiException("overloaded", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.SERVER_ERROR, StreamApiException("server_error", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.SERVER_ERROR, StreamApiException("internal_error", "x").toRetryErrorInfo().kind)
        assertEquals(RetryErrorKind.UNKNOWN, StreamApiException("weird", "x").toRetryErrorInfo().kind)
    }

    @Test fun streamApiExceptionMessageFallsBackToCode() {
        assertEquals("invalid_api_key", StreamApiException("invalid_api_key", "").message)
        assertEquals("boom", StreamApiException("code", "boom").message)
        assertEquals("stream error", StreamApiException(null, "  ").message)
        assertEquals(5000L, StreamApiException("x", "y", 5000L).retryAfterMillis)
        assertNull(StreamApiException("x", "y").retryAfterMillis)
        assertNotNull(RetryErrorInfo(RetryErrorKind.NETWORK))
    }

    @Test fun firstContentGuardExpiresOnceAndOnlyBeforeContent() {
        val g = FirstContentGuard()
        assertTrue(g.expire())
        assertFalse(g.expire())
        val g2 = FirstContentGuard()
        g2.receivedContent()
        assertFalse(g2.expire())
        var closed = 0
        g2.attach { closed++ }
        assertEquals(0, closed)
        g2.closeBody()
        assertEquals(1, closed)
        g2.closeBody()
        assertEquals(1, closed)
        g.closeBody()
        g.closeBody()
    }
}
