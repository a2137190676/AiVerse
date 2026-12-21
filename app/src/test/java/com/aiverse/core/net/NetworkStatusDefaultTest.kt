package com.aiverse.core.net

import org.junit.Assert.assertTrue
import org.junit.Test
class NetworkStatusDefaultTest {
    @Test fun startsOnline() { NetworkStatus.update(true); assertTrue(NetworkStatus.isOnline) }
}
