package com.aiverse.core.net

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class NetworkStatusUpdateTest {
    @Test fun toggles() { NetworkStatus.update(false); assertFalse(NetworkStatus.isOnline); NetworkStatus.update(true); assertTrue(NetworkStatus.isOnline) }
}
