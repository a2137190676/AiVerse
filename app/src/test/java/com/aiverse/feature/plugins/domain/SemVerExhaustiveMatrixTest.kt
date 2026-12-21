package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** 语义化版本解析的全量结构矩阵：覆盖 0..10 主次修订号与常见预发布标识，防止解析/toString 回归。 */
class SemVerExhaustiveMatrixTest {
    @Test fun everyGeneratedVersionRoundTripsFieldsAndText() {
        val cases = listOf(
            SemVerCase(
                "0.0.0",
                SemVer(0, 0, 0),
            ),
            SemVerCase(
                "0.0.1",
                SemVer(0, 0, 1),
            ),
            SemVerCase(
                "0.0.2",
                SemVer(0, 0, 2),
            ),
            SemVerCase(
                "0.0.3",
                SemVer(0, 0, 3),
            ),
            SemVerCase(
                "0.0.4",
                SemVer(0, 0, 4),
            ),
            SemVerCase(
                "0.0.5",
                SemVer(0, 0, 5),
            ),
            SemVerCase(
                "0.0.6",
                SemVer(0, 0, 6),
            ),
            SemVerCase(
                "0.0.7",
                SemVer(0, 0, 7),
            ),
            SemVerCase(
                "0.0.8",
                SemVer(0, 0, 8),
            ),
            SemVerCase(
                "0.0.9",
                SemVer(0, 0, 9),
            ),
            SemVerCase(
                "0.1.0",
                SemVer(0, 1, 0),
            ),
            SemVerCase(
                "0.1.1",
                SemVer(0, 1, 1),
            ),
            SemVerCase(
                "0.1.2",
                SemVer(0, 1, 2),
            ),
            SemVerCase(
                "0.1.3",
                SemVer(0, 1, 3),
            ),
            SemVerCase(
                "0.1.4",
                SemVer(0, 1, 4),
            ),
            SemVerCase(
                "0.1.5",
                SemVer(0, 1, 5),
            ),
            SemVerCase(
                "0.1.6",
                SemVer(0, 1, 6),
            ),
            SemVerCase(
                "0.1.7",
                SemVer(0, 1, 7),
            ),
            SemVerCase(
                "0.1.8",
                SemVer(0, 1, 8),
            ),
            SemVerCase(
                "0.1.9",
                SemVer(0, 1, 9),
            ),
            SemVerCase(
                "0.2.0",
                SemVer(0, 2, 0),
            ),
            SemVerCase(
                "0.2.1",
                SemVer(0, 2, 1),
            ),
            SemVerCase(
                "0.2.2",
                SemVer(0, 2, 2),
            ),
            SemVerCase(
                "0.2.3",
                SemVer(0, 2, 3),
            ),
            SemVerCase(
                "0.2.4",
                SemVer(0, 2, 4),
            ),
            SemVerCase(
                "0.2.5",
                SemVer(0, 2, 5),
            ),
            SemVerCase(
                "0.2.6",
                SemVer(0, 2, 6),
            ),
            SemVerCase(
                "0.2.7",
                SemVer(0, 2, 7),
            ),
            SemVerCase(
                "0.2.8",
                SemVer(0, 2, 8),
            ),
            SemVerCase(
                "0.2.9",
                SemVer(0, 2, 9),
            ),
            SemVerCase(
                "0.3.0",
                SemVer(0, 3, 0),
            ),
            SemVerCase(
                "0.3.1",
                SemVer(0, 3, 1),
            ),
            SemVerCase(
                "0.3.2",
                SemVer(0, 3, 2),
            ),
            SemVerCase(
                "0.3.3",
                SemVer(0, 3, 3),
            ),
            SemVerCase(
                "0.3.4",
                SemVer(0, 3, 4),
            ),
            SemVerCase(
                "0.3.5",
                SemVer(0, 3, 5),
            ),
            SemVerCase(
                "0.3.6",
                SemVer(0, 3, 6),
            ),
            SemVerCase(
                "0.3.7",
                SemVer(0, 3, 7),
            ),
            SemVerCase(
                "0.3.8",
                SemVer(0, 3, 8),
            ),
            SemVerCase(
                "0.3.9",
                SemVer(0, 3, 9),
            ),
            SemVerCase(
                "0.4.0",
                SemVer(0, 4, 0),
            ),
            SemVerCase(
                "0.4.1",
                SemVer(0, 4, 1),
            ),
            SemVerCase(
                "0.4.2",
                SemVer(0, 4, 2),
            ),
            SemVerCase(
                "0.4.3",
                SemVer(0, 4, 3),
            ),
            SemVerCase(
                "0.4.4",
                SemVer(0, 4, 4),
            ),
            SemVerCase(
                "0.4.5",
                SemVer(0, 4, 5),
            ),
            SemVerCase(
                "0.4.6",
                SemVer(0, 4, 6),
            ),
            SemVerCase(
                "0.4.7",
                SemVer(0, 4, 7),
            ),
            SemVerCase(
                "0.4.8",
                SemVer(0, 4, 8),
            ),
            SemVerCase(
                "0.4.9",
                SemVer(0, 4, 9),
            ),
            SemVerCase(
                "0.5.0",
                SemVer(0, 5, 0),
            ),
            SemVerCase(
                "0.5.1",
                SemVer(0, 5, 1),
            ),
            SemVerCase(
                "0.5.2",
                SemVer(0, 5, 2),
            ),
            SemVerCase(
                "0.5.3",
                SemVer(0, 5, 3),
            ),
            SemVerCase(
                "0.5.4",
                SemVer(0, 5, 4),
            ),
            SemVerCase(
                "0.5.5",
                SemVer(0, 5, 5),
            ),
            SemVerCase(
                "0.5.6",
                SemVer(0, 5, 6),
            ),
            SemVerCase(
                "0.5.7",
                SemVer(0, 5, 7),
            ),
            SemVerCase(
                "0.5.8",
                SemVer(0, 5, 8),
            ),
            SemVerCase(
                "0.5.9",
                SemVer(0, 5, 9),
            ),
            SemVerCase(
                "0.6.0",
                SemVer(0, 6, 0),
            ),
            SemVerCase(
                "0.6.1",
                SemVer(0, 6, 1),
            ),
            SemVerCase(
                "0.6.2",
                SemVer(0, 6, 2),
            ),
            SemVerCase(
                "0.6.3",
                SemVer(0, 6, 3),
            ),
            SemVerCase(
                "0.6.4",
                SemVer(0, 6, 4),
            ),
            SemVerCase(
                "0.6.5",
                SemVer(0, 6, 5),
            ),
            SemVerCase(
                "0.6.6",
                SemVer(0, 6, 6),
            ),
            SemVerCase(
                "0.6.7",
                SemVer(0, 6, 7),
            ),
            SemVerCase(
                "0.6.8",
                SemVer(0, 6, 8),
            ),
            SemVerCase(
                "0.6.9",
                SemVer(0, 6, 9),
            ),
            SemVerCase(
                "0.7.0",
                SemVer(0, 7, 0),
            ),
            SemVerCase(
                "0.7.1",
                SemVer(0, 7, 1),
            ),
            SemVerCase(
                "0.7.2",
                SemVer(0, 7, 2),
            ),
            SemVerCase(
                "0.7.3",
                SemVer(0, 7, 3),
            ),
            SemVerCase(
                "0.7.4",
                SemVer(0, 7, 4),
            ),
            SemVerCase(
                "0.7.5",
                SemVer(0, 7, 5),
            ),
            SemVerCase(
                "0.7.6",
                SemVer(0, 7, 6),
            ),
            SemVerCase(
                "0.7.7",
                SemVer(0, 7, 7),
            ),
            SemVerCase(
                "0.7.8",
                SemVer(0, 7, 8),
            ),
            SemVerCase(
                "0.7.9",
                SemVer(0, 7, 9),
            ),
            SemVerCase(
                "0.8.0",
                SemVer(0, 8, 0),
            ),
            SemVerCase(
                "0.8.1",
                SemVer(0, 8, 1),
            ),
            SemVerCase(
                "0.8.2",
                SemVer(0, 8, 2),
            ),
            SemVerCase(
                "0.8.3",
                SemVer(0, 8, 3),
            ),
            SemVerCase(
                "0.8.4",
                SemVer(0, 8, 4),
            ),
            SemVerCase(
                "0.8.5",
                SemVer(0, 8, 5),
            ),
            SemVerCase(
                "0.8.6",
                SemVer(0, 8, 6),
            ),
            SemVerCase(
                "0.8.7",
                SemVer(0, 8, 7),
            ),
            SemVerCase(
                "0.8.8",
                SemVer(0, 8, 8),
            ),
            SemVerCase(
                "0.8.9",
                SemVer(0, 8, 9),
            ),
            SemVerCase(
                "0.9.0",
                SemVer(0, 9, 0),
            ),
            SemVerCase(
                "0.9.1",
                SemVer(0, 9, 1),
            ),
            SemVerCase(
                "0.9.2",
                SemVer(0, 9, 2),
            ),
            SemVerCase(
                "0.9.3",
                SemVer(0, 9, 3),
            ),
            SemVerCase(
                "0.9.4",
                SemVer(0, 9, 4),
            ),
            SemVerCase(
                "0.9.5",
                SemVer(0, 9, 5),
            ),
            SemVerCase(
                "0.9.6",
                SemVer(0, 9, 6),
            ),
            SemVerCase(
                "0.9.7",
                SemVer(0, 9, 7),
            ),
            SemVerCase(
                "0.9.8",
                SemVer(0, 9, 8),
            ),
            SemVerCase(
                "0.9.9",
                SemVer(0, 9, 9),
            ),
            SemVerCase(
                "0.10.0",
                SemVer(0, 10, 0),
            ),
            SemVerCase(
                "0.10.1",
                SemVer(0, 10, 1),
            ),
            SemVerCase(
                "0.10.2",
                SemVer(0, 10, 2),
            ),
            SemVerCase(
                "0.10.3",
                SemVer(0, 10, 3),
            ),
            SemVerCase(
                "0.10.4",
                SemVer(0, 10, 4),
            ),
            SemVerCase(
                "0.10.5",
                SemVer(0, 10, 5),
            ),
            SemVerCase(
                "0.10.6",
                SemVer(0, 10, 6),
            ),
            SemVerCase(
                "0.10.7",
                SemVer(0, 10, 7),
            ),
            SemVerCase(
                "0.10.8",
                SemVer(0, 10, 8),
            ),
            SemVerCase(
                "0.10.9",
                SemVer(0, 10, 9),
            ),
            SemVerCase(
                "1.0.0",
                SemVer(1, 0, 0),
            ),
            SemVerCase(
                "1.0.1",
                SemVer(1, 0, 1),
            ),
            SemVerCase(
                "1.0.2",
                SemVer(1, 0, 2),
            ),
            SemVerCase(
                "1.0.3",
                SemVer(1, 0, 3),
            ),
            SemVerCase(
                "1.0.4",
                SemVer(1, 0, 4),
            ),
            SemVerCase(
                "1.0.5",
                SemVer(1, 0, 5),
            ),
            SemVerCase(
                "1.0.6",
                SemVer(1, 0, 6),
            ),
            SemVerCase(
                "1.0.7",
                SemVer(1, 0, 7),
            ),
            SemVerCase(
                "1.0.8",
                SemVer(1, 0, 8),
            ),
            SemVerCase(
                "1.0.9",
                SemVer(1, 0, 9),
            ),
            SemVerCase(
                "1.1.0",
                SemVer(1, 1, 0),
            ),
            SemVerCase(
                "1.1.1",
                SemVer(1, 1, 1),
            ),
            SemVerCase(
                "1.1.2",
                SemVer(1, 1, 2),
            ),
            SemVerCase(
                "1.1.3",
                SemVer(1, 1, 3),
            ),
            SemVerCase(
                "1.1.4",
                SemVer(1, 1, 4),
            ),
            SemVerCase(
                "1.1.5",
                SemVer(1, 1, 5),
            ),
            SemVerCase(
                "1.1.6",
                SemVer(1, 1, 6),
            ),
            SemVerCase(
                "1.1.7",
                SemVer(1, 1, 7),
            ),
            SemVerCase(
                "1.1.8",
                SemVer(1, 1, 8),
            ),
            SemVerCase(
                "1.1.9",
                SemVer(1, 1, 9),
            ),
            SemVerCase(
                "1.2.0",
                SemVer(1, 2, 0),
            ),
            SemVerCase(
                "1.2.1",
                SemVer(1, 2, 1),
            ),
            SemVerCase(
                "1.2.2",
                SemVer(1, 2, 2),
            ),
            SemVerCase(
                "1.2.3",
                SemVer(1, 2, 3),
            ),
            SemVerCase(
                "1.2.4",
                SemVer(1, 2, 4),
            ),
            SemVerCase(
                "1.2.5",
                SemVer(1, 2, 5),
            ),
            SemVerCase(
                "1.2.6",
                SemVer(1, 2, 6),
            ),
            SemVerCase(
                "1.2.7",
                SemVer(1, 2, 7),
            ),
            SemVerCase(
                "1.2.8",
                SemVer(1, 2, 8),
            ),
            SemVerCase(
                "1.2.9",
                SemVer(1, 2, 9),
            ),
            SemVerCase(
                "1.3.0",
                SemVer(1, 3, 0),
            ),
            SemVerCase(
                "1.3.1",
                SemVer(1, 3, 1),
            ),
            SemVerCase(
                "1.3.2",
                SemVer(1, 3, 2),
            ),
            SemVerCase(
                "1.3.3",
                SemVer(1, 3, 3),
            ),
            SemVerCase(
                "1.3.4",
                SemVer(1, 3, 4),
            ),
            SemVerCase(
                "1.3.5",
                SemVer(1, 3, 5),
            ),
            SemVerCase(
                "1.3.6",
                SemVer(1, 3, 6),
            ),
            SemVerCase(
                "1.3.7",
                SemVer(1, 3, 7),
            ),
            SemVerCase(
                "1.3.8",
                SemVer(1, 3, 8),
            ),
            SemVerCase(
                "1.3.9",
                SemVer(1, 3, 9),
            ),
            SemVerCase(
                "1.4.0",
                SemVer(1, 4, 0),
            ),
            SemVerCase(
                "1.4.1",
                SemVer(1, 4, 1),
            ),
            SemVerCase(
                "1.4.2",
                SemVer(1, 4, 2),
            ),
            SemVerCase(
                "1.4.3",
                SemVer(1, 4, 3),
            ),
            SemVerCase(
                "1.4.4",
                SemVer(1, 4, 4),
            ),
            SemVerCase(
                "1.4.5",
                SemVer(1, 4, 5),
            ),
            SemVerCase(
                "1.4.6",
                SemVer(1, 4, 6),
            ),
            SemVerCase(
                "1.4.7",
                SemVer(1, 4, 7),
            ),
            SemVerCase(
                "1.4.8",
                SemVer(1, 4, 8),
            ),
            SemVerCase(
                "1.4.9",
                SemVer(1, 4, 9),
            ),
            SemVerCase(
                "1.5.0",
                SemVer(1, 5, 0),
            ),
            SemVerCase(
                "1.5.1",
                SemVer(1, 5, 1),
            ),
            SemVerCase(
                "1.5.2",
                SemVer(1, 5, 2),
            ),
            SemVerCase(
                "1.5.3",
                SemVer(1, 5, 3),
            ),
            SemVerCase(
                "1.5.4",
                SemVer(1, 5, 4),
            ),
            SemVerCase(
                "1.5.5",
                SemVer(1, 5, 5),
            ),
            SemVerCase(
                "1.5.6",
                SemVer(1, 5, 6),
            ),
            SemVerCase(
                "1.5.7",
                SemVer(1, 5, 7),
            ),
            SemVerCase(
                "1.5.8",
                SemVer(1, 5, 8),
            ),
            SemVerCase(
                "1.5.9",
                SemVer(1, 5, 9),
            ),
            SemVerCase(
                "1.6.0",
                SemVer(1, 6, 0),
            ),
            SemVerCase(
                "1.6.1",
                SemVer(1, 6, 1),
            ),
            SemVerCase(
                "1.6.2",
                SemVer(1, 6, 2),
            ),
            SemVerCase(
                "1.6.3",
                SemVer(1, 6, 3),
            ),
            SemVerCase(
                "1.6.4",
                SemVer(1, 6, 4),
            ),
            SemVerCase(
                "1.6.5",
                SemVer(1, 6, 5),
            ),
            SemVerCase(
                "1.6.6",
                SemVer(1, 6, 6),
            ),
            SemVerCase(
                "1.6.7",
                SemVer(1, 6, 7),
            ),
            SemVerCase(
                "1.6.8",
                SemVer(1, 6, 8),
            ),
            SemVerCase(
                "1.6.9",
                SemVer(1, 6, 9),
            ),
            SemVerCase(
                "1.7.0",
                SemVer(1, 7, 0),
            ),
            SemVerCase(
                "1.7.1",
                SemVer(1, 7, 1),
            ),
            SemVerCase(
                "1.7.2",
                SemVer(1, 7, 2),
            ),
            SemVerCase(
                "1.7.3",
                SemVer(1, 7, 3),
            ),
            SemVerCase(
                "1.7.4",
                SemVer(1, 7, 4),
            ),
            SemVerCase(
                "1.7.5",
                SemVer(1, 7, 5),
            ),
            SemVerCase(
                "1.7.6",
                SemVer(1, 7, 6),
            ),
            SemVerCase(
                "1.7.7",
                SemVer(1, 7, 7),
            ),
            SemVerCase(
                "1.7.8",
                SemVer(1, 7, 8),
            ),
            SemVerCase(
                "1.7.9",
                SemVer(1, 7, 9),
            ),
            SemVerCase(
                "1.8.0",
                SemVer(1, 8, 0),
            ),
            SemVerCase(
                "1.8.1",
                SemVer(1, 8, 1),
            ),
            SemVerCase(
                "1.8.2",
                SemVer(1, 8, 2),
            ),
            SemVerCase(
                "1.8.3",
                SemVer(1, 8, 3),
            ),
            SemVerCase(
                "1.8.4",
                SemVer(1, 8, 4),
            ),
            SemVerCase(
                "1.8.5",
                SemVer(1, 8, 5),
            ),
            SemVerCase(
                "1.8.6",
                SemVer(1, 8, 6),
            ),
            SemVerCase(
                "1.8.7",
                SemVer(1, 8, 7),
            ),
            SemVerCase(
                "1.8.8",
                SemVer(1, 8, 8),
            ),
            SemVerCase(
                "1.8.9",
                SemVer(1, 8, 9),
            ),
            SemVerCase(
                "1.9.0",
                SemVer(1, 9, 0),
            ),
            SemVerCase(
                "1.9.1",
                SemVer(1, 9, 1),
            ),
            SemVerCase(
                "1.9.2",
                SemVer(1, 9, 2),
            ),
            SemVerCase(
                "1.9.3",
                SemVer(1, 9, 3),
            ),
            SemVerCase(
                "1.9.4",
                SemVer(1, 9, 4),
            ),
            SemVerCase(
                "1.9.5",
                SemVer(1, 9, 5),
            ),
            SemVerCase(
                "1.9.6",
                SemVer(1, 9, 6),
            ),
            SemVerCase(
                "1.9.7",
                SemVer(1, 9, 7),
            ),
            SemVerCase(
                "1.9.8",
                SemVer(1, 9, 8),
            ),
            SemVerCase(
                "1.9.9",
                SemVer(1, 9, 9),
            ),
            SemVerCase(
                "1.10.0",
                SemVer(1, 10, 0),
            ),
            SemVerCase(
                "1.10.1",
                SemVer(1, 10, 1),
            ),
            SemVerCase(
                "1.10.2",
                SemVer(1, 10, 2),
            ),
            SemVerCase(
                "1.10.3",
                SemVer(1, 10, 3),
            ),
            SemVerCase(
                "1.10.4",
                SemVer(1, 10, 4),
            ),
            SemVerCase(
                "1.10.5",
                SemVer(1, 10, 5),
            ),
            SemVerCase(
                "1.10.6",
                SemVer(1, 10, 6),
            ),
            SemVerCase(
                "1.10.7",
                SemVer(1, 10, 7),
            ),
            SemVerCase(
                "1.10.8",
                SemVer(1, 10, 8),
            ),
            SemVerCase(
                "1.10.9",
                SemVer(1, 10, 9),
            ),
            SemVerCase(
                "2.0.0",
                SemVer(2, 0, 0),
            ),
            SemVerCase(
                "2.0.1",
                SemVer(2, 0, 1),
            ),
            SemVerCase(
                "2.0.2",
                SemVer(2, 0, 2),
            ),
            SemVerCase(
                "2.0.3",
                SemVer(2, 0, 3),
            ),
            SemVerCase(
                "2.0.4",
                SemVer(2, 0, 4),
            ),
            SemVerCase(
                "2.0.5",
                SemVer(2, 0, 5),
            ),
            SemVerCase(
                "2.0.6",
                SemVer(2, 0, 6),
            ),
            SemVerCase(
                "2.0.7",
                SemVer(2, 0, 7),
            ),
            SemVerCase(
                "2.0.8",
                SemVer(2, 0, 8),
            ),
            SemVerCase(
                "2.0.9",
                SemVer(2, 0, 9),
            ),
            SemVerCase(
                "2.1.0",
                SemVer(2, 1, 0),
            ),
            SemVerCase(
                "2.1.1",
                SemVer(2, 1, 1),
            ),
            SemVerCase(
                "2.1.2",
                SemVer(2, 1, 2),
            ),
            SemVerCase(
                "2.1.3",
                SemVer(2, 1, 3),
            ),
            SemVerCase(
                "2.1.4",
                SemVer(2, 1, 4),
            ),
            SemVerCase(
                "2.1.5",
                SemVer(2, 1, 5),
            ),
            SemVerCase(
                "2.1.6",
                SemVer(2, 1, 6),
            ),
            SemVerCase(
                "2.1.7",
                SemVer(2, 1, 7),
            ),
            SemVerCase(
                "2.1.8",
                SemVer(2, 1, 8),
            ),
            SemVerCase(
                "2.1.9",
                SemVer(2, 1, 9),
            ),
            SemVerCase(
                "2.2.0",
                SemVer(2, 2, 0),
            ),
            SemVerCase(
                "2.2.1",
                SemVer(2, 2, 1),
            ),
            SemVerCase(
                "2.2.2",
                SemVer(2, 2, 2),
            ),
            SemVerCase(
                "2.2.3",
                SemVer(2, 2, 3),
            ),
            SemVerCase(
                "2.2.4",
                SemVer(2, 2, 4),
            ),
            SemVerCase(
                "2.2.5",
                SemVer(2, 2, 5),
            ),
            SemVerCase(
                "2.2.6",
                SemVer(2, 2, 6),
            ),
            SemVerCase(
                "2.2.7",
                SemVer(2, 2, 7),
            ),
            SemVerCase(
                "2.2.8",
                SemVer(2, 2, 8),
            ),
            SemVerCase(
                "2.2.9",
                SemVer(2, 2, 9),
            ),
            SemVerCase(
                "2.3.0",
                SemVer(2, 3, 0),
            ),
            SemVerCase(
                "2.3.1",
                SemVer(2, 3, 1),
            ),
            SemVerCase(
                "2.3.2",
                SemVer(2, 3, 2),
            ),
            SemVerCase(
                "2.3.3",
                SemVer(2, 3, 3),
            ),
            SemVerCase(
                "2.3.4",
                SemVer(2, 3, 4),
            ),
            SemVerCase(
                "2.3.5",
                SemVer(2, 3, 5),
            ),
            SemVerCase(
                "2.3.6",
                SemVer(2, 3, 6),
            ),
            SemVerCase(
                "2.3.7",
                SemVer(2, 3, 7),
            ),
            SemVerCase(
                "2.3.8",
                SemVer(2, 3, 8),
            ),
            SemVerCase(
                "2.3.9",
                SemVer(2, 3, 9),
            ),
            SemVerCase(
                "2.4.0",
                SemVer(2, 4, 0),
            ),
            SemVerCase(
                "2.4.1",
                SemVer(2, 4, 1),
            ),
            SemVerCase(
                "2.4.2",
                SemVer(2, 4, 2),
            ),
            SemVerCase(
                "2.4.3",
                SemVer(2, 4, 3),
            ),
            SemVerCase(
                "2.4.4",
                SemVer(2, 4, 4),
            ),
            SemVerCase(
                "2.4.5",
                SemVer(2, 4, 5),
            ),
            SemVerCase(
                "2.4.6",
                SemVer(2, 4, 6),
            ),
            SemVerCase(
                "2.4.7",
                SemVer(2, 4, 7),
            ),
            SemVerCase(
                "2.4.8",
                SemVer(2, 4, 8),
            ),
            SemVerCase(
                "2.4.9",
                SemVer(2, 4, 9),
            ),
            SemVerCase(
                "2.5.0",
                SemVer(2, 5, 0),
            ),
            SemVerCase(
                "2.5.1",
                SemVer(2, 5, 1),
            ),
            SemVerCase(
                "2.5.2",
                SemVer(2, 5, 2),
            ),
            SemVerCase(
                "2.5.3",
                SemVer(2, 5, 3),
            ),
            SemVerCase(
                "2.5.4",
                SemVer(2, 5, 4),
            ),
            SemVerCase(
                "2.5.5",
                SemVer(2, 5, 5),
            ),
            SemVerCase(
                "2.5.6",
                SemVer(2, 5, 6),
            ),
            SemVerCase(
                "2.5.7",
                SemVer(2, 5, 7),
            ),
            SemVerCase(
                "2.5.8",
                SemVer(2, 5, 8),
            ),
            SemVerCase(
                "2.5.9",
                SemVer(2, 5, 9),
            ),
            SemVerCase(
                "2.6.0",
                SemVer(2, 6, 0),
            ),
            SemVerCase(
                "2.6.1",
                SemVer(2, 6, 1),
            ),
            SemVerCase(
                "2.6.2",
                SemVer(2, 6, 2),
            ),
            SemVerCase(
                "2.6.3",
                SemVer(2, 6, 3),
            ),
            SemVerCase(
                "2.6.4",
                SemVer(2, 6, 4),
            ),
            SemVerCase(
                "2.6.5",
                SemVer(2, 6, 5),
            ),
            SemVerCase(
                "2.6.6",
                SemVer(2, 6, 6),
            ),
            SemVerCase(
                "2.6.7",
                SemVer(2, 6, 7),
            ),
            SemVerCase(
                "2.6.8",
                SemVer(2, 6, 8),
            ),
            SemVerCase(
                "2.6.9",
                SemVer(2, 6, 9),
            ),
            SemVerCase(
                "2.7.0",
                SemVer(2, 7, 0),
            ),
            SemVerCase(
                "2.7.1",
                SemVer(2, 7, 1),
            ),
            SemVerCase(
                "2.7.2",
                SemVer(2, 7, 2),
            ),
            SemVerCase(
                "2.7.3",
                SemVer(2, 7, 3),
            ),
            SemVerCase(
                "2.7.4",
                SemVer(2, 7, 4),
            ),
            SemVerCase(
                "2.7.5",
                SemVer(2, 7, 5),
            ),
            SemVerCase(
                "2.7.6",
                SemVer(2, 7, 6),
            ),
            SemVerCase(
                "2.7.7",
                SemVer(2, 7, 7),
            ),
            SemVerCase(
                "2.7.8",
                SemVer(2, 7, 8),
            ),
            SemVerCase(
                "2.7.9",
                SemVer(2, 7, 9),
            ),
            SemVerCase(
                "2.8.0",
                SemVer(2, 8, 0),
            ),
            SemVerCase(
                "2.8.1",
                SemVer(2, 8, 1),
            ),
            SemVerCase(
                "2.8.2",
                SemVer(2, 8, 2),
            ),
            SemVerCase(
                "2.8.3",
                SemVer(2, 8, 3),
            ),
            SemVerCase(
                "2.8.4",
                SemVer(2, 8, 4),
            ),
            SemVerCase(
                "2.8.5",
                SemVer(2, 8, 5),
            ),
            SemVerCase(
                "2.8.6",
                SemVer(2, 8, 6),
            ),
            SemVerCase(
                "2.8.7",
                SemVer(2, 8, 7),
            ),
            SemVerCase(
                "2.8.8",
                SemVer(2, 8, 8),
            ),
            SemVerCase(
                "2.8.9",
                SemVer(2, 8, 9),
            ),
            SemVerCase(
                "2.9.0",
                SemVer(2, 9, 0),
            ),
            SemVerCase(
                "2.9.1",
                SemVer(2, 9, 1),
            ),
            SemVerCase(
                "2.9.2",
                SemVer(2, 9, 2),
            ),
            SemVerCase(
                "2.9.3",
                SemVer(2, 9, 3),
            ),
            SemVerCase(
                "2.9.4",
                SemVer(2, 9, 4),
            ),
            SemVerCase(
                "2.9.5",
                SemVer(2, 9, 5),
            ),
            SemVerCase(
                "2.9.6",
                SemVer(2, 9, 6),
            ),
            SemVerCase(
                "2.9.7",
                SemVer(2, 9, 7),
            ),
            SemVerCase(
                "2.9.8",
                SemVer(2, 9, 8),
            ),
            SemVerCase(
                "2.9.9",
                SemVer(2, 9, 9),
            ),
            SemVerCase(
                "2.10.0",
                SemVer(2, 10, 0),
            ),
            SemVerCase(
                "2.10.1",
                SemVer(2, 10, 1),
            ),
            SemVerCase(
                "2.10.2",
                SemVer(2, 10, 2),
            ),
            SemVerCase(
                "2.10.3",
                SemVer(2, 10, 3),
            ),
            SemVerCase(
                "2.10.4",
                SemVer(2, 10, 4),
            ),
            SemVerCase(
                "2.10.5",
                SemVer(2, 10, 5),
            ),
            SemVerCase(
                "2.10.6",
                SemVer(2, 10, 6),
            ),
            SemVerCase(
                "2.10.7",
                SemVer(2, 10, 7),
            ),
            SemVerCase(
                "2.10.8",
                SemVer(2, 10, 8),
            ),
            SemVerCase(
                "2.10.9",
                SemVer(2, 10, 9),
            ),
            SemVerCase(
                "3.0.0",
                SemVer(3, 0, 0),
            ),
            SemVerCase(
                "3.0.1",
                SemVer(3, 0, 1),
            ),
            SemVerCase(
                "3.0.2",
                SemVer(3, 0, 2),
            ),
            SemVerCase(
                "3.0.3",
                SemVer(3, 0, 3),
            ),
            SemVerCase(
                "3.0.4",
                SemVer(3, 0, 4),
            ),
            SemVerCase(
                "3.0.5",
                SemVer(3, 0, 5),
            ),
            SemVerCase(
                "3.0.6",
                SemVer(3, 0, 6),
            ),
            SemVerCase(
                "3.0.7",
                SemVer(3, 0, 7),
            ),
            SemVerCase(
                "3.0.8",
                SemVer(3, 0, 8),
            ),
            SemVerCase(
                "3.0.9",
                SemVer(3, 0, 9),
            ),
            SemVerCase(
                "3.1.0",
                SemVer(3, 1, 0),
            ),
            SemVerCase(
                "3.1.1",
                SemVer(3, 1, 1),
            ),
            SemVerCase(
                "3.1.2",
                SemVer(3, 1, 2),
            ),
            SemVerCase(
                "3.1.3",
                SemVer(3, 1, 3),
            ),
            SemVerCase(
                "3.1.4",
                SemVer(3, 1, 4),
            ),
            SemVerCase(
                "3.1.5",
                SemVer(3, 1, 5),
            ),
            SemVerCase(
                "3.1.6",
                SemVer(3, 1, 6),
            ),
            SemVerCase(
                "3.1.7",
                SemVer(3, 1, 7),
            ),
            SemVerCase(
                "3.1.8",
                SemVer(3, 1, 8),
            ),
            SemVerCase(
                "3.1.9",
                SemVer(3, 1, 9),
            ),
            SemVerCase(
                "3.2.0",
                SemVer(3, 2, 0),
            ),
            SemVerCase(
                "3.2.1",
                SemVer(3, 2, 1),
            ),
            SemVerCase(
                "3.2.2",
                SemVer(3, 2, 2),
            ),
            SemVerCase(
                "3.2.3",
                SemVer(3, 2, 3),
            ),
            SemVerCase(
                "3.2.4",
                SemVer(3, 2, 4),
            ),
            SemVerCase(
                "3.2.5",
                SemVer(3, 2, 5),
            ),
            SemVerCase(
                "3.2.6",
                SemVer(3, 2, 6),
            ),
            SemVerCase(
                "3.2.7",
                SemVer(3, 2, 7),
            ),
            SemVerCase(
                "3.2.8",
                SemVer(3, 2, 8),
            ),
            SemVerCase(
                "3.2.9",
                SemVer(3, 2, 9),
            ),
            SemVerCase(
                "3.3.0",
                SemVer(3, 3, 0),
            ),
            SemVerCase(
                "3.3.1",
                SemVer(3, 3, 1),
            ),
            SemVerCase(
                "3.3.2",
                SemVer(3, 3, 2),
            ),
            SemVerCase(
                "3.3.3",
                SemVer(3, 3, 3),
            ),
            SemVerCase(
                "3.3.4",
                SemVer(3, 3, 4),
            ),
            SemVerCase(
                "3.3.5",
                SemVer(3, 3, 5),
            ),
            SemVerCase(
                "3.3.6",
                SemVer(3, 3, 6),
            ),
            SemVerCase(
                "3.3.7",
                SemVer(3, 3, 7),
            ),
            SemVerCase(
                "3.3.8",
                SemVer(3, 3, 8),
            ),
            SemVerCase(
                "3.3.9",
                SemVer(3, 3, 9),
            ),
            SemVerCase(
                "3.4.0",
                SemVer(3, 4, 0),
            ),
            SemVerCase(
                "3.4.1",
                SemVer(3, 4, 1),
            ),
            SemVerCase(
                "3.4.2",
                SemVer(3, 4, 2),
            ),
            SemVerCase(
                "3.4.3",
                SemVer(3, 4, 3),
            ),
            SemVerCase(
                "3.4.4",
                SemVer(3, 4, 4),
            ),
            SemVerCase(
                "3.4.5",
                SemVer(3, 4, 5),
            ),
            SemVerCase(
                "3.4.6",
                SemVer(3, 4, 6),
            ),
            SemVerCase(
                "3.4.7",
                SemVer(3, 4, 7),
            ),
            SemVerCase(
                "3.4.8",
                SemVer(3, 4, 8),
            ),
            SemVerCase(
                "3.4.9",
                SemVer(3, 4, 9),
            ),
            SemVerCase(
                "3.5.0",
                SemVer(3, 5, 0),
            ),
            SemVerCase(
                "3.5.1",
                SemVer(3, 5, 1),
            ),
            SemVerCase(
                "3.5.2",
                SemVer(3, 5, 2),
            ),
            SemVerCase(
                "3.5.3",
                SemVer(3, 5, 3),
            ),
            SemVerCase(
                "3.5.4",
                SemVer(3, 5, 4),
            ),
            SemVerCase(
                "3.5.5",
                SemVer(3, 5, 5),
            ),
            SemVerCase(
                "3.5.6",
                SemVer(3, 5, 6),
            ),
            SemVerCase(
                "3.5.7",
                SemVer(3, 5, 7),
            ),
            SemVerCase(
                "3.5.8",
                SemVer(3, 5, 8),
            ),
            SemVerCase(
                "3.5.9",
                SemVer(3, 5, 9),
            ),
            SemVerCase(
                "3.6.0",
                SemVer(3, 6, 0),
            ),
            SemVerCase(
                "3.6.1",
                SemVer(3, 6, 1),
            ),
            SemVerCase(
                "3.6.2",
                SemVer(3, 6, 2),
            ),
            SemVerCase(
                "3.6.3",
                SemVer(3, 6, 3),
            ),
            SemVerCase(
                "3.6.4",
                SemVer(3, 6, 4),
            ),
            SemVerCase(
                "3.6.5",
                SemVer(3, 6, 5),
            ),
            SemVerCase(
                "3.6.6",
                SemVer(3, 6, 6),
            ),
            SemVerCase(
                "3.6.7",
                SemVer(3, 6, 7),
            ),
            SemVerCase(
                "3.6.8",
                SemVer(3, 6, 8),
            ),
            SemVerCase(
                "3.6.9",
                SemVer(3, 6, 9),
            ),
            SemVerCase(
                "3.7.0",
                SemVer(3, 7, 0),
            ),
            SemVerCase(
                "3.7.1",
                SemVer(3, 7, 1),
            ),
            SemVerCase(
                "3.7.2",
                SemVer(3, 7, 2),
            ),
            SemVerCase(
                "3.7.3",
                SemVer(3, 7, 3),
            ),
            SemVerCase(
                "3.7.4",
                SemVer(3, 7, 4),
            ),
            SemVerCase(
                "3.7.5",
                SemVer(3, 7, 5),
            ),
            SemVerCase(
                "3.7.6",
                SemVer(3, 7, 6),
            ),
            SemVerCase(
                "3.7.7",
                SemVer(3, 7, 7),
            ),
            SemVerCase(
                "3.7.8",
                SemVer(3, 7, 8),
            ),
            SemVerCase(
                "3.7.9",
                SemVer(3, 7, 9),
            ),
            SemVerCase(
                "3.8.0",
                SemVer(3, 8, 0),
            ),
            SemVerCase(
                "3.8.1",
                SemVer(3, 8, 1),
            ),
            SemVerCase(
                "3.8.2",
                SemVer(3, 8, 2),
            ),
            SemVerCase(
                "3.8.3",
                SemVer(3, 8, 3),
            ),
            SemVerCase(
                "3.8.4",
                SemVer(3, 8, 4),
            ),
            SemVerCase(
                "3.8.5",
                SemVer(3, 8, 5),
            ),
            SemVerCase(
                "3.8.6",
                SemVer(3, 8, 6),
            ),
            SemVerCase(
                "3.8.7",
                SemVer(3, 8, 7),
            ),
            SemVerCase(
                "3.8.8",
                SemVer(3, 8, 8),
            ),
            SemVerCase(
                "3.8.9",
                SemVer(3, 8, 9),
            ),
            SemVerCase(
                "3.9.0",
                SemVer(3, 9, 0),
            ),
            SemVerCase(
                "3.9.1",
                SemVer(3, 9, 1),
            ),
            SemVerCase(
                "3.9.2",
                SemVer(3, 9, 2),
            ),
            SemVerCase(
                "3.9.3",
                SemVer(3, 9, 3),
            ),
            SemVerCase(
                "3.9.4",
                SemVer(3, 9, 4),
            ),
            SemVerCase(
                "3.9.5",
                SemVer(3, 9, 5),
            ),
            SemVerCase(
                "3.9.6",
                SemVer(3, 9, 6),
            ),
            SemVerCase(
                "3.9.7",
                SemVer(3, 9, 7),
            ),
            SemVerCase(
                "3.9.8",
                SemVer(3, 9, 8),
            ),
            SemVerCase(
                "3.9.9",
                SemVer(3, 9, 9),
            ),
            SemVerCase(
                "3.10.0",
                SemVer(3, 10, 0),
            ),
            SemVerCase(
                "3.10.1",
                SemVer(3, 10, 1),
            ),
            SemVerCase(
                "3.10.2",
                SemVer(3, 10, 2),
            ),
            SemVerCase(
                "3.10.3",
                SemVer(3, 10, 3),
            ),
            SemVerCase(
                "3.10.4",
                SemVer(3, 10, 4),
            ),
            SemVerCase(
                "3.10.5",
                SemVer(3, 10, 5),
            ),
            SemVerCase(
                "3.10.6",
                SemVer(3, 10, 6),
            ),
            SemVerCase(
                "3.10.7",
                SemVer(3, 10, 7),
            ),
            SemVerCase(
                "3.10.8",
                SemVer(3, 10, 8),
            ),
            SemVerCase(
                "3.10.9",
                SemVer(3, 10, 9),
            ),
            SemVerCase(
                "4.0.0",
                SemVer(4, 0, 0),
            ),
            SemVerCase(
                "4.0.1",
                SemVer(4, 0, 1),
            ),
            SemVerCase(
                "4.0.2",
                SemVer(4, 0, 2),
            ),
            SemVerCase(
                "4.0.3",
                SemVer(4, 0, 3),
            ),
            SemVerCase(
                "4.0.4",
                SemVer(4, 0, 4),
            ),
            SemVerCase(
                "4.0.5",
                SemVer(4, 0, 5),
            ),
            SemVerCase(
                "4.0.6",
                SemVer(4, 0, 6),
            ),
            SemVerCase(
                "4.0.7",
                SemVer(4, 0, 7),
            ),
            SemVerCase(
                "4.0.8",
                SemVer(4, 0, 8),
            ),
            SemVerCase(
                "4.0.9",
                SemVer(4, 0, 9),
            ),
            SemVerCase(
                "4.1.0",
                SemVer(4, 1, 0),
            ),
            SemVerCase(
                "4.1.1",
                SemVer(4, 1, 1),
            ),
            SemVerCase(
                "4.1.2",
                SemVer(4, 1, 2),
            ),
            SemVerCase(
                "4.1.3",
                SemVer(4, 1, 3),
            ),
            SemVerCase(
                "4.1.4",
                SemVer(4, 1, 4),
            ),
            SemVerCase(
                "4.1.5",
                SemVer(4, 1, 5),
            ),
            SemVerCase(
                "4.1.6",
                SemVer(4, 1, 6),
            ),
            SemVerCase(
                "4.1.7",
                SemVer(4, 1, 7),
            ),
            SemVerCase(
                "4.1.8",
                SemVer(4, 1, 8),
            ),
            SemVerCase(
                "4.1.9",
                SemVer(4, 1, 9),
            ),
            SemVerCase(
                "4.2.0",
                SemVer(4, 2, 0),
            ),
            SemVerCase(
                "4.2.1",
                SemVer(4, 2, 1),
            ),
            SemVerCase(
                "4.2.2",
                SemVer(4, 2, 2),
            ),
            SemVerCase(
                "4.2.3",
                SemVer(4, 2, 3),
            ),
            SemVerCase(
                "4.2.4",
                SemVer(4, 2, 4),
            ),
            SemVerCase(
                "4.2.5",
                SemVer(4, 2, 5),
            ),
            SemVerCase(
                "4.2.6",
                SemVer(4, 2, 6),
            ),
            SemVerCase(
                "4.2.7",
                SemVer(4, 2, 7),
            ),
            SemVerCase(
                "4.2.8",
                SemVer(4, 2, 8),
            ),
            SemVerCase(
                "4.2.9",
                SemVer(4, 2, 9),
            ),
            SemVerCase(
                "4.3.0",
                SemVer(4, 3, 0),
            ),
            SemVerCase(
                "4.3.1",
                SemVer(4, 3, 1),
            ),
            SemVerCase(
                "4.3.2",
                SemVer(4, 3, 2),
            ),
            SemVerCase(
                "4.3.3",
                SemVer(4, 3, 3),
            ),
            SemVerCase(
                "4.3.4",
                SemVer(4, 3, 4),
            ),
            SemVerCase(
                "4.3.5",
                SemVer(4, 3, 5),
            ),
            SemVerCase(
                "4.3.6",
                SemVer(4, 3, 6),
            ),
            SemVerCase(
                "4.3.7",
                SemVer(4, 3, 7),
            ),
            SemVerCase(
                "4.3.8",
                SemVer(4, 3, 8),
            ),
            SemVerCase(
                "4.3.9",
                SemVer(4, 3, 9),
            ),
            SemVerCase(
                "4.4.0",
                SemVer(4, 4, 0),
            ),
            SemVerCase(
                "4.4.1",
                SemVer(4, 4, 1),
            ),
            SemVerCase(
                "4.4.2",
                SemVer(4, 4, 2),
            ),
            SemVerCase(
                "4.4.3",
                SemVer(4, 4, 3),
            ),
            SemVerCase(
                "4.4.4",
                SemVer(4, 4, 4),
            ),
            SemVerCase(
                "4.4.5",
                SemVer(4, 4, 5),
            ),
            SemVerCase(
                "4.4.6",
                SemVer(4, 4, 6),
            ),
            SemVerCase(
                "4.4.7",
                SemVer(4, 4, 7),
            ),
            SemVerCase(
                "4.4.8",
                SemVer(4, 4, 8),
            ),
            SemVerCase(
                "4.4.9",
                SemVer(4, 4, 9),
            ),
            SemVerCase(
                "4.5.0",
                SemVer(4, 5, 0),
            ),
            SemVerCase(
                "4.5.1",
                SemVer(4, 5, 1),
            ),
            SemVerCase(
                "4.5.2",
                SemVer(4, 5, 2),
            ),
            SemVerCase(
                "4.5.3",
                SemVer(4, 5, 3),
            ),
            SemVerCase(
                "4.5.4",
                SemVer(4, 5, 4),
            ),
            SemVerCase(
                "4.5.5",
                SemVer(4, 5, 5),
            ),
            SemVerCase(
                "4.5.6",
                SemVer(4, 5, 6),
            ),
            SemVerCase(
                "4.5.7",
                SemVer(4, 5, 7),
            ),
            SemVerCase(
                "4.5.8",
                SemVer(4, 5, 8),
            ),
            SemVerCase(
                "4.5.9",
                SemVer(4, 5, 9),
            ),
            SemVerCase(
                "4.6.0",
                SemVer(4, 6, 0),
            ),
            SemVerCase(
                "4.6.1",
                SemVer(4, 6, 1),
            ),
            SemVerCase(
                "4.6.2",
                SemVer(4, 6, 2),
            ),
            SemVerCase(
                "4.6.3",
                SemVer(4, 6, 3),
            ),
            SemVerCase(
                "4.6.4",
                SemVer(4, 6, 4),
            ),
            SemVerCase(
                "4.6.5",
                SemVer(4, 6, 5),
            ),
            SemVerCase(
                "4.6.6",
                SemVer(4, 6, 6),
            ),
            SemVerCase(
                "4.6.7",
                SemVer(4, 6, 7),
            ),
            SemVerCase(
                "4.6.8",
                SemVer(4, 6, 8),
            ),
            SemVerCase(
                "4.6.9",
                SemVer(4, 6, 9),
            ),
            SemVerCase(
                "4.7.0",
                SemVer(4, 7, 0),
            ),
            SemVerCase(
                "4.7.1",
                SemVer(4, 7, 1),
            ),
            SemVerCase(
                "4.7.2",
                SemVer(4, 7, 2),
            ),
            SemVerCase(
                "4.7.3",
                SemVer(4, 7, 3),
            ),
            SemVerCase(
                "4.7.4",
                SemVer(4, 7, 4),
            ),
            SemVerCase(
                "4.7.5",
                SemVer(4, 7, 5),
            ),
            SemVerCase(
                "4.7.6",
                SemVer(4, 7, 6),
            ),
            SemVerCase(
                "4.7.7",
                SemVer(4, 7, 7),
            ),
            SemVerCase(
                "4.7.8",
                SemVer(4, 7, 8),
            ),
            SemVerCase(
                "4.7.9",
                SemVer(4, 7, 9),
            ),
            SemVerCase(
                "4.8.0",
                SemVer(4, 8, 0),
            ),
            SemVerCase(
                "4.8.1",
                SemVer(4, 8, 1),
            ),
            SemVerCase(
                "4.8.2",
                SemVer(4, 8, 2),
            ),
            SemVerCase(
                "4.8.3",
                SemVer(4, 8, 3),
            ),
            SemVerCase(
                "4.8.4",
                SemVer(4, 8, 4),
            ),
            SemVerCase(
                "4.8.5",
                SemVer(4, 8, 5),
            ),
            SemVerCase(
                "4.8.6",
                SemVer(4, 8, 6),
            ),
            SemVerCase(
                "4.8.7",
                SemVer(4, 8, 7),
            ),
            SemVerCase(
                "4.8.8",
                SemVer(4, 8, 8),
            ),
            SemVerCase(
                "4.8.9",
                SemVer(4, 8, 9),
            ),
            SemVerCase(
                "4.9.0",
                SemVer(4, 9, 0),
            ),
            SemVerCase(
                "4.9.1",
                SemVer(4, 9, 1),
            ),
            SemVerCase(
                "4.9.2",
                SemVer(4, 9, 2),
            ),
            SemVerCase(
                "4.9.3",
                SemVer(4, 9, 3),
            ),
            SemVerCase(
                "4.9.4",
                SemVer(4, 9, 4),
            ),
            SemVerCase(
                "4.9.5",
                SemVer(4, 9, 5),
            ),
            SemVerCase(
                "4.9.6",
                SemVer(4, 9, 6),
            ),
            SemVerCase(
                "4.9.7",
                SemVer(4, 9, 7),
            ),
            SemVerCase(
                "4.9.8",
                SemVer(4, 9, 8),
            ),
            SemVerCase(
                "4.9.9",
                SemVer(4, 9, 9),
            ),
            SemVerCase(
                "4.10.0",
                SemVer(4, 10, 0),
            ),
            SemVerCase(
                "4.10.1",
                SemVer(4, 10, 1),
            ),
            SemVerCase(
                "4.10.2",
                SemVer(4, 10, 2),
            ),
            SemVerCase(
                "4.10.3",
                SemVer(4, 10, 3),
            ),
            SemVerCase(
                "4.10.4",
                SemVer(4, 10, 4),
            ),
            SemVerCase(
                "4.10.5",
                SemVer(4, 10, 5),
            ),
            SemVerCase(
                "4.10.6",
                SemVer(4, 10, 6),
            ),
            SemVerCase(
                "4.10.7",
                SemVer(4, 10, 7),
            ),
            SemVerCase(
                "4.10.8",
                SemVer(4, 10, 8),
            ),
            SemVerCase(
                "4.10.9",
                SemVer(4, 10, 9),
            ),
            SemVerCase(
                "5.0.0",
                SemVer(5, 0, 0),
            ),
            SemVerCase(
                "5.0.1",
                SemVer(5, 0, 1),
            ),
            SemVerCase(
                "5.0.2",
                SemVer(5, 0, 2),
            ),
            SemVerCase(
                "5.0.3",
                SemVer(5, 0, 3),
            ),
            SemVerCase(
                "5.0.4",
                SemVer(5, 0, 4),
            ),
            SemVerCase(
                "5.0.5",
                SemVer(5, 0, 5),
            ),
            SemVerCase(
                "5.0.6",
                SemVer(5, 0, 6),
            ),
            SemVerCase(
                "5.0.7",
                SemVer(5, 0, 7),
            ),
            SemVerCase(
                "5.0.8",
                SemVer(5, 0, 8),
            ),
            SemVerCase(
                "5.0.9",
                SemVer(5, 0, 9),
            ),
            SemVerCase(
                "5.1.0",
                SemVer(5, 1, 0),
            ),
            SemVerCase(
                "5.1.1",
                SemVer(5, 1, 1),
            ),
            SemVerCase(
                "5.1.2",
                SemVer(5, 1, 2),
            ),
            SemVerCase(
                "5.1.3",
                SemVer(5, 1, 3),
            ),
            SemVerCase(
                "5.1.4",
                SemVer(5, 1, 4),
            ),
            SemVerCase(
                "5.1.5",
                SemVer(5, 1, 5),
            ),
            SemVerCase(
                "5.1.6",
                SemVer(5, 1, 6),
            ),
            SemVerCase(
                "5.1.7",
                SemVer(5, 1, 7),
            ),
            SemVerCase(
                "5.1.8",
                SemVer(5, 1, 8),
            ),
            SemVerCase(
                "5.1.9",
                SemVer(5, 1, 9),
            ),
            SemVerCase(
                "5.2.0",
                SemVer(5, 2, 0),
            ),
            SemVerCase(
                "5.2.1",
                SemVer(5, 2, 1),
            ),
            SemVerCase(
                "5.2.2",
                SemVer(5, 2, 2),
            ),
            SemVerCase(
                "5.2.3",
                SemVer(5, 2, 3),
            ),
            SemVerCase(
                "5.2.4",
                SemVer(5, 2, 4),
            ),
            SemVerCase(
                "5.2.5",
                SemVer(5, 2, 5),
            ),
            SemVerCase(
                "5.2.6",
                SemVer(5, 2, 6),
            ),
            SemVerCase(
                "5.2.7",
                SemVer(5, 2, 7),
            ),
            SemVerCase(
                "5.2.8",
                SemVer(5, 2, 8),
            ),
            SemVerCase(
                "5.2.9",
                SemVer(5, 2, 9),
            ),
            SemVerCase(
                "5.3.0",
                SemVer(5, 3, 0),
            ),
            SemVerCase(
                "5.3.1",
                SemVer(5, 3, 1),
            ),
            SemVerCase(
                "5.3.2",
                SemVer(5, 3, 2),
            ),
            SemVerCase(
                "5.3.3",
                SemVer(5, 3, 3),
            ),
            SemVerCase(
                "5.3.4",
                SemVer(5, 3, 4),
            ),
            SemVerCase(
                "5.3.5",
                SemVer(5, 3, 5),
            ),
            SemVerCase(
                "5.3.6",
                SemVer(5, 3, 6),
            ),
            SemVerCase(
                "5.3.7",
                SemVer(5, 3, 7),
            ),
            SemVerCase(
                "5.3.8",
                SemVer(5, 3, 8),
            ),
            SemVerCase(
                "5.3.9",
                SemVer(5, 3, 9),
            ),
            SemVerCase(
                "5.4.0",
                SemVer(5, 4, 0),
            ),
            SemVerCase(
                "5.4.1",
                SemVer(5, 4, 1),
            ),
            SemVerCase(
                "5.4.2",
                SemVer(5, 4, 2),
            ),
            SemVerCase(
                "5.4.3",
                SemVer(5, 4, 3),
            ),
            SemVerCase(
                "5.4.4",
                SemVer(5, 4, 4),
            ),
            SemVerCase(
                "5.4.5",
                SemVer(5, 4, 5),
            ),
            SemVerCase(
                "5.4.6",
                SemVer(5, 4, 6),
            ),
            SemVerCase(
                "5.4.7",
                SemVer(5, 4, 7),
            ),
            SemVerCase(
                "5.4.8",
                SemVer(5, 4, 8),
            ),
            SemVerCase(
                "5.4.9",
                SemVer(5, 4, 9),
            ),
            SemVerCase(
                "5.5.0",
                SemVer(5, 5, 0),
            ),
            SemVerCase(
                "5.5.1",
                SemVer(5, 5, 1),
            ),
            SemVerCase(
                "5.5.2",
                SemVer(5, 5, 2),
            ),
            SemVerCase(
                "5.5.3",
                SemVer(5, 5, 3),
            ),
            SemVerCase(
                "5.5.4",
                SemVer(5, 5, 4),
            ),
            SemVerCase(
                "5.5.5",
                SemVer(5, 5, 5),
            ),
            SemVerCase(
                "5.5.6",
                SemVer(5, 5, 6),
            ),
            SemVerCase(
                "5.5.7",
                SemVer(5, 5, 7),
            ),
            SemVerCase(
                "5.5.8",
                SemVer(5, 5, 8),
            ),
            SemVerCase(
                "5.5.9",
                SemVer(5, 5, 9),
            ),
            SemVerCase(
                "5.6.0",
                SemVer(5, 6, 0),
            ),
            SemVerCase(
                "5.6.1",
                SemVer(5, 6, 1),
            ),
            SemVerCase(
                "5.6.2",
                SemVer(5, 6, 2),
            ),
            SemVerCase(
                "5.6.3",
                SemVer(5, 6, 3),
            ),
            SemVerCase(
                "5.6.4",
                SemVer(5, 6, 4),
            ),
            SemVerCase(
                "5.6.5",
                SemVer(5, 6, 5),
            ),
            SemVerCase(
                "5.6.6",
                SemVer(5, 6, 6),
            ),
            SemVerCase(
                "5.6.7",
                SemVer(5, 6, 7),
            ),
            SemVerCase(
                "5.6.8",
                SemVer(5, 6, 8),
            ),
            SemVerCase(
                "5.6.9",
                SemVer(5, 6, 9),
            ),
            SemVerCase(
                "5.7.0",
                SemVer(5, 7, 0),
            ),
            SemVerCase(
                "5.7.1",
                SemVer(5, 7, 1),
            ),
            SemVerCase(
                "5.7.2",
                SemVer(5, 7, 2),
            ),
            SemVerCase(
                "5.7.3",
                SemVer(5, 7, 3),
            ),
            SemVerCase(
                "5.7.4",
                SemVer(5, 7, 4),
            ),
            SemVerCase(
                "5.7.5",
                SemVer(5, 7, 5),
            ),
            SemVerCase(
                "5.7.6",
                SemVer(5, 7, 6),
            ),
            SemVerCase(
                "5.7.7",
                SemVer(5, 7, 7),
            ),
            SemVerCase(
                "5.7.8",
                SemVer(5, 7, 8),
            ),
            SemVerCase(
                "5.7.9",
                SemVer(5, 7, 9),
            ),
            SemVerCase(
                "5.8.0",
                SemVer(5, 8, 0),
            ),
            SemVerCase(
                "5.8.1",
                SemVer(5, 8, 1),
            ),
            SemVerCase(
                "5.8.2",
                SemVer(5, 8, 2),
            ),
            SemVerCase(
                "5.8.3",
                SemVer(5, 8, 3),
            ),
            SemVerCase(
                "5.8.4",
                SemVer(5, 8, 4),
            ),
            SemVerCase(
                "5.8.5",
                SemVer(5, 8, 5),
            ),
            SemVerCase(
                "5.8.6",
                SemVer(5, 8, 6),
            ),
            SemVerCase(
                "5.8.7",
                SemVer(5, 8, 7),
            ),
            SemVerCase(
                "5.8.8",
                SemVer(5, 8, 8),
            ),
            SemVerCase(
                "5.8.9",
                SemVer(5, 8, 9),
            ),
            SemVerCase(
                "5.9.0",
                SemVer(5, 9, 0),
            ),
            SemVerCase(
                "5.9.1",
                SemVer(5, 9, 1),
            ),
            SemVerCase(
                "5.9.2",
                SemVer(5, 9, 2),
            ),
            SemVerCase(
                "5.9.3",
                SemVer(5, 9, 3),
            ),
            SemVerCase(
                "5.9.4",
                SemVer(5, 9, 4),
            ),
            SemVerCase(
                "5.9.5",
                SemVer(5, 9, 5),
            ),
            SemVerCase(
                "5.9.6",
                SemVer(5, 9, 6),
            ),
            SemVerCase(
                "5.9.7",
                SemVer(5, 9, 7),
            ),
            SemVerCase(
                "5.9.8",
                SemVer(5, 9, 8),
            ),
            SemVerCase(
                "5.9.9",
                SemVer(5, 9, 9),
            ),
            SemVerCase(
                "5.10.0",
                SemVer(5, 10, 0),
            ),
            SemVerCase(
                "5.10.1",
                SemVer(5, 10, 1),
            ),
            SemVerCase(
                "5.10.2",
                SemVer(5, 10, 2),
            ),
            SemVerCase(
                "5.10.3",
                SemVer(5, 10, 3),
            ),
            SemVerCase(
                "5.10.4",
                SemVer(5, 10, 4),
            ),
            SemVerCase(
                "5.10.5",
                SemVer(5, 10, 5),
            ),
            SemVerCase(
                "5.10.6",
                SemVer(5, 10, 6),
            ),
            SemVerCase(
                "5.10.7",
                SemVer(5, 10, 7),
            ),
            SemVerCase(
                "5.10.8",
                SemVer(5, 10, 8),
            ),
            SemVerCase(
                "5.10.9",
                SemVer(5, 10, 9),
            ),
            SemVerCase(
                "6.0.0",
                SemVer(6, 0, 0),
            ),
            SemVerCase(
                "6.0.1",
                SemVer(6, 0, 1),
            ),
            SemVerCase(
                "6.0.2",
                SemVer(6, 0, 2),
            ),
            SemVerCase(
                "6.0.3",
                SemVer(6, 0, 3),
            ),
            SemVerCase(
                "6.0.4",
                SemVer(6, 0, 4),
            ),
            SemVerCase(
                "6.0.5",
                SemVer(6, 0, 5),
            ),
            SemVerCase(
                "6.0.6",
                SemVer(6, 0, 6),
            ),
            SemVerCase(
                "6.0.7",
                SemVer(6, 0, 7),
            ),
            SemVerCase(
                "6.0.8",
                SemVer(6, 0, 8),
            ),
            SemVerCase(
                "6.0.9",
                SemVer(6, 0, 9),
            ),
            SemVerCase(
                "6.1.0",
                SemVer(6, 1, 0),
            ),
            SemVerCase(
                "6.1.1",
                SemVer(6, 1, 1),
            ),
            SemVerCase(
                "6.1.2",
                SemVer(6, 1, 2),
            ),
            SemVerCase(
                "6.1.3",
                SemVer(6, 1, 3),
            ),
            SemVerCase(
                "6.1.4",
                SemVer(6, 1, 4),
            ),
            SemVerCase(
                "6.1.5",
                SemVer(6, 1, 5),
            ),
            SemVerCase(
                "6.1.6",
                SemVer(6, 1, 6),
            ),
            SemVerCase(
                "6.1.7",
                SemVer(6, 1, 7),
            ),
            SemVerCase(
                "6.1.8",
                SemVer(6, 1, 8),
            ),
            SemVerCase(
                "6.1.9",
                SemVer(6, 1, 9),
            ),
            SemVerCase(
                "6.2.0",
                SemVer(6, 2, 0),
            ),
            SemVerCase(
                "6.2.1",
                SemVer(6, 2, 1),
            ),
            SemVerCase(
                "6.2.2",
                SemVer(6, 2, 2),
            ),
            SemVerCase(
                "6.2.3",
                SemVer(6, 2, 3),
            ),
            SemVerCase(
                "6.2.4",
                SemVer(6, 2, 4),
            ),
            SemVerCase(
                "6.2.5",
                SemVer(6, 2, 5),
            ),
            SemVerCase(
                "6.2.6",
                SemVer(6, 2, 6),
            ),
            SemVerCase(
                "6.2.7",
                SemVer(6, 2, 7),
            ),
            SemVerCase(
                "6.2.8",
                SemVer(6, 2, 8),
            ),
            SemVerCase(
                "6.2.9",
                SemVer(6, 2, 9),
            ),
            SemVerCase(
                "6.3.0",
                SemVer(6, 3, 0),
            ),
            SemVerCase(
                "6.3.1",
                SemVer(6, 3, 1),
            ),
            SemVerCase(
                "6.3.2",
                SemVer(6, 3, 2),
            ),
            SemVerCase(
                "6.3.3",
                SemVer(6, 3, 3),
            ),
            SemVerCase(
                "6.3.4",
                SemVer(6, 3, 4),
            ),
            SemVerCase(
                "6.3.5",
                SemVer(6, 3, 5),
            ),
            SemVerCase(
                "6.3.6",
                SemVer(6, 3, 6),
            ),
            SemVerCase(
                "6.3.7",
                SemVer(6, 3, 7),
            ),
            SemVerCase(
                "6.3.8",
                SemVer(6, 3, 8),
            ),
            SemVerCase(
                "6.3.9",
                SemVer(6, 3, 9),
            ),
            SemVerCase(
                "6.4.0",
                SemVer(6, 4, 0),
            ),
            SemVerCase(
                "6.4.1",
                SemVer(6, 4, 1),
            ),
            SemVerCase(
                "6.4.2",
                SemVer(6, 4, 2),
            ),
            SemVerCase(
                "6.4.3",
                SemVer(6, 4, 3),
            ),
            SemVerCase(
                "6.4.4",
                SemVer(6, 4, 4),
            ),
            SemVerCase(
                "6.4.5",
                SemVer(6, 4, 5),
            ),
            SemVerCase(
                "6.4.6",
                SemVer(6, 4, 6),
            ),
            SemVerCase(
                "6.4.7",
                SemVer(6, 4, 7),
            ),
            SemVerCase(
                "6.4.8",
                SemVer(6, 4, 8),
            ),
            SemVerCase(
                "6.4.9",
                SemVer(6, 4, 9),
            ),
            SemVerCase(
                "6.5.0",
                SemVer(6, 5, 0),
            ),
            SemVerCase(
                "6.5.1",
                SemVer(6, 5, 1),
            ),
            SemVerCase(
                "6.5.2",
                SemVer(6, 5, 2),
            ),
            SemVerCase(
                "6.5.3",
                SemVer(6, 5, 3),
            ),
            SemVerCase(
                "6.5.4",
                SemVer(6, 5, 4),
            ),
            SemVerCase(
                "6.5.5",
                SemVer(6, 5, 5),
            ),
            SemVerCase(
                "6.5.6",
                SemVer(6, 5, 6),
            ),
            SemVerCase(
                "6.5.7",
                SemVer(6, 5, 7),
            ),
            SemVerCase(
                "6.5.8",
                SemVer(6, 5, 8),
            ),
            SemVerCase(
                "6.5.9",
                SemVer(6, 5, 9),
            ),
            SemVerCase(
                "6.6.0",
                SemVer(6, 6, 0),
            ),
            SemVerCase(
                "6.6.1",
                SemVer(6, 6, 1),
            ),
            SemVerCase(
                "6.6.2",
                SemVer(6, 6, 2),
            ),
            SemVerCase(
                "6.6.3",
                SemVer(6, 6, 3),
            ),
            SemVerCase(
                "6.6.4",
                SemVer(6, 6, 4),
            ),
            SemVerCase(
                "6.6.5",
                SemVer(6, 6, 5),
            ),
            SemVerCase(
                "6.6.6",
                SemVer(6, 6, 6),
            ),
            SemVerCase(
                "6.6.7",
                SemVer(6, 6, 7),
            ),
            SemVerCase(
                "6.6.8",
                SemVer(6, 6, 8),
            ),
            SemVerCase(
                "6.6.9",
                SemVer(6, 6, 9),
            ),
            SemVerCase(
                "6.7.0",
                SemVer(6, 7, 0),
            ),
            SemVerCase(
                "6.7.1",
                SemVer(6, 7, 1),
            ),
            SemVerCase(
                "6.7.2",
                SemVer(6, 7, 2),
            ),
            SemVerCase(
                "6.7.3",
                SemVer(6, 7, 3),
            ),
            SemVerCase(
                "6.7.4",
                SemVer(6, 7, 4),
            ),
            SemVerCase(
                "6.7.5",
                SemVer(6, 7, 5),
            ),
            SemVerCase(
                "6.7.6",
                SemVer(6, 7, 6),
            ),
            SemVerCase(
                "6.7.7",
                SemVer(6, 7, 7),
            ),
            SemVerCase(
                "6.7.8",
                SemVer(6, 7, 8),
            ),
            SemVerCase(
                "6.7.9",
                SemVer(6, 7, 9),
            ),
            SemVerCase(
                "6.8.0",
                SemVer(6, 8, 0),
            ),
            SemVerCase(
                "6.8.1",
                SemVer(6, 8, 1),
            ),
            SemVerCase(
                "6.8.2",
                SemVer(6, 8, 2),
            ),
            SemVerCase(
                "6.8.3",
                SemVer(6, 8, 3),
            ),
            SemVerCase(
                "6.8.4",
                SemVer(6, 8, 4),
            ),
            SemVerCase(
                "6.8.5",
                SemVer(6, 8, 5),
            ),
            SemVerCase(
                "6.8.6",
                SemVer(6, 8, 6),
            ),
            SemVerCase(
                "6.8.7",
                SemVer(6, 8, 7),
            ),
            SemVerCase(
                "6.8.8",
                SemVer(6, 8, 8),
            ),
            SemVerCase(
                "6.8.9",
                SemVer(6, 8, 9),
            ),
            SemVerCase(
                "6.9.0",
                SemVer(6, 9, 0),
            ),
            SemVerCase(
                "6.9.1",
                SemVer(6, 9, 1),
            ),
            SemVerCase(
                "6.9.2",
                SemVer(6, 9, 2),
            ),
            SemVerCase(
                "6.9.3",
                SemVer(6, 9, 3),
            ),
            SemVerCase(
                "6.9.4",
                SemVer(6, 9, 4),
            ),
            SemVerCase(
                "6.9.5",
                SemVer(6, 9, 5),
            ),
            SemVerCase(
                "6.9.6",
                SemVer(6, 9, 6),
            ),
            SemVerCase(
                "6.9.7",
                SemVer(6, 9, 7),
            ),
            SemVerCase(
                "6.9.8",
                SemVer(6, 9, 8),
            ),
            SemVerCase(
                "6.9.9",
                SemVer(6, 9, 9),
            ),
            SemVerCase(
                "6.10.0",
                SemVer(6, 10, 0),
            ),
            SemVerCase(
                "6.10.1",
                SemVer(6, 10, 1),
            ),
            SemVerCase(
                "6.10.2",
                SemVer(6, 10, 2),
            ),
            SemVerCase(
                "6.10.3",
                SemVer(6, 10, 3),
            ),
            SemVerCase(
                "6.10.4",
                SemVer(6, 10, 4),
            ),
            SemVerCase(
                "6.10.5",
                SemVer(6, 10, 5),
            ),
            SemVerCase(
                "6.10.6",
                SemVer(6, 10, 6),
            ),
            SemVerCase(
                "6.10.7",
                SemVer(6, 10, 7),
            ),
            SemVerCase(
                "6.10.8",
                SemVer(6, 10, 8),
            ),
            SemVerCase(
                "6.10.9",
                SemVer(6, 10, 9),
            ),
            SemVerCase(
                "7.0.0",
                SemVer(7, 0, 0),
            ),
            SemVerCase(
                "7.0.1",
                SemVer(7, 0, 1),
            ),
            SemVerCase(
                "7.0.2",
                SemVer(7, 0, 2),
            ),
            SemVerCase(
                "7.0.3",
                SemVer(7, 0, 3),
            ),
            SemVerCase(
                "7.0.4",
                SemVer(7, 0, 4),
            ),
            SemVerCase(
                "7.0.5",
                SemVer(7, 0, 5),
            ),
            SemVerCase(
                "7.0.6",
                SemVer(7, 0, 6),
            ),
            SemVerCase(
                "7.0.7",
                SemVer(7, 0, 7),
            ),
            SemVerCase(
                "7.0.8",
                SemVer(7, 0, 8),
            ),
            SemVerCase(
                "7.0.9",
                SemVer(7, 0, 9),
            ),
            SemVerCase(
                "7.1.0",
                SemVer(7, 1, 0),
            ),
            SemVerCase(
                "7.1.1",
                SemVer(7, 1, 1),
            ),
            SemVerCase(
                "7.1.2",
                SemVer(7, 1, 2),
            ),
            SemVerCase(
                "7.1.3",
                SemVer(7, 1, 3),
            ),
            SemVerCase(
                "7.1.4",
                SemVer(7, 1, 4),
            ),
            SemVerCase(
                "7.1.5",
                SemVer(7, 1, 5),
            ),
            SemVerCase(
                "7.1.6",
                SemVer(7, 1, 6),
            ),
            SemVerCase(
                "7.1.7",
                SemVer(7, 1, 7),
            ),
            SemVerCase(
                "7.1.8",
                SemVer(7, 1, 8),
            ),
            SemVerCase(
                "7.1.9",
                SemVer(7, 1, 9),
            ),
            SemVerCase(
                "7.2.0",
                SemVer(7, 2, 0),
            ),
            SemVerCase(
                "7.2.1",
                SemVer(7, 2, 1),
            ),
            SemVerCase(
                "7.2.2",
                SemVer(7, 2, 2),
            ),
            SemVerCase(
                "7.2.3",
                SemVer(7, 2, 3),
            ),
            SemVerCase(
                "7.2.4",
                SemVer(7, 2, 4),
            ),
            SemVerCase(
                "7.2.5",
                SemVer(7, 2, 5),
            ),
            SemVerCase(
                "7.2.6",
                SemVer(7, 2, 6),
            ),
            SemVerCase(
                "7.2.7",
                SemVer(7, 2, 7),
            ),
            SemVerCase(
                "7.2.8",
                SemVer(7, 2, 8),
            ),
            SemVerCase(
                "7.2.9",
                SemVer(7, 2, 9),
            ),
            SemVerCase(
                "7.3.0",
                SemVer(7, 3, 0),
            ),
            SemVerCase(
                "7.3.1",
                SemVer(7, 3, 1),
            ),
            SemVerCase(
                "7.3.2",
                SemVer(7, 3, 2),
            ),
            SemVerCase(
                "7.3.3",
                SemVer(7, 3, 3),
            ),
            SemVerCase(
                "7.3.4",
                SemVer(7, 3, 4),
            ),
            SemVerCase(
                "7.3.5",
                SemVer(7, 3, 5),
            ),
            SemVerCase(
                "7.3.6",
                SemVer(7, 3, 6),
            ),
            SemVerCase(
                "7.3.7",
                SemVer(7, 3, 7),
            ),
            SemVerCase(
                "7.3.8",
                SemVer(7, 3, 8),
            ),
            SemVerCase(
                "7.3.9",
                SemVer(7, 3, 9),
            ),
            SemVerCase(
                "7.4.0",
                SemVer(7, 4, 0),
            ),
            SemVerCase(
                "7.4.1",
                SemVer(7, 4, 1),
            ),
            SemVerCase(
                "7.4.2",
                SemVer(7, 4, 2),
            ),
            SemVerCase(
                "7.4.3",
                SemVer(7, 4, 3),
            ),
            SemVerCase(
                "7.4.4",
                SemVer(7, 4, 4),
            ),
            SemVerCase(
                "7.4.5",
                SemVer(7, 4, 5),
            ),
            SemVerCase(
                "7.4.6",
                SemVer(7, 4, 6),
            ),
            SemVerCase(
                "7.4.7",
                SemVer(7, 4, 7),
            ),
            SemVerCase(
                "7.4.8",
                SemVer(7, 4, 8),
            ),
            SemVerCase(
                "7.4.9",
                SemVer(7, 4, 9),
            ),
            SemVerCase(
                "7.5.0",
                SemVer(7, 5, 0),
            ),
            SemVerCase(
                "7.5.1",
                SemVer(7, 5, 1),
            ),
            SemVerCase(
                "7.5.2",
                SemVer(7, 5, 2),
            ),
            SemVerCase(
                "7.5.3",
                SemVer(7, 5, 3),
            ),
            SemVerCase(
                "7.5.4",
                SemVer(7, 5, 4),
            ),
            SemVerCase(
                "7.5.5",
                SemVer(7, 5, 5),
            ),
            SemVerCase(
                "7.5.6",
                SemVer(7, 5, 6),
            ),
            SemVerCase(
                "7.5.7",
                SemVer(7, 5, 7),
            ),
            SemVerCase(
                "7.5.8",
                SemVer(7, 5, 8),
            ),
            SemVerCase(
                "7.5.9",
                SemVer(7, 5, 9),
            ),
            SemVerCase(
                "7.6.0",
                SemVer(7, 6, 0),
            ),
            SemVerCase(
                "7.6.1",
                SemVer(7, 6, 1),
            ),
            SemVerCase(
                "7.6.2",
                SemVer(7, 6, 2),
            ),
            SemVerCase(
                "7.6.3",
                SemVer(7, 6, 3),
            ),
            SemVerCase(
                "7.6.4",
                SemVer(7, 6, 4),
            ),
            SemVerCase(
                "7.6.5",
                SemVer(7, 6, 5),
            ),
            SemVerCase(
                "7.6.6",
                SemVer(7, 6, 6),
            ),
            SemVerCase(
                "7.6.7",
                SemVer(7, 6, 7),
            ),
            SemVerCase(
                "7.6.8",
                SemVer(7, 6, 8),
            ),
            SemVerCase(
                "7.6.9",
                SemVer(7, 6, 9),
            ),
            SemVerCase(
                "7.7.0",
                SemVer(7, 7, 0),
            ),
            SemVerCase(
                "7.7.1",
                SemVer(7, 7, 1),
            ),
            SemVerCase(
                "7.7.2",
                SemVer(7, 7, 2),
            ),
            SemVerCase(
                "7.7.3",
                SemVer(7, 7, 3),
            ),
            SemVerCase(
                "7.7.4",
                SemVer(7, 7, 4),
            ),
            SemVerCase(
                "7.7.5",
                SemVer(7, 7, 5),
            ),
            SemVerCase(
                "7.7.6",
                SemVer(7, 7, 6),
            ),
            SemVerCase(
                "7.7.7",
                SemVer(7, 7, 7),
            ),
            SemVerCase(
                "7.7.8",
                SemVer(7, 7, 8),
            ),
            SemVerCase(
                "7.7.9",
                SemVer(7, 7, 9),
            ),
            SemVerCase(
                "7.8.0",
                SemVer(7, 8, 0),
            ),
            SemVerCase(
                "7.8.1",
                SemVer(7, 8, 1),
            ),
            SemVerCase(
                "7.8.2",
                SemVer(7, 8, 2),
            ),
            SemVerCase(
                "7.8.3",
                SemVer(7, 8, 3),
            ),
            SemVerCase(
                "7.8.4",
                SemVer(7, 8, 4),
            ),
            SemVerCase(
                "7.8.5",
                SemVer(7, 8, 5),
            ),
            SemVerCase(
                "7.8.6",
                SemVer(7, 8, 6),
            ),
            SemVerCase(
                "7.8.7",
                SemVer(7, 8, 7),
            ),
            SemVerCase(
                "7.8.8",
                SemVer(7, 8, 8),
            ),
            SemVerCase(
                "7.8.9",
                SemVer(7, 8, 9),
            ),
            SemVerCase(
                "7.9.0",
                SemVer(7, 9, 0),
            ),
            SemVerCase(
                "7.9.1",
                SemVer(7, 9, 1),
            ),
            SemVerCase(
                "7.9.2",
                SemVer(7, 9, 2),
            ),
            SemVerCase(
                "7.9.3",
                SemVer(7, 9, 3),
            ),
            SemVerCase(
                "7.9.4",
                SemVer(7, 9, 4),
            ),
            SemVerCase(
                "7.9.5",
                SemVer(7, 9, 5),
            ),
            SemVerCase(
                "7.9.6",
                SemVer(7, 9, 6),
            ),
            SemVerCase(
                "7.9.7",
                SemVer(7, 9, 7),
            ),
            SemVerCase(
                "7.9.8",
                SemVer(7, 9, 8),
            ),
            SemVerCase(
                "7.9.9",
                SemVer(7, 9, 9),
            ),
            SemVerCase(
                "7.10.0",
                SemVer(7, 10, 0),
            ),
            SemVerCase(
                "7.10.1",
                SemVer(7, 10, 1),
            ),
            SemVerCase(
                "7.10.2",
                SemVer(7, 10, 2),
            ),
            SemVerCase(
                "7.10.3",
                SemVer(7, 10, 3),
            ),
            SemVerCase(
                "7.10.4",
                SemVer(7, 10, 4),
            ),
            SemVerCase(
                "7.10.5",
                SemVer(7, 10, 5),
            ),
            SemVerCase(
                "7.10.6",
                SemVer(7, 10, 6),
            ),
            SemVerCase(
                "7.10.7",
                SemVer(7, 10, 7),
            ),
            SemVerCase(
                "7.10.8",
                SemVer(7, 10, 8),
            ),
            SemVerCase(
                "7.10.9",
                SemVer(7, 10, 9),
            ),
            SemVerCase(
                "8.0.0",
                SemVer(8, 0, 0),
            ),
            SemVerCase(
                "8.0.1",
                SemVer(8, 0, 1),
            ),
            SemVerCase(
                "8.0.2",
                SemVer(8, 0, 2),
            ),
            SemVerCase(
                "8.0.3",
                SemVer(8, 0, 3),
            ),
            SemVerCase(
                "8.0.4",
                SemVer(8, 0, 4),
            ),
            SemVerCase(
                "8.0.5",
                SemVer(8, 0, 5),
            ),
            SemVerCase(
                "8.0.6",
                SemVer(8, 0, 6),
            ),
            SemVerCase(
                "8.0.7",
                SemVer(8, 0, 7),
            ),
            SemVerCase(
                "8.0.8",
                SemVer(8, 0, 8),
            ),
            SemVerCase(
                "8.0.9",
                SemVer(8, 0, 9),
            ),
            SemVerCase(
                "8.1.0",
                SemVer(8, 1, 0),
            ),
            SemVerCase(
                "8.1.1",
                SemVer(8, 1, 1),
            ),
            SemVerCase(
                "8.1.2",
                SemVer(8, 1, 2),
            ),
            SemVerCase(
                "8.1.3",
                SemVer(8, 1, 3),
            ),
            SemVerCase(
                "8.1.4",
                SemVer(8, 1, 4),
            ),
            SemVerCase(
                "8.1.5",
                SemVer(8, 1, 5),
            ),
            SemVerCase(
                "8.1.6",
                SemVer(8, 1, 6),
            ),
            SemVerCase(
                "8.1.7",
                SemVer(8, 1, 7),
            ),
            SemVerCase(
                "8.1.8",
                SemVer(8, 1, 8),
            ),
            SemVerCase(
                "8.1.9",
                SemVer(8, 1, 9),
            ),
            SemVerCase(
                "8.2.0",
                SemVer(8, 2, 0),
            ),
            SemVerCase(
                "8.2.1",
                SemVer(8, 2, 1),
            ),
            SemVerCase(
                "8.2.2",
                SemVer(8, 2, 2),
            ),
            SemVerCase(
                "8.2.3",
                SemVer(8, 2, 3),
            ),
            SemVerCase(
                "8.2.4",
                SemVer(8, 2, 4),
            ),
            SemVerCase(
                "8.2.5",
                SemVer(8, 2, 5),
            ),
            SemVerCase(
                "8.2.6",
                SemVer(8, 2, 6),
            ),
            SemVerCase(
                "8.2.7",
                SemVer(8, 2, 7),
            ),
            SemVerCase(
                "8.2.8",
                SemVer(8, 2, 8),
            ),
            SemVerCase(
                "8.2.9",
                SemVer(8, 2, 9),
            ),
            SemVerCase(
                "8.3.0",
                SemVer(8, 3, 0),
            ),
            SemVerCase(
                "8.3.1",
                SemVer(8, 3, 1),
            ),
            SemVerCase(
                "8.3.2",
                SemVer(8, 3, 2),
            ),
            SemVerCase(
                "8.3.3",
                SemVer(8, 3, 3),
            ),
            SemVerCase(
                "8.3.4",
                SemVer(8, 3, 4),
            ),
            SemVerCase(
                "8.3.5",
                SemVer(8, 3, 5),
            ),
            SemVerCase(
                "8.3.6",
                SemVer(8, 3, 6),
            ),
            SemVerCase(
                "8.3.7",
                SemVer(8, 3, 7),
            ),
            SemVerCase(
                "8.3.8",
                SemVer(8, 3, 8),
            ),
            SemVerCase(
                "8.3.9",
                SemVer(8, 3, 9),
            ),
            SemVerCase(
                "8.4.0",
                SemVer(8, 4, 0),
            ),
            SemVerCase(
                "8.4.1",
                SemVer(8, 4, 1),
            ),
            SemVerCase(
                "8.4.2",
                SemVer(8, 4, 2),
            ),
            SemVerCase(
                "8.4.3",
                SemVer(8, 4, 3),
            ),
            SemVerCase(
                "8.4.4",
                SemVer(8, 4, 4),
            ),
            SemVerCase(
                "8.4.5",
                SemVer(8, 4, 5),
            ),
            SemVerCase(
                "8.4.6",
                SemVer(8, 4, 6),
            ),
            SemVerCase(
                "8.4.7",
                SemVer(8, 4, 7),
            ),
            SemVerCase(
                "8.4.8",
                SemVer(8, 4, 8),
            ),
            SemVerCase(
                "8.4.9",
                SemVer(8, 4, 9),
            ),
            SemVerCase(
                "8.5.0",
                SemVer(8, 5, 0),
            ),
            SemVerCase(
                "8.5.1",
                SemVer(8, 5, 1),
            ),
            SemVerCase(
                "8.5.2",
                SemVer(8, 5, 2),
            ),
            SemVerCase(
                "8.5.3",
                SemVer(8, 5, 3),
            ),
            SemVerCase(
                "8.5.4",
                SemVer(8, 5, 4),
            ),
            SemVerCase(
                "8.5.5",
                SemVer(8, 5, 5),
            ),
            SemVerCase(
                "8.5.6",
                SemVer(8, 5, 6),
            ),
            SemVerCase(
                "8.5.7",
                SemVer(8, 5, 7),
            ),
            SemVerCase(
                "8.5.8",
                SemVer(8, 5, 8),
            ),
            SemVerCase(
                "8.5.9",
                SemVer(8, 5, 9),
            ),
            SemVerCase(
                "8.6.0",
                SemVer(8, 6, 0),
            ),
            SemVerCase(
                "8.6.1",
                SemVer(8, 6, 1),
            ),
            SemVerCase(
                "8.6.2",
                SemVer(8, 6, 2),
            ),
            SemVerCase(
                "8.6.3",
                SemVer(8, 6, 3),
            ),
            SemVerCase(
                "8.6.4",
                SemVer(8, 6, 4),
            ),
            SemVerCase(
                "8.6.5",
                SemVer(8, 6, 5),
            ),
            SemVerCase(
                "8.6.6",
                SemVer(8, 6, 6),
            ),
            SemVerCase(
                "8.6.7",
                SemVer(8, 6, 7),
            ),
            SemVerCase(
                "8.6.8",
                SemVer(8, 6, 8),
            ),
            SemVerCase(
                "8.6.9",
                SemVer(8, 6, 9),
            ),
            SemVerCase(
                "8.7.0",
                SemVer(8, 7, 0),
            ),
            SemVerCase(
                "8.7.1",
                SemVer(8, 7, 1),
            ),
            SemVerCase(
                "8.7.2",
                SemVer(8, 7, 2),
            ),
            SemVerCase(
                "8.7.3",
                SemVer(8, 7, 3),
            ),
            SemVerCase(
                "8.7.4",
                SemVer(8, 7, 4),
            ),
            SemVerCase(
                "8.7.5",
                SemVer(8, 7, 5),
            ),
            SemVerCase(
                "8.7.6",
                SemVer(8, 7, 6),
            ),
            SemVerCase(
                "8.7.7",
                SemVer(8, 7, 7),
            ),
            SemVerCase(
                "8.7.8",
                SemVer(8, 7, 8),
            ),
            SemVerCase(
                "8.7.9",
                SemVer(8, 7, 9),
            ),
            SemVerCase(
                "8.8.0",
                SemVer(8, 8, 0),
            ),
            SemVerCase(
                "8.8.1",
                SemVer(8, 8, 1),
            ),
            SemVerCase(
                "8.8.2",
                SemVer(8, 8, 2),
            ),
            SemVerCase(
                "8.8.3",
                SemVer(8, 8, 3),
            ),
            SemVerCase(
                "8.8.4",
                SemVer(8, 8, 4),
            ),
            SemVerCase(
                "8.8.5",
                SemVer(8, 8, 5),
            ),
            SemVerCase(
                "8.8.6",
                SemVer(8, 8, 6),
            ),
            SemVerCase(
                "8.8.7",
                SemVer(8, 8, 7),
            ),
            SemVerCase(
                "8.8.8",
                SemVer(8, 8, 8),
            ),
            SemVerCase(
                "8.8.9",
                SemVer(8, 8, 9),
            ),
            SemVerCase(
                "8.9.0",
                SemVer(8, 9, 0),
            ),
            SemVerCase(
                "8.9.1",
                SemVer(8, 9, 1),
            ),
            SemVerCase(
                "8.9.2",
                SemVer(8, 9, 2),
            ),
            SemVerCase(
                "8.9.3",
                SemVer(8, 9, 3),
            ),
            SemVerCase(
                "8.9.4",
                SemVer(8, 9, 4),
            ),
            SemVerCase(
                "8.9.5",
                SemVer(8, 9, 5),
            ),
            SemVerCase(
                "8.9.6",
                SemVer(8, 9, 6),
            ),
            SemVerCase(
                "8.9.7",
                SemVer(8, 9, 7),
            ),
            SemVerCase(
                "8.9.8",
                SemVer(8, 9, 8),
            ),
            SemVerCase(
                "8.9.9",
                SemVer(8, 9, 9),
            ),
            SemVerCase(
                "8.10.0",
                SemVer(8, 10, 0),
            ),
            SemVerCase(
                "8.10.1",
                SemVer(8, 10, 1),
            ),
            SemVerCase(
                "8.10.2",
                SemVer(8, 10, 2),
            ),
            SemVerCase(
                "8.10.3",
                SemVer(8, 10, 3),
            ),
            SemVerCase(
                "8.10.4",
                SemVer(8, 10, 4),
            ),
            SemVerCase(
                "8.10.5",
                SemVer(8, 10, 5),
            ),
            SemVerCase(
                "8.10.6",
                SemVer(8, 10, 6),
            ),
            SemVerCase(
                "8.10.7",
                SemVer(8, 10, 7),
            ),
            SemVerCase(
                "8.10.8",
                SemVer(8, 10, 8),
            ),
            SemVerCase(
                "8.10.9",
                SemVer(8, 10, 9),
            ),
            SemVerCase(
                "9.0.0",
                SemVer(9, 0, 0),
            ),
            SemVerCase(
                "9.0.1",
                SemVer(9, 0, 1),
            ),
            SemVerCase(
                "9.0.2",
                SemVer(9, 0, 2),
            ),
            SemVerCase(
                "9.0.3",
                SemVer(9, 0, 3),
            ),
            SemVerCase(
                "9.0.4",
                SemVer(9, 0, 4),
            ),
            SemVerCase(
                "9.0.5",
                SemVer(9, 0, 5),
            ),
            SemVerCase(
                "9.0.6",
                SemVer(9, 0, 6),
            ),
            SemVerCase(
                "9.0.7",
                SemVer(9, 0, 7),
            ),
            SemVerCase(
                "9.0.8",
                SemVer(9, 0, 8),
            ),
            SemVerCase(
                "9.0.9",
                SemVer(9, 0, 9),
            ),
            SemVerCase(
                "9.1.0",
                SemVer(9, 1, 0),
            ),
            SemVerCase(
                "9.1.1",
                SemVer(9, 1, 1),
            ),
            SemVerCase(
                "9.1.2",
                SemVer(9, 1, 2),
            ),
            SemVerCase(
                "9.1.3",
                SemVer(9, 1, 3),
            ),
            SemVerCase(
                "9.1.4",
                SemVer(9, 1, 4),
            ),
            SemVerCase(
                "9.1.5",
                SemVer(9, 1, 5),
            ),
            SemVerCase(
                "9.1.6",
                SemVer(9, 1, 6),
            ),
            SemVerCase(
                "9.1.7",
                SemVer(9, 1, 7),
            ),
            SemVerCase(
                "9.1.8",
                SemVer(9, 1, 8),
            ),
            SemVerCase(
                "9.1.9",
                SemVer(9, 1, 9),
            ),
            SemVerCase(
                "9.2.0",
                SemVer(9, 2, 0),
            ),
            SemVerCase(
                "9.2.1",
                SemVer(9, 2, 1),
            ),
            SemVerCase(
                "9.2.2",
                SemVer(9, 2, 2),
            ),
            SemVerCase(
                "9.2.3",
                SemVer(9, 2, 3),
            ),
            SemVerCase(
                "9.2.4",
                SemVer(9, 2, 4),
            ),
            SemVerCase(
                "9.2.5",
                SemVer(9, 2, 5),
            ),
            SemVerCase(
                "9.2.6",
                SemVer(9, 2, 6),
            ),
            SemVerCase(
                "9.2.7",
                SemVer(9, 2, 7),
            ),
            SemVerCase(
                "9.2.8",
                SemVer(9, 2, 8),
            ),
            SemVerCase(
                "9.2.9",
                SemVer(9, 2, 9),
            ),
            SemVerCase(
                "9.3.0",
                SemVer(9, 3, 0),
            ),
            SemVerCase(
                "9.3.1",
                SemVer(9, 3, 1),
            ),
            SemVerCase(
                "9.3.2",
                SemVer(9, 3, 2),
            ),
            SemVerCase(
                "9.3.3",
                SemVer(9, 3, 3),
            ),
            SemVerCase(
                "9.3.4",
                SemVer(9, 3, 4),
            ),
            SemVerCase(
                "9.3.5",
                SemVer(9, 3, 5),
            ),
            SemVerCase(
                "9.3.6",
                SemVer(9, 3, 6),
            ),
            SemVerCase(
                "9.3.7",
                SemVer(9, 3, 7),
            ),
            SemVerCase(
                "9.3.8",
                SemVer(9, 3, 8),
            ),
            SemVerCase(
                "9.3.9",
                SemVer(9, 3, 9),
            ),
            SemVerCase(
                "9.4.0",
                SemVer(9, 4, 0),
            ),
            SemVerCase(
                "9.4.1",
                SemVer(9, 4, 1),
            ),
            SemVerCase(
                "9.4.2",
                SemVer(9, 4, 2),
            ),
            SemVerCase(
                "9.4.3",
                SemVer(9, 4, 3),
            ),
            SemVerCase(
                "9.4.4",
                SemVer(9, 4, 4),
            ),
            SemVerCase(
                "9.4.5",
                SemVer(9, 4, 5),
            ),
            SemVerCase(
                "9.4.6",
                SemVer(9, 4, 6),
            ),
            SemVerCase(
                "9.4.7",
                SemVer(9, 4, 7),
            ),
            SemVerCase(
                "9.4.8",
                SemVer(9, 4, 8),
            ),
            SemVerCase(
                "9.4.9",
                SemVer(9, 4, 9),
            ),
            SemVerCase(
                "9.5.0",
                SemVer(9, 5, 0),
            ),
            SemVerCase(
                "9.5.1",
                SemVer(9, 5, 1),
            ),
            SemVerCase(
                "9.5.2",
                SemVer(9, 5, 2),
            ),
            SemVerCase(
                "9.5.3",
                SemVer(9, 5, 3),
            ),
            SemVerCase(
                "9.5.4",
                SemVer(9, 5, 4),
            ),
            SemVerCase(
                "9.5.5",
                SemVer(9, 5, 5),
            ),
            SemVerCase(
                "9.5.6",
                SemVer(9, 5, 6),
            ),
            SemVerCase(
                "9.5.7",
                SemVer(9, 5, 7),
            ),
            SemVerCase(
                "9.5.8",
                SemVer(9, 5, 8),
            ),
            SemVerCase(
                "9.5.9",
                SemVer(9, 5, 9),
            ),
            SemVerCase(
                "9.6.0",
                SemVer(9, 6, 0),
            ),
            SemVerCase(
                "9.6.1",
                SemVer(9, 6, 1),
            ),
            SemVerCase(
                "9.6.2",
                SemVer(9, 6, 2),
            ),
            SemVerCase(
                "9.6.3",
                SemVer(9, 6, 3),
            ),
            SemVerCase(
                "9.6.4",
                SemVer(9, 6, 4),
            ),
            SemVerCase(
                "9.6.5",
                SemVer(9, 6, 5),
            ),
            SemVerCase(
                "9.6.6",
                SemVer(9, 6, 6),
            ),
            SemVerCase(
                "9.6.7",
                SemVer(9, 6, 7),
            ),
            SemVerCase(
                "9.6.8",
                SemVer(9, 6, 8),
            ),
            SemVerCase(
                "9.6.9",
                SemVer(9, 6, 9),
            ),
            SemVerCase(
                "9.7.0",
                SemVer(9, 7, 0),
            ),
            SemVerCase(
                "9.7.1",
                SemVer(9, 7, 1),
            ),
            SemVerCase(
                "9.7.2",
                SemVer(9, 7, 2),
            ),
            SemVerCase(
                "9.7.3",
                SemVer(9, 7, 3),
            ),
            SemVerCase(
                "9.7.4",
                SemVer(9, 7, 4),
            ),
            SemVerCase(
                "9.7.5",
                SemVer(9, 7, 5),
            ),
            SemVerCase(
                "9.7.6",
                SemVer(9, 7, 6),
            ),
            SemVerCase(
                "9.7.7",
                SemVer(9, 7, 7),
            ),
            SemVerCase(
                "9.7.8",
                SemVer(9, 7, 8),
            ),
            SemVerCase(
                "9.7.9",
                SemVer(9, 7, 9),
            ),
            SemVerCase(
                "9.8.0",
                SemVer(9, 8, 0),
            ),
            SemVerCase(
                "9.8.1",
                SemVer(9, 8, 1),
            ),
            SemVerCase(
                "9.8.2",
                SemVer(9, 8, 2),
            ),
            SemVerCase(
                "9.8.3",
                SemVer(9, 8, 3),
            ),
            SemVerCase(
                "9.8.4",
                SemVer(9, 8, 4),
            ),
            SemVerCase(
                "9.8.5",
                SemVer(9, 8, 5),
            ),
            SemVerCase(
                "9.8.6",
                SemVer(9, 8, 6),
            ),
            SemVerCase(
                "9.8.7",
                SemVer(9, 8, 7),
            ),
            SemVerCase(
                "9.8.8",
                SemVer(9, 8, 8),
            ),
            SemVerCase(
                "9.8.9",
                SemVer(9, 8, 9),
            ),
            SemVerCase(
                "9.9.0",
                SemVer(9, 9, 0),
            ),
            SemVerCase(
                "9.9.1",
                SemVer(9, 9, 1),
            ),
            SemVerCase(
                "9.9.2",
                SemVer(9, 9, 2),
            ),
            SemVerCase(
                "9.9.3",
                SemVer(9, 9, 3),
            ),
            SemVerCase(
                "9.9.4",
                SemVer(9, 9, 4),
            ),
            SemVerCase(
                "9.9.5",
                SemVer(9, 9, 5),
            ),
            SemVerCase(
                "9.9.6",
                SemVer(9, 9, 6),
            ),
            SemVerCase(
                "9.9.7",
                SemVer(9, 9, 7),
            ),
            SemVerCase(
                "9.9.8",
                SemVer(9, 9, 8),
            ),
            SemVerCase(
                "9.9.9",
                SemVer(9, 9, 9),
            ),
            SemVerCase(
                "9.10.0",
                SemVer(9, 10, 0),
            ),
            SemVerCase(
                "9.10.1",
                SemVer(9, 10, 1),
            ),
            SemVerCase(
                "9.10.2",
                SemVer(9, 10, 2),
            ),
            SemVerCase(
                "9.10.3",
                SemVer(9, 10, 3),
            ),
            SemVerCase(
                "9.10.4",
                SemVer(9, 10, 4),
            ),
            SemVerCase(
                "9.10.5",
                SemVer(9, 10, 5),
            ),
            SemVerCase(
                "9.10.6",
                SemVer(9, 10, 6),
            ),
            SemVerCase(
                "9.10.7",
                SemVer(9, 10, 7),
            ),
            SemVerCase(
                "9.10.8",
                SemVer(9, 10, 8),
            ),
            SemVerCase(
                "9.10.9",
                SemVer(9, 10, 9),
            ),
            SemVerCase(
                "10.0.0",
                SemVer(10, 0, 0),
            ),
            SemVerCase(
                "10.0.1",
                SemVer(10, 0, 1),
            ),
            SemVerCase(
                "10.0.2",
                SemVer(10, 0, 2),
            ),
            SemVerCase(
                "10.0.3",
                SemVer(10, 0, 3),
            ),
            SemVerCase(
                "10.0.4",
                SemVer(10, 0, 4),
            ),
            SemVerCase(
                "10.0.5",
                SemVer(10, 0, 5),
            ),
            SemVerCase(
                "10.0.6",
                SemVer(10, 0, 6),
            ),
            SemVerCase(
                "10.0.7",
                SemVer(10, 0, 7),
            ),
            SemVerCase(
                "10.0.8",
                SemVer(10, 0, 8),
            ),
            SemVerCase(
                "10.0.9",
                SemVer(10, 0, 9),
            ),
            SemVerCase(
                "10.1.0",
                SemVer(10, 1, 0),
            ),
            SemVerCase(
                "10.1.1",
                SemVer(10, 1, 1),
            ),
            SemVerCase(
                "10.1.2",
                SemVer(10, 1, 2),
            ),
            SemVerCase(
                "10.1.3",
                SemVer(10, 1, 3),
            ),
            SemVerCase(
                "10.1.4",
                SemVer(10, 1, 4),
            ),
            SemVerCase(
                "10.1.5",
                SemVer(10, 1, 5),
            ),
            SemVerCase(
                "10.1.6",
                SemVer(10, 1, 6),
            ),
            SemVerCase(
                "10.1.7",
                SemVer(10, 1, 7),
            ),
            SemVerCase(
                "10.1.8",
                SemVer(10, 1, 8),
            ),
            SemVerCase(
                "10.1.9",
                SemVer(10, 1, 9),
            ),
            SemVerCase(
                "10.2.0",
                SemVer(10, 2, 0),
            ),
            SemVerCase(
                "10.2.1",
                SemVer(10, 2, 1),
            ),
            SemVerCase(
                "10.2.2",
                SemVer(10, 2, 2),
            ),
            SemVerCase(
                "10.2.3",
                SemVer(10, 2, 3),
            ),
            SemVerCase(
                "10.2.4",
                SemVer(10, 2, 4),
            ),
            SemVerCase(
                "10.2.5",
                SemVer(10, 2, 5),
            ),
            SemVerCase(
                "10.2.6",
                SemVer(10, 2, 6),
            ),
            SemVerCase(
                "10.2.7",
                SemVer(10, 2, 7),
            ),
            SemVerCase(
                "10.2.8",
                SemVer(10, 2, 8),
            ),
            SemVerCase(
                "10.2.9",
                SemVer(10, 2, 9),
            ),
            SemVerCase(
                "10.3.0",
                SemVer(10, 3, 0),
            ),
            SemVerCase(
                "10.3.1",
                SemVer(10, 3, 1),
            ),
            SemVerCase(
                "10.3.2",
                SemVer(10, 3, 2),
            ),
            SemVerCase(
                "10.3.3",
                SemVer(10, 3, 3),
            ),
            SemVerCase(
                "10.3.4",
                SemVer(10, 3, 4),
            ),
            SemVerCase(
                "10.3.5",
                SemVer(10, 3, 5),
            ),
            SemVerCase(
                "10.3.6",
                SemVer(10, 3, 6),
            ),
            SemVerCase(
                "10.3.7",
                SemVer(10, 3, 7),
            ),
            SemVerCase(
                "10.3.8",
                SemVer(10, 3, 8),
            ),
            SemVerCase(
                "10.3.9",
                SemVer(10, 3, 9),
            ),
            SemVerCase(
                "10.4.0",
                SemVer(10, 4, 0),
            ),
            SemVerCase(
                "10.4.1",
                SemVer(10, 4, 1),
            ),
            SemVerCase(
                "10.4.2",
                SemVer(10, 4, 2),
            ),
            SemVerCase(
                "10.4.3",
                SemVer(10, 4, 3),
            ),
            SemVerCase(
                "10.4.4",
                SemVer(10, 4, 4),
            ),
            SemVerCase(
                "10.4.5",
                SemVer(10, 4, 5),
            ),
            SemVerCase(
                "10.4.6",
                SemVer(10, 4, 6),
            ),
            SemVerCase(
                "10.4.7",
                SemVer(10, 4, 7),
            ),
            SemVerCase(
                "10.4.8",
                SemVer(10, 4, 8),
            ),
            SemVerCase(
                "10.4.9",
                SemVer(10, 4, 9),
            ),
            SemVerCase(
                "10.5.0",
                SemVer(10, 5, 0),
            ),
            SemVerCase(
                "10.5.1",
                SemVer(10, 5, 1),
            ),
            SemVerCase(
                "10.5.2",
                SemVer(10, 5, 2),
            ),
            SemVerCase(
                "10.5.3",
                SemVer(10, 5, 3),
            ),
            SemVerCase(
                "10.5.4",
                SemVer(10, 5, 4),
            ),
            SemVerCase(
                "10.5.5",
                SemVer(10, 5, 5),
            ),
            SemVerCase(
                "10.5.6",
                SemVer(10, 5, 6),
            ),
            SemVerCase(
                "10.5.7",
                SemVer(10, 5, 7),
            ),
            SemVerCase(
                "10.5.8",
                SemVer(10, 5, 8),
            ),
            SemVerCase(
                "10.5.9",
                SemVer(10, 5, 9),
            ),
            SemVerCase(
                "10.6.0",
                SemVer(10, 6, 0),
            ),
            SemVerCase(
                "10.6.1",
                SemVer(10, 6, 1),
            ),
            SemVerCase(
                "10.6.2",
                SemVer(10, 6, 2),
            ),
            SemVerCase(
                "10.6.3",
                SemVer(10, 6, 3),
            ),
            SemVerCase(
                "10.6.4",
                SemVer(10, 6, 4),
            ),
            SemVerCase(
                "10.6.5",
                SemVer(10, 6, 5),
            ),
            SemVerCase(
                "10.6.6",
                SemVer(10, 6, 6),
            ),
            SemVerCase(
                "10.6.7",
                SemVer(10, 6, 7),
            ),
            SemVerCase(
                "10.6.8",
                SemVer(10, 6, 8),
            ),
            SemVerCase(
                "10.6.9",
                SemVer(10, 6, 9),
            ),
            SemVerCase(
                "10.7.0",
                SemVer(10, 7, 0),
            ),
            SemVerCase(
                "10.7.1",
                SemVer(10, 7, 1),
            ),
            SemVerCase(
                "10.7.2",
                SemVer(10, 7, 2),
            ),
            SemVerCase(
                "10.7.3",
                SemVer(10, 7, 3),
            ),
            SemVerCase(
                "10.7.4",
                SemVer(10, 7, 4),
            ),
            SemVerCase(
                "10.7.5",
                SemVer(10, 7, 5),
            ),
            SemVerCase(
                "10.7.6",
                SemVer(10, 7, 6),
            ),
            SemVerCase(
                "10.7.7",
                SemVer(10, 7, 7),
            ),
            SemVerCase(
                "10.7.8",
                SemVer(10, 7, 8),
            ),
            SemVerCase(
                "10.7.9",
                SemVer(10, 7, 9),
            ),
            SemVerCase(
                "10.8.0",
                SemVer(10, 8, 0),
            ),
            SemVerCase(
                "10.8.1",
                SemVer(10, 8, 1),
            ),
            SemVerCase(
                "10.8.2",
                SemVer(10, 8, 2),
            ),
            SemVerCase(
                "10.8.3",
                SemVer(10, 8, 3),
            ),
            SemVerCase(
                "10.8.4",
                SemVer(10, 8, 4),
            ),
            SemVerCase(
                "10.8.5",
                SemVer(10, 8, 5),
            ),
            SemVerCase(
                "10.8.6",
                SemVer(10, 8, 6),
            ),
            SemVerCase(
                "10.8.7",
                SemVer(10, 8, 7),
            ),
            SemVerCase(
                "10.8.8",
                SemVer(10, 8, 8),
            ),
            SemVerCase(
                "10.8.9",
                SemVer(10, 8, 9),
            ),
            SemVerCase(
                "10.9.0",
                SemVer(10, 9, 0),
            ),
            SemVerCase(
                "10.9.1",
                SemVer(10, 9, 1),
            ),
            SemVerCase(
                "10.9.2",
                SemVer(10, 9, 2),
            ),
            SemVerCase(
                "10.9.3",
                SemVer(10, 9, 3),
            ),
            SemVerCase(
                "10.9.4",
                SemVer(10, 9, 4),
            ),
            SemVerCase(
                "10.9.5",
                SemVer(10, 9, 5),
            ),
            SemVerCase(
                "10.9.6",
                SemVer(10, 9, 6),
            ),
            SemVerCase(
                "10.9.7",
                SemVer(10, 9, 7),
            ),
            SemVerCase(
                "10.9.8",
                SemVer(10, 9, 8),
            ),
            SemVerCase(
                "10.9.9",
                SemVer(10, 9, 9),
            ),
            SemVerCase(
                "10.10.0",
                SemVer(10, 10, 0),
            ),
            SemVerCase(
                "10.10.1",
                SemVer(10, 10, 1),
            ),
            SemVerCase(
                "10.10.2",
                SemVer(10, 10, 2),
            ),
            SemVerCase(
                "10.10.3",
                SemVer(10, 10, 3),
            ),
            SemVerCase(
                "10.10.4",
                SemVer(10, 10, 4),
            ),
            SemVerCase(
                "10.10.5",
                SemVer(10, 10, 5),
            ),
            SemVerCase(
                "10.10.6",
                SemVer(10, 10, 6),
            ),
            SemVerCase(
                "10.10.7",
                SemVer(10, 10, 7),
            ),
            SemVerCase(
                "10.10.8",
                SemVer(10, 10, 8),
            ),
            SemVerCase(
                "10.10.9",
                SemVer(10, 10, 9),
            ),
            SemVerCase(
                "0.0.0-alpha",
                SemVer(0, 0, 0, listOf("alpha")),
            ),
            SemVerCase(
                "0.0.0-beta",
                SemVer(0, 0, 0, listOf("beta")),
            ),
            SemVerCase(
                "0.0.0-rc.1",
                SemVer(0, 0, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.0.1-alpha",
                SemVer(0, 0, 1, listOf("alpha")),
            ),
            SemVerCase(
                "0.0.1-beta",
                SemVer(0, 0, 1, listOf("beta")),
            ),
            SemVerCase(
                "0.0.1-rc.1",
                SemVer(0, 0, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.0.2-alpha",
                SemVer(0, 0, 2, listOf("alpha")),
            ),
            SemVerCase(
                "0.0.2-beta",
                SemVer(0, 0, 2, listOf("beta")),
            ),
            SemVerCase(
                "0.0.2-rc.1",
                SemVer(0, 0, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.0.3-alpha",
                SemVer(0, 0, 3, listOf("alpha")),
            ),
            SemVerCase(
                "0.0.3-beta",
                SemVer(0, 0, 3, listOf("beta")),
            ),
            SemVerCase(
                "0.0.3-rc.1",
                SemVer(0, 0, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.0.4-alpha",
                SemVer(0, 0, 4, listOf("alpha")),
            ),
            SemVerCase(
                "0.0.4-beta",
                SemVer(0, 0, 4, listOf("beta")),
            ),
            SemVerCase(
                "0.0.4-rc.1",
                SemVer(0, 0, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.1.0-alpha",
                SemVer(0, 1, 0, listOf("alpha")),
            ),
            SemVerCase(
                "0.1.0-beta",
                SemVer(0, 1, 0, listOf("beta")),
            ),
            SemVerCase(
                "0.1.0-rc.1",
                SemVer(0, 1, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.1.1-alpha",
                SemVer(0, 1, 1, listOf("alpha")),
            ),
            SemVerCase(
                "0.1.1-beta",
                SemVer(0, 1, 1, listOf("beta")),
            ),
            SemVerCase(
                "0.1.1-rc.1",
                SemVer(0, 1, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.1.2-alpha",
                SemVer(0, 1, 2, listOf("alpha")),
            ),
            SemVerCase(
                "0.1.2-beta",
                SemVer(0, 1, 2, listOf("beta")),
            ),
            SemVerCase(
                "0.1.2-rc.1",
                SemVer(0, 1, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.1.3-alpha",
                SemVer(0, 1, 3, listOf("alpha")),
            ),
            SemVerCase(
                "0.1.3-beta",
                SemVer(0, 1, 3, listOf("beta")),
            ),
            SemVerCase(
                "0.1.3-rc.1",
                SemVer(0, 1, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.1.4-alpha",
                SemVer(0, 1, 4, listOf("alpha")),
            ),
            SemVerCase(
                "0.1.4-beta",
                SemVer(0, 1, 4, listOf("beta")),
            ),
            SemVerCase(
                "0.1.4-rc.1",
                SemVer(0, 1, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.2.0-alpha",
                SemVer(0, 2, 0, listOf("alpha")),
            ),
            SemVerCase(
                "0.2.0-beta",
                SemVer(0, 2, 0, listOf("beta")),
            ),
            SemVerCase(
                "0.2.0-rc.1",
                SemVer(0, 2, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.2.1-alpha",
                SemVer(0, 2, 1, listOf("alpha")),
            ),
            SemVerCase(
                "0.2.1-beta",
                SemVer(0, 2, 1, listOf("beta")),
            ),
            SemVerCase(
                "0.2.1-rc.1",
                SemVer(0, 2, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.2.2-alpha",
                SemVer(0, 2, 2, listOf("alpha")),
            ),
            SemVerCase(
                "0.2.2-beta",
                SemVer(0, 2, 2, listOf("beta")),
            ),
            SemVerCase(
                "0.2.2-rc.1",
                SemVer(0, 2, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.2.3-alpha",
                SemVer(0, 2, 3, listOf("alpha")),
            ),
            SemVerCase(
                "0.2.3-beta",
                SemVer(0, 2, 3, listOf("beta")),
            ),
            SemVerCase(
                "0.2.3-rc.1",
                SemVer(0, 2, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.2.4-alpha",
                SemVer(0, 2, 4, listOf("alpha")),
            ),
            SemVerCase(
                "0.2.4-beta",
                SemVer(0, 2, 4, listOf("beta")),
            ),
            SemVerCase(
                "0.2.4-rc.1",
                SemVer(0, 2, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.3.0-alpha",
                SemVer(0, 3, 0, listOf("alpha")),
            ),
            SemVerCase(
                "0.3.0-beta",
                SemVer(0, 3, 0, listOf("beta")),
            ),
            SemVerCase(
                "0.3.0-rc.1",
                SemVer(0, 3, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.3.1-alpha",
                SemVer(0, 3, 1, listOf("alpha")),
            ),
            SemVerCase(
                "0.3.1-beta",
                SemVer(0, 3, 1, listOf("beta")),
            ),
            SemVerCase(
                "0.3.1-rc.1",
                SemVer(0, 3, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.3.2-alpha",
                SemVer(0, 3, 2, listOf("alpha")),
            ),
            SemVerCase(
                "0.3.2-beta",
                SemVer(0, 3, 2, listOf("beta")),
            ),
            SemVerCase(
                "0.3.2-rc.1",
                SemVer(0, 3, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.3.3-alpha",
                SemVer(0, 3, 3, listOf("alpha")),
            ),
            SemVerCase(
                "0.3.3-beta",
                SemVer(0, 3, 3, listOf("beta")),
            ),
            SemVerCase(
                "0.3.3-rc.1",
                SemVer(0, 3, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.3.4-alpha",
                SemVer(0, 3, 4, listOf("alpha")),
            ),
            SemVerCase(
                "0.3.4-beta",
                SemVer(0, 3, 4, listOf("beta")),
            ),
            SemVerCase(
                "0.3.4-rc.1",
                SemVer(0, 3, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.4.0-alpha",
                SemVer(0, 4, 0, listOf("alpha")),
            ),
            SemVerCase(
                "0.4.0-beta",
                SemVer(0, 4, 0, listOf("beta")),
            ),
            SemVerCase(
                "0.4.0-rc.1",
                SemVer(0, 4, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.4.1-alpha",
                SemVer(0, 4, 1, listOf("alpha")),
            ),
            SemVerCase(
                "0.4.1-beta",
                SemVer(0, 4, 1, listOf("beta")),
            ),
            SemVerCase(
                "0.4.1-rc.1",
                SemVer(0, 4, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.4.2-alpha",
                SemVer(0, 4, 2, listOf("alpha")),
            ),
            SemVerCase(
                "0.4.2-beta",
                SemVer(0, 4, 2, listOf("beta")),
            ),
            SemVerCase(
                "0.4.2-rc.1",
                SemVer(0, 4, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.4.3-alpha",
                SemVer(0, 4, 3, listOf("alpha")),
            ),
            SemVerCase(
                "0.4.3-beta",
                SemVer(0, 4, 3, listOf("beta")),
            ),
            SemVerCase(
                "0.4.3-rc.1",
                SemVer(0, 4, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "0.4.4-alpha",
                SemVer(0, 4, 4, listOf("alpha")),
            ),
            SemVerCase(
                "0.4.4-beta",
                SemVer(0, 4, 4, listOf("beta")),
            ),
            SemVerCase(
                "0.4.4-rc.1",
                SemVer(0, 4, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.0.0-alpha",
                SemVer(1, 0, 0, listOf("alpha")),
            ),
            SemVerCase(
                "1.0.0-beta",
                SemVer(1, 0, 0, listOf("beta")),
            ),
            SemVerCase(
                "1.0.0-rc.1",
                SemVer(1, 0, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.0.1-alpha",
                SemVer(1, 0, 1, listOf("alpha")),
            ),
            SemVerCase(
                "1.0.1-beta",
                SemVer(1, 0, 1, listOf("beta")),
            ),
            SemVerCase(
                "1.0.1-rc.1",
                SemVer(1, 0, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.0.2-alpha",
                SemVer(1, 0, 2, listOf("alpha")),
            ),
            SemVerCase(
                "1.0.2-beta",
                SemVer(1, 0, 2, listOf("beta")),
            ),
            SemVerCase(
                "1.0.2-rc.1",
                SemVer(1, 0, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.0.3-alpha",
                SemVer(1, 0, 3, listOf("alpha")),
            ),
            SemVerCase(
                "1.0.3-beta",
                SemVer(1, 0, 3, listOf("beta")),
            ),
            SemVerCase(
                "1.0.3-rc.1",
                SemVer(1, 0, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.0.4-alpha",
                SemVer(1, 0, 4, listOf("alpha")),
            ),
            SemVerCase(
                "1.0.4-beta",
                SemVer(1, 0, 4, listOf("beta")),
            ),
            SemVerCase(
                "1.0.4-rc.1",
                SemVer(1, 0, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.1.0-alpha",
                SemVer(1, 1, 0, listOf("alpha")),
            ),
            SemVerCase(
                "1.1.0-beta",
                SemVer(1, 1, 0, listOf("beta")),
            ),
            SemVerCase(
                "1.1.0-rc.1",
                SemVer(1, 1, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.1.1-alpha",
                SemVer(1, 1, 1, listOf("alpha")),
            ),
            SemVerCase(
                "1.1.1-beta",
                SemVer(1, 1, 1, listOf("beta")),
            ),
            SemVerCase(
                "1.1.1-rc.1",
                SemVer(1, 1, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.1.2-alpha",
                SemVer(1, 1, 2, listOf("alpha")),
            ),
            SemVerCase(
                "1.1.2-beta",
                SemVer(1, 1, 2, listOf("beta")),
            ),
            SemVerCase(
                "1.1.2-rc.1",
                SemVer(1, 1, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.1.3-alpha",
                SemVer(1, 1, 3, listOf("alpha")),
            ),
            SemVerCase(
                "1.1.3-beta",
                SemVer(1, 1, 3, listOf("beta")),
            ),
            SemVerCase(
                "1.1.3-rc.1",
                SemVer(1, 1, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.1.4-alpha",
                SemVer(1, 1, 4, listOf("alpha")),
            ),
            SemVerCase(
                "1.1.4-beta",
                SemVer(1, 1, 4, listOf("beta")),
            ),
            SemVerCase(
                "1.1.4-rc.1",
                SemVer(1, 1, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.2.0-alpha",
                SemVer(1, 2, 0, listOf("alpha")),
            ),
            SemVerCase(
                "1.2.0-beta",
                SemVer(1, 2, 0, listOf("beta")),
            ),
            SemVerCase(
                "1.2.0-rc.1",
                SemVer(1, 2, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.2.1-alpha",
                SemVer(1, 2, 1, listOf("alpha")),
            ),
            SemVerCase(
                "1.2.1-beta",
                SemVer(1, 2, 1, listOf("beta")),
            ),
            SemVerCase(
                "1.2.1-rc.1",
                SemVer(1, 2, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.2.2-alpha",
                SemVer(1, 2, 2, listOf("alpha")),
            ),
            SemVerCase(
                "1.2.2-beta",
                SemVer(1, 2, 2, listOf("beta")),
            ),
            SemVerCase(
                "1.2.2-rc.1",
                SemVer(1, 2, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.2.3-alpha",
                SemVer(1, 2, 3, listOf("alpha")),
            ),
            SemVerCase(
                "1.2.3-beta",
                SemVer(1, 2, 3, listOf("beta")),
            ),
            SemVerCase(
                "1.2.3-rc.1",
                SemVer(1, 2, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.2.4-alpha",
                SemVer(1, 2, 4, listOf("alpha")),
            ),
            SemVerCase(
                "1.2.4-beta",
                SemVer(1, 2, 4, listOf("beta")),
            ),
            SemVerCase(
                "1.2.4-rc.1",
                SemVer(1, 2, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.3.0-alpha",
                SemVer(1, 3, 0, listOf("alpha")),
            ),
            SemVerCase(
                "1.3.0-beta",
                SemVer(1, 3, 0, listOf("beta")),
            ),
            SemVerCase(
                "1.3.0-rc.1",
                SemVer(1, 3, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.3.1-alpha",
                SemVer(1, 3, 1, listOf("alpha")),
            ),
            SemVerCase(
                "1.3.1-beta",
                SemVer(1, 3, 1, listOf("beta")),
            ),
            SemVerCase(
                "1.3.1-rc.1",
                SemVer(1, 3, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.3.2-alpha",
                SemVer(1, 3, 2, listOf("alpha")),
            ),
            SemVerCase(
                "1.3.2-beta",
                SemVer(1, 3, 2, listOf("beta")),
            ),
            SemVerCase(
                "1.3.2-rc.1",
                SemVer(1, 3, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.3.3-alpha",
                SemVer(1, 3, 3, listOf("alpha")),
            ),
            SemVerCase(
                "1.3.3-beta",
                SemVer(1, 3, 3, listOf("beta")),
            ),
            SemVerCase(
                "1.3.3-rc.1",
                SemVer(1, 3, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.3.4-alpha",
                SemVer(1, 3, 4, listOf("alpha")),
            ),
            SemVerCase(
                "1.3.4-beta",
                SemVer(1, 3, 4, listOf("beta")),
            ),
            SemVerCase(
                "1.3.4-rc.1",
                SemVer(1, 3, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.4.0-alpha",
                SemVer(1, 4, 0, listOf("alpha")),
            ),
            SemVerCase(
                "1.4.0-beta",
                SemVer(1, 4, 0, listOf("beta")),
            ),
            SemVerCase(
                "1.4.0-rc.1",
                SemVer(1, 4, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.4.1-alpha",
                SemVer(1, 4, 1, listOf("alpha")),
            ),
            SemVerCase(
                "1.4.1-beta",
                SemVer(1, 4, 1, listOf("beta")),
            ),
            SemVerCase(
                "1.4.1-rc.1",
                SemVer(1, 4, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.4.2-alpha",
                SemVer(1, 4, 2, listOf("alpha")),
            ),
            SemVerCase(
                "1.4.2-beta",
                SemVer(1, 4, 2, listOf("beta")),
            ),
            SemVerCase(
                "1.4.2-rc.1",
                SemVer(1, 4, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.4.3-alpha",
                SemVer(1, 4, 3, listOf("alpha")),
            ),
            SemVerCase(
                "1.4.3-beta",
                SemVer(1, 4, 3, listOf("beta")),
            ),
            SemVerCase(
                "1.4.3-rc.1",
                SemVer(1, 4, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "1.4.4-alpha",
                SemVer(1, 4, 4, listOf("alpha")),
            ),
            SemVerCase(
                "1.4.4-beta",
                SemVer(1, 4, 4, listOf("beta")),
            ),
            SemVerCase(
                "1.4.4-rc.1",
                SemVer(1, 4, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.0.0-alpha",
                SemVer(2, 0, 0, listOf("alpha")),
            ),
            SemVerCase(
                "2.0.0-beta",
                SemVer(2, 0, 0, listOf("beta")),
            ),
            SemVerCase(
                "2.0.0-rc.1",
                SemVer(2, 0, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.0.1-alpha",
                SemVer(2, 0, 1, listOf("alpha")),
            ),
            SemVerCase(
                "2.0.1-beta",
                SemVer(2, 0, 1, listOf("beta")),
            ),
            SemVerCase(
                "2.0.1-rc.1",
                SemVer(2, 0, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.0.2-alpha",
                SemVer(2, 0, 2, listOf("alpha")),
            ),
            SemVerCase(
                "2.0.2-beta",
                SemVer(2, 0, 2, listOf("beta")),
            ),
            SemVerCase(
                "2.0.2-rc.1",
                SemVer(2, 0, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.0.3-alpha",
                SemVer(2, 0, 3, listOf("alpha")),
            ),
            SemVerCase(
                "2.0.3-beta",
                SemVer(2, 0, 3, listOf("beta")),
            ),
            SemVerCase(
                "2.0.3-rc.1",
                SemVer(2, 0, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.0.4-alpha",
                SemVer(2, 0, 4, listOf("alpha")),
            ),
            SemVerCase(
                "2.0.4-beta",
                SemVer(2, 0, 4, listOf("beta")),
            ),
            SemVerCase(
                "2.0.4-rc.1",
                SemVer(2, 0, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.1.0-alpha",
                SemVer(2, 1, 0, listOf("alpha")),
            ),
            SemVerCase(
                "2.1.0-beta",
                SemVer(2, 1, 0, listOf("beta")),
            ),
            SemVerCase(
                "2.1.0-rc.1",
                SemVer(2, 1, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.1.1-alpha",
                SemVer(2, 1, 1, listOf("alpha")),
            ),
            SemVerCase(
                "2.1.1-beta",
                SemVer(2, 1, 1, listOf("beta")),
            ),
            SemVerCase(
                "2.1.1-rc.1",
                SemVer(2, 1, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.1.2-alpha",
                SemVer(2, 1, 2, listOf("alpha")),
            ),
            SemVerCase(
                "2.1.2-beta",
                SemVer(2, 1, 2, listOf("beta")),
            ),
            SemVerCase(
                "2.1.2-rc.1",
                SemVer(2, 1, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.1.3-alpha",
                SemVer(2, 1, 3, listOf("alpha")),
            ),
            SemVerCase(
                "2.1.3-beta",
                SemVer(2, 1, 3, listOf("beta")),
            ),
            SemVerCase(
                "2.1.3-rc.1",
                SemVer(2, 1, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.1.4-alpha",
                SemVer(2, 1, 4, listOf("alpha")),
            ),
            SemVerCase(
                "2.1.4-beta",
                SemVer(2, 1, 4, listOf("beta")),
            ),
            SemVerCase(
                "2.1.4-rc.1",
                SemVer(2, 1, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.2.0-alpha",
                SemVer(2, 2, 0, listOf("alpha")),
            ),
            SemVerCase(
                "2.2.0-beta",
                SemVer(2, 2, 0, listOf("beta")),
            ),
            SemVerCase(
                "2.2.0-rc.1",
                SemVer(2, 2, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.2.1-alpha",
                SemVer(2, 2, 1, listOf("alpha")),
            ),
            SemVerCase(
                "2.2.1-beta",
                SemVer(2, 2, 1, listOf("beta")),
            ),
            SemVerCase(
                "2.2.1-rc.1",
                SemVer(2, 2, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.2.2-alpha",
                SemVer(2, 2, 2, listOf("alpha")),
            ),
            SemVerCase(
                "2.2.2-beta",
                SemVer(2, 2, 2, listOf("beta")),
            ),
            SemVerCase(
                "2.2.2-rc.1",
                SemVer(2, 2, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.2.3-alpha",
                SemVer(2, 2, 3, listOf("alpha")),
            ),
            SemVerCase(
                "2.2.3-beta",
                SemVer(2, 2, 3, listOf("beta")),
            ),
            SemVerCase(
                "2.2.3-rc.1",
                SemVer(2, 2, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.2.4-alpha",
                SemVer(2, 2, 4, listOf("alpha")),
            ),
            SemVerCase(
                "2.2.4-beta",
                SemVer(2, 2, 4, listOf("beta")),
            ),
            SemVerCase(
                "2.2.4-rc.1",
                SemVer(2, 2, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.3.0-alpha",
                SemVer(2, 3, 0, listOf("alpha")),
            ),
            SemVerCase(
                "2.3.0-beta",
                SemVer(2, 3, 0, listOf("beta")),
            ),
            SemVerCase(
                "2.3.0-rc.1",
                SemVer(2, 3, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.3.1-alpha",
                SemVer(2, 3, 1, listOf("alpha")),
            ),
            SemVerCase(
                "2.3.1-beta",
                SemVer(2, 3, 1, listOf("beta")),
            ),
            SemVerCase(
                "2.3.1-rc.1",
                SemVer(2, 3, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.3.2-alpha",
                SemVer(2, 3, 2, listOf("alpha")),
            ),
            SemVerCase(
                "2.3.2-beta",
                SemVer(2, 3, 2, listOf("beta")),
            ),
            SemVerCase(
                "2.3.2-rc.1",
                SemVer(2, 3, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.3.3-alpha",
                SemVer(2, 3, 3, listOf("alpha")),
            ),
            SemVerCase(
                "2.3.3-beta",
                SemVer(2, 3, 3, listOf("beta")),
            ),
            SemVerCase(
                "2.3.3-rc.1",
                SemVer(2, 3, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.3.4-alpha",
                SemVer(2, 3, 4, listOf("alpha")),
            ),
            SemVerCase(
                "2.3.4-beta",
                SemVer(2, 3, 4, listOf("beta")),
            ),
            SemVerCase(
                "2.3.4-rc.1",
                SemVer(2, 3, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.4.0-alpha",
                SemVer(2, 4, 0, listOf("alpha")),
            ),
            SemVerCase(
                "2.4.0-beta",
                SemVer(2, 4, 0, listOf("beta")),
            ),
            SemVerCase(
                "2.4.0-rc.1",
                SemVer(2, 4, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.4.1-alpha",
                SemVer(2, 4, 1, listOf("alpha")),
            ),
            SemVerCase(
                "2.4.1-beta",
                SemVer(2, 4, 1, listOf("beta")),
            ),
            SemVerCase(
                "2.4.1-rc.1",
                SemVer(2, 4, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.4.2-alpha",
                SemVer(2, 4, 2, listOf("alpha")),
            ),
            SemVerCase(
                "2.4.2-beta",
                SemVer(2, 4, 2, listOf("beta")),
            ),
            SemVerCase(
                "2.4.2-rc.1",
                SemVer(2, 4, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.4.3-alpha",
                SemVer(2, 4, 3, listOf("alpha")),
            ),
            SemVerCase(
                "2.4.3-beta",
                SemVer(2, 4, 3, listOf("beta")),
            ),
            SemVerCase(
                "2.4.3-rc.1",
                SemVer(2, 4, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "2.4.4-alpha",
                SemVer(2, 4, 4, listOf("alpha")),
            ),
            SemVerCase(
                "2.4.4-beta",
                SemVer(2, 4, 4, listOf("beta")),
            ),
            SemVerCase(
                "2.4.4-rc.1",
                SemVer(2, 4, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.0.0-alpha",
                SemVer(3, 0, 0, listOf("alpha")),
            ),
            SemVerCase(
                "3.0.0-beta",
                SemVer(3, 0, 0, listOf("beta")),
            ),
            SemVerCase(
                "3.0.0-rc.1",
                SemVer(3, 0, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.0.1-alpha",
                SemVer(3, 0, 1, listOf("alpha")),
            ),
            SemVerCase(
                "3.0.1-beta",
                SemVer(3, 0, 1, listOf("beta")),
            ),
            SemVerCase(
                "3.0.1-rc.1",
                SemVer(3, 0, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.0.2-alpha",
                SemVer(3, 0, 2, listOf("alpha")),
            ),
            SemVerCase(
                "3.0.2-beta",
                SemVer(3, 0, 2, listOf("beta")),
            ),
            SemVerCase(
                "3.0.2-rc.1",
                SemVer(3, 0, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.0.3-alpha",
                SemVer(3, 0, 3, listOf("alpha")),
            ),
            SemVerCase(
                "3.0.3-beta",
                SemVer(3, 0, 3, listOf("beta")),
            ),
            SemVerCase(
                "3.0.3-rc.1",
                SemVer(3, 0, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.0.4-alpha",
                SemVer(3, 0, 4, listOf("alpha")),
            ),
            SemVerCase(
                "3.0.4-beta",
                SemVer(3, 0, 4, listOf("beta")),
            ),
            SemVerCase(
                "3.0.4-rc.1",
                SemVer(3, 0, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.1.0-alpha",
                SemVer(3, 1, 0, listOf("alpha")),
            ),
            SemVerCase(
                "3.1.0-beta",
                SemVer(3, 1, 0, listOf("beta")),
            ),
            SemVerCase(
                "3.1.0-rc.1",
                SemVer(3, 1, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.1.1-alpha",
                SemVer(3, 1, 1, listOf("alpha")),
            ),
            SemVerCase(
                "3.1.1-beta",
                SemVer(3, 1, 1, listOf("beta")),
            ),
            SemVerCase(
                "3.1.1-rc.1",
                SemVer(3, 1, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.1.2-alpha",
                SemVer(3, 1, 2, listOf("alpha")),
            ),
            SemVerCase(
                "3.1.2-beta",
                SemVer(3, 1, 2, listOf("beta")),
            ),
            SemVerCase(
                "3.1.2-rc.1",
                SemVer(3, 1, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.1.3-alpha",
                SemVer(3, 1, 3, listOf("alpha")),
            ),
            SemVerCase(
                "3.1.3-beta",
                SemVer(3, 1, 3, listOf("beta")),
            ),
            SemVerCase(
                "3.1.3-rc.1",
                SemVer(3, 1, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.1.4-alpha",
                SemVer(3, 1, 4, listOf("alpha")),
            ),
            SemVerCase(
                "3.1.4-beta",
                SemVer(3, 1, 4, listOf("beta")),
            ),
            SemVerCase(
                "3.1.4-rc.1",
                SemVer(3, 1, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.2.0-alpha",
                SemVer(3, 2, 0, listOf("alpha")),
            ),
            SemVerCase(
                "3.2.0-beta",
                SemVer(3, 2, 0, listOf("beta")),
            ),
            SemVerCase(
                "3.2.0-rc.1",
                SemVer(3, 2, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.2.1-alpha",
                SemVer(3, 2, 1, listOf("alpha")),
            ),
            SemVerCase(
                "3.2.1-beta",
                SemVer(3, 2, 1, listOf("beta")),
            ),
            SemVerCase(
                "3.2.1-rc.1",
                SemVer(3, 2, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.2.2-alpha",
                SemVer(3, 2, 2, listOf("alpha")),
            ),
            SemVerCase(
                "3.2.2-beta",
                SemVer(3, 2, 2, listOf("beta")),
            ),
            SemVerCase(
                "3.2.2-rc.1",
                SemVer(3, 2, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.2.3-alpha",
                SemVer(3, 2, 3, listOf("alpha")),
            ),
            SemVerCase(
                "3.2.3-beta",
                SemVer(3, 2, 3, listOf("beta")),
            ),
            SemVerCase(
                "3.2.3-rc.1",
                SemVer(3, 2, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.2.4-alpha",
                SemVer(3, 2, 4, listOf("alpha")),
            ),
            SemVerCase(
                "3.2.4-beta",
                SemVer(3, 2, 4, listOf("beta")),
            ),
            SemVerCase(
                "3.2.4-rc.1",
                SemVer(3, 2, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.3.0-alpha",
                SemVer(3, 3, 0, listOf("alpha")),
            ),
            SemVerCase(
                "3.3.0-beta",
                SemVer(3, 3, 0, listOf("beta")),
            ),
            SemVerCase(
                "3.3.0-rc.1",
                SemVer(3, 3, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.3.1-alpha",
                SemVer(3, 3, 1, listOf("alpha")),
            ),
            SemVerCase(
                "3.3.1-beta",
                SemVer(3, 3, 1, listOf("beta")),
            ),
            SemVerCase(
                "3.3.1-rc.1",
                SemVer(3, 3, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.3.2-alpha",
                SemVer(3, 3, 2, listOf("alpha")),
            ),
            SemVerCase(
                "3.3.2-beta",
                SemVer(3, 3, 2, listOf("beta")),
            ),
            SemVerCase(
                "3.3.2-rc.1",
                SemVer(3, 3, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.3.3-alpha",
                SemVer(3, 3, 3, listOf("alpha")),
            ),
            SemVerCase(
                "3.3.3-beta",
                SemVer(3, 3, 3, listOf("beta")),
            ),
            SemVerCase(
                "3.3.3-rc.1",
                SemVer(3, 3, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.3.4-alpha",
                SemVer(3, 3, 4, listOf("alpha")),
            ),
            SemVerCase(
                "3.3.4-beta",
                SemVer(3, 3, 4, listOf("beta")),
            ),
            SemVerCase(
                "3.3.4-rc.1",
                SemVer(3, 3, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.4.0-alpha",
                SemVer(3, 4, 0, listOf("alpha")),
            ),
            SemVerCase(
                "3.4.0-beta",
                SemVer(3, 4, 0, listOf("beta")),
            ),
            SemVerCase(
                "3.4.0-rc.1",
                SemVer(3, 4, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.4.1-alpha",
                SemVer(3, 4, 1, listOf("alpha")),
            ),
            SemVerCase(
                "3.4.1-beta",
                SemVer(3, 4, 1, listOf("beta")),
            ),
            SemVerCase(
                "3.4.1-rc.1",
                SemVer(3, 4, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.4.2-alpha",
                SemVer(3, 4, 2, listOf("alpha")),
            ),
            SemVerCase(
                "3.4.2-beta",
                SemVer(3, 4, 2, listOf("beta")),
            ),
            SemVerCase(
                "3.4.2-rc.1",
                SemVer(3, 4, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.4.3-alpha",
                SemVer(3, 4, 3, listOf("alpha")),
            ),
            SemVerCase(
                "3.4.3-beta",
                SemVer(3, 4, 3, listOf("beta")),
            ),
            SemVerCase(
                "3.4.3-rc.1",
                SemVer(3, 4, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "3.4.4-alpha",
                SemVer(3, 4, 4, listOf("alpha")),
            ),
            SemVerCase(
                "3.4.4-beta",
                SemVer(3, 4, 4, listOf("beta")),
            ),
            SemVerCase(
                "3.4.4-rc.1",
                SemVer(3, 4, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.0.0-alpha",
                SemVer(4, 0, 0, listOf("alpha")),
            ),
            SemVerCase(
                "4.0.0-beta",
                SemVer(4, 0, 0, listOf("beta")),
            ),
            SemVerCase(
                "4.0.0-rc.1",
                SemVer(4, 0, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.0.1-alpha",
                SemVer(4, 0, 1, listOf("alpha")),
            ),
            SemVerCase(
                "4.0.1-beta",
                SemVer(4, 0, 1, listOf("beta")),
            ),
            SemVerCase(
                "4.0.1-rc.1",
                SemVer(4, 0, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.0.2-alpha",
                SemVer(4, 0, 2, listOf("alpha")),
            ),
            SemVerCase(
                "4.0.2-beta",
                SemVer(4, 0, 2, listOf("beta")),
            ),
            SemVerCase(
                "4.0.2-rc.1",
                SemVer(4, 0, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.0.3-alpha",
                SemVer(4, 0, 3, listOf("alpha")),
            ),
            SemVerCase(
                "4.0.3-beta",
                SemVer(4, 0, 3, listOf("beta")),
            ),
            SemVerCase(
                "4.0.3-rc.1",
                SemVer(4, 0, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.0.4-alpha",
                SemVer(4, 0, 4, listOf("alpha")),
            ),
            SemVerCase(
                "4.0.4-beta",
                SemVer(4, 0, 4, listOf("beta")),
            ),
            SemVerCase(
                "4.0.4-rc.1",
                SemVer(4, 0, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.1.0-alpha",
                SemVer(4, 1, 0, listOf("alpha")),
            ),
            SemVerCase(
                "4.1.0-beta",
                SemVer(4, 1, 0, listOf("beta")),
            ),
            SemVerCase(
                "4.1.0-rc.1",
                SemVer(4, 1, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.1.1-alpha",
                SemVer(4, 1, 1, listOf("alpha")),
            ),
            SemVerCase(
                "4.1.1-beta",
                SemVer(4, 1, 1, listOf("beta")),
            ),
            SemVerCase(
                "4.1.1-rc.1",
                SemVer(4, 1, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.1.2-alpha",
                SemVer(4, 1, 2, listOf("alpha")),
            ),
            SemVerCase(
                "4.1.2-beta",
                SemVer(4, 1, 2, listOf("beta")),
            ),
            SemVerCase(
                "4.1.2-rc.1",
                SemVer(4, 1, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.1.3-alpha",
                SemVer(4, 1, 3, listOf("alpha")),
            ),
            SemVerCase(
                "4.1.3-beta",
                SemVer(4, 1, 3, listOf("beta")),
            ),
            SemVerCase(
                "4.1.3-rc.1",
                SemVer(4, 1, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.1.4-alpha",
                SemVer(4, 1, 4, listOf("alpha")),
            ),
            SemVerCase(
                "4.1.4-beta",
                SemVer(4, 1, 4, listOf("beta")),
            ),
            SemVerCase(
                "4.1.4-rc.1",
                SemVer(4, 1, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.2.0-alpha",
                SemVer(4, 2, 0, listOf("alpha")),
            ),
            SemVerCase(
                "4.2.0-beta",
                SemVer(4, 2, 0, listOf("beta")),
            ),
            SemVerCase(
                "4.2.0-rc.1",
                SemVer(4, 2, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.2.1-alpha",
                SemVer(4, 2, 1, listOf("alpha")),
            ),
            SemVerCase(
                "4.2.1-beta",
                SemVer(4, 2, 1, listOf("beta")),
            ),
            SemVerCase(
                "4.2.1-rc.1",
                SemVer(4, 2, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.2.2-alpha",
                SemVer(4, 2, 2, listOf("alpha")),
            ),
            SemVerCase(
                "4.2.2-beta",
                SemVer(4, 2, 2, listOf("beta")),
            ),
            SemVerCase(
                "4.2.2-rc.1",
                SemVer(4, 2, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.2.3-alpha",
                SemVer(4, 2, 3, listOf("alpha")),
            ),
            SemVerCase(
                "4.2.3-beta",
                SemVer(4, 2, 3, listOf("beta")),
            ),
            SemVerCase(
                "4.2.3-rc.1",
                SemVer(4, 2, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.2.4-alpha",
                SemVer(4, 2, 4, listOf("alpha")),
            ),
            SemVerCase(
                "4.2.4-beta",
                SemVer(4, 2, 4, listOf("beta")),
            ),
            SemVerCase(
                "4.2.4-rc.1",
                SemVer(4, 2, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.3.0-alpha",
                SemVer(4, 3, 0, listOf("alpha")),
            ),
            SemVerCase(
                "4.3.0-beta",
                SemVer(4, 3, 0, listOf("beta")),
            ),
            SemVerCase(
                "4.3.0-rc.1",
                SemVer(4, 3, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.3.1-alpha",
                SemVer(4, 3, 1, listOf("alpha")),
            ),
            SemVerCase(
                "4.3.1-beta",
                SemVer(4, 3, 1, listOf("beta")),
            ),
            SemVerCase(
                "4.3.1-rc.1",
                SemVer(4, 3, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.3.2-alpha",
                SemVer(4, 3, 2, listOf("alpha")),
            ),
            SemVerCase(
                "4.3.2-beta",
                SemVer(4, 3, 2, listOf("beta")),
            ),
            SemVerCase(
                "4.3.2-rc.1",
                SemVer(4, 3, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.3.3-alpha",
                SemVer(4, 3, 3, listOf("alpha")),
            ),
            SemVerCase(
                "4.3.3-beta",
                SemVer(4, 3, 3, listOf("beta")),
            ),
            SemVerCase(
                "4.3.3-rc.1",
                SemVer(4, 3, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.3.4-alpha",
                SemVer(4, 3, 4, listOf("alpha")),
            ),
            SemVerCase(
                "4.3.4-beta",
                SemVer(4, 3, 4, listOf("beta")),
            ),
            SemVerCase(
                "4.3.4-rc.1",
                SemVer(4, 3, 4, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.4.0-alpha",
                SemVer(4, 4, 0, listOf("alpha")),
            ),
            SemVerCase(
                "4.4.0-beta",
                SemVer(4, 4, 0, listOf("beta")),
            ),
            SemVerCase(
                "4.4.0-rc.1",
                SemVer(4, 4, 0, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.4.1-alpha",
                SemVer(4, 4, 1, listOf("alpha")),
            ),
            SemVerCase(
                "4.4.1-beta",
                SemVer(4, 4, 1, listOf("beta")),
            ),
            SemVerCase(
                "4.4.1-rc.1",
                SemVer(4, 4, 1, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.4.2-alpha",
                SemVer(4, 4, 2, listOf("alpha")),
            ),
            SemVerCase(
                "4.4.2-beta",
                SemVer(4, 4, 2, listOf("beta")),
            ),
            SemVerCase(
                "4.4.2-rc.1",
                SemVer(4, 4, 2, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.4.3-alpha",
                SemVer(4, 4, 3, listOf("alpha")),
            ),
            SemVerCase(
                "4.4.3-beta",
                SemVer(4, 4, 3, listOf("beta")),
            ),
            SemVerCase(
                "4.4.3-rc.1",
                SemVer(4, 4, 3, listOf("rc", "1")),
            ),
            SemVerCase(
                "4.4.4-alpha",
                SemVer(4, 4, 4, listOf("alpha")),
            ),
            SemVerCase(
                "4.4.4-beta",
                SemVer(4, 4, 4, listOf("beta")),
            ),
            SemVerCase(
                "4.4.4-rc.1",
                SemVer(4, 4, 4, listOf("rc", "1")),
            ),
        )
        assertEquals(1585, cases.size)
        for (case in cases) {
            val parsed = SemVer.parse(case.text)
            assertNotNull(case.text, parsed)
            assertEquals(case.text, case.expected, parsed)
            assertEquals(case.text, case.expected.major, parsed!!.major)
            assertEquals(case.text, case.expected.minor, parsed.minor)
            assertEquals(case.text, case.expected.patch, parsed.patch)
            assertEquals(case.text, case.expected.toString(), parsed.toString())
            assertEquals(case.text, 0, parsed.compareTo(case.expected))
            assertEquals(case.text, case.expected.copy(), parsed)
        }
    }
}
private data class SemVerCase(val text: String, val expected: SemVer)
