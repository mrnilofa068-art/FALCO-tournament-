package com.example

import com.example.data.repository.FlcoRepository
import com.example.ui.screens.sanitizeDigitsInput
import com.example.ui.screens.sanitizePasswordInput
import com.example.ui.screens.sanitizePhonePaste
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `sequential user ids format properly from 1 to 1002`() {
        assertEquals("0000000001", FlcoRepository.formatSequentialUserId(1))
        assertEquals("0000000002", FlcoRepository.formatSequentialUserId(2))
        assertEquals("0000000003", FlcoRepository.formatSequentialUserId(3))
        assertEquals("0000000010", FlcoRepository.formatSequentialUserId(10))
        assertEquals("0000000100", FlcoRepository.formatSequentialUserId(100))
        assertEquals("0000001000", FlcoRepository.formatSequentialUserId(1000))
        assertEquals("0000001001", FlcoRepository.formatSequentialUserId(1001))
        assertEquals("0000001002", FlcoRepository.formatSequentialUserId(1002))
    }

    @Test
    fun `parsePaymentSms extracts method amount trxId and sender from bKash Nagad Rocket SMS`() {
        val bkashSms = "You have received Tk 20.00 from 01712345678. Fee Tk 0.00. Balance Tk 1,250.00. TrxID BGH7K9M2P1 at 10/12/2026 14:30"
        val parsedBkash = FlcoRepository.parsePaymentSms(bkashSms, fallbackMethod = "bKash")
        assertEquals("bKash", parsedBkash.method)
        assertEquals("20", parsedBkash.amountText)
        assertEquals("BGH7K9M2P1", parsedBkash.trxId)
        assertEquals("01712345678", parsedBkash.senderHint)

        val nagadSms = "Money Received. Amount: Tk 150.00 Sender: 01898765432 Ref: N/A TxnID: 72K9M4PQ10 Nagad"
        val parsedNagad = FlcoRepository.parsePaymentSms(nagadSms, fallbackMethod = "bKash")
        assertEquals("Nagad", parsedNagad.method)
        assertEquals("150", parsedNagad.amountText)
        assertEquals("72K9M4PQ10", parsedNagad.trxId)
        assertEquals("01898765432", parsedNagad.senderHint)

        val rocketSms = "Rocket Cash In from 01911223344 BDT 50.50 TrxID: RKT8899AA1"
        val parsedRocket = FlcoRepository.parsePaymentSms(rocketSms, fallbackMethod = "bKash")
        assertEquals("Rocket", parsedRocket.method)
        assertEquals("50.50", parsedRocket.amountText)
        assertEquals("RKT8899AA1", parsedRocket.trxId)
        assertEquals("01911223344", parsedRocket.senderHint)

        val suffixSms = "Nagad: Received 500 taka from 01611223344 Ref: Payment TxnID: NGD998877"
        val parsedSuffix = FlcoRepository.parsePaymentSms(suffixSms, fallbackMethod = "bKash")
        assertEquals("Nagad", parsedSuffix.method)
        assertEquals("500", parsedSuffix.amountText)
        assertEquals("NGD998877", parsedSuffix.trxId)
        assertEquals("01611223344", parsedSuffix.senderHint)
    }

    @Test
    fun `paste sanitizers handle trailing spaces newlines and prefixes cleanly`() {
        assertEquals("1122334455", sanitizePasswordInput("", " 1122334455\n"))
        assertEquals("1122334455", sanitizePasswordInput("1122334455", "1122334455X"))
        assertEquals("0000000001", sanitizeDigitsInput("ID: 0000-0000-01 ", 10))
        assertEquals("01712345678", sanitizePhonePaste("+8801712-345 678\n"))
    }

    @Test
    fun `team size defaults and entry fee calculation match solo duo and squad modes`() {
        assertEquals(4, FlcoRepository.defaultTeamSizeForMode("BR Squad"))
        assertEquals(4, FlcoRepository.defaultTeamSizeForMode("CS 4v4"))
        assertEquals(2, FlcoRepository.defaultTeamSizeForMode("BR Duo"))
        assertEquals(1, FlcoRepository.defaultTeamSizeForMode("BR Solo"))

        assertEquals(40.0, FlcoRepository.calculateEntryFee("BR Squad", 40.0, 4), 0.001)
        assertEquals(50.0, FlcoRepository.calculateEntryFee("CS 4v4", 50.0, 4), 0.001)
        assertEquals(120.0, FlcoRepository.calculateEntryFee("BR Solo", 30.0, 4), 0.001)
        assertEquals(30.0, FlcoRepository.calculateEntryFee("BR Solo", 30.0, 1), 0.001)
    }
}
