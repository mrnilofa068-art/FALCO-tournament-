package com.example

import com.example.data.repository.FlcoRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `sequential user ids format properly from 1 to 1002`() {
        assertEquals("0000000001", FlcoRepository.formatSequentialUserId(1))
        assertEquals("0000000002", FlcoRepository.formatSequentialUserId(2))
        assertEquals("0000000010", FlcoRepository.formatSequentialUserId(10))
        assertEquals("0000001000", FlcoRepository.formatSequentialUserId(1000))
        assertEquals("0000001001", FlcoRepository.formatSequentialUserId(1001))
        assertEquals("0000001002", FlcoRepository.formatSequentialUserId(1002))
    }
}
