package com.aiverse.core.net

import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkStatusContractTest {
    @After fun restore() = NetworkStatus.update(true)

    @Test fun defaultsToOnline() {
        assertTrue(NetworkStatus.isOnline)
    }

    @Test fun updatePropagatesBothDirections() {
        NetworkStatus.update(false)
        assertFalse(NetworkStatus.isOnline)
        NetworkStatus.update(true)
        assertTrue(NetworkStatus.isOnline)
    }

    @Test fun repeatedUpdatesAreIdempotent() {
        repeat(3) { NetworkStatus.update(false) }
        assertFalse(NetworkStatus.isOnline)
        repeat(3) { NetworkStatus.update(true) }
        assertTrue(NetworkStatus.isOnline)
    }
}
