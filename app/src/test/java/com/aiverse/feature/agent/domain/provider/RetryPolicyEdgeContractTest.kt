package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class RetryPolicyEdgeContractTest {
    @Test fun defaultMaxRetriesIsSix() { assertEquals(6, MAX_NETWORK_RETRIES) }
    @Test fun firstByteTimeoutIsFiveMinutes() { assertEquals(300_000L, FIRST_BYTE_TIMEOUT_MS) }
    @Test fun defaultBaseDelayIs500() { assertEquals(500L, DEFAULT_RETRY_BASE_DELAY_MS) }
    @Test fun defaultMaxDelayIs10s() { assertEquals(10_000L, DEFAULT_RETRY_MAX_DELAY_MS) }
    @Test fun delayIndexZeroIsBase() { assertEquals(500L, exponentialDelayMillis(0)) }
    @Test fun delayIndexOneDoubles() { assertEquals(1_000L, exponentialDelayMillis(1)) }
    @Test fun delayCaps() { assertEquals(10_000L, exponentialDelayMillis(100)) }
    @Test fun delayCustomBaseAndCap() { assertEquals(100L, exponentialDelayMillis(0, 100, 500)); assertEquals(400L, exponentialDelayMillis(2, 100, 500)); assertEquals(500L, exponentialDelayMillis(3, 100, 500)) }
    @Test fun ioExceptionRetriable() { assertTrue(isRetriableNetworkError(IOException())) }
    @Test fun timeoutRetriable() { assertTrue(isRetriableNetworkError(SocketTimeoutException())) }
    @Test fun dnsRetriable() { assertTrue(isRetriableNetworkError(UnknownHostException())) }
    @Test fun connectRetriable() { assertTrue(isRetriableNetworkError(ConnectException())) }
    @Test fun sslRetriable() { assertTrue(isRetriableNetworkError(SSLException("x"))) }
    @Test fun runtimeUnknownNotRetriable() { assertFalse(isRetriableNetworkError(RuntimeException("x"))) }
    @Test fun transientMessageWorks() { assertTrue(isRetriableNetworkError(RuntimeException("failed to fetch"))) }
    @Test fun streamUnknownCodeRetriable() { assertTrue(isRetriableNetworkError(StreamApiException("unknown", "x"))) }
    @Test fun streamRateLimitCodeNotRetriable() { assertFalse(isRetriableNetworkError(StreamApiException("rate_limit_error", "x"))) }
    @Test fun rateLimitDetectedForStream() { assertTrue(isRateLimitError(StreamApiException("rate_limit_error", "x"))) }
    @Test fun rateLimitDetectedForText() { assertTrue(isRateLimitError(RuntimeException("Too Many Requests"))) }
    @Test fun keyFailureMessageDetected() { assertTrue(RuntimeException("invalid api key").isKeySwitchFailure()) }
    @Test fun genericFailureNotKeyFailure() { assertFalse(RuntimeException("timeout").isKeySwitchFailure()) }
    @Test fun retryAfterNullForNonHttp() { assertNull(extractRetryAfterMillis(IOException())) }
    @Test fun timeoutClassified() { assertEquals(RetryErrorKind.TIMEOUT, SocketTimeoutException().toRetryErrorInfo().kind) }
    @Test fun connectClassified() { assertEquals(RetryErrorKind.CONNECTION_REFUSED, ConnectException().toRetryErrorInfo().kind) }
}
