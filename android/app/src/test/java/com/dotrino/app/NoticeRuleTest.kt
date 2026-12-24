package com.dotrino.app

import com.dotrino.sdk.VaultNotice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which vault notices become a system notification (`NoticeRule`). Same as iOS's `NoticeRuleTests`. */
class NoticeRuleTest {
    private fun notice(id: String, ev: String, ts: Long) = VaultNotice(id = id, ev = ev, version = "1.0.0", from = "", ts = ts)
    private val updated = notice("u", "updated", 1)
    private val delivered = notice("d", "delivered", 2)

    @Test fun deliveredNeverHidesAnUpdateEvenWhenItIsNewer() {
        assertEquals(updated, NoticeRule.fresh(listOf(updated, delivered), emptySet()))
    }

    @Test fun deliveredAloneSaysNothing() {
        assertNull(NoticeRule.fresh(listOf(delivered), emptySet()))
    }

    @Test fun anUpdateAlreadyShownAndANewDeliveredSayNothing() {
        assertNull(NoticeRule.fresh(listOf(updated, delivered), setOf("u")))
    }

    @Test fun aDeliveredSubjectIsNotNotified() {
        assertFalse(NoticeRule.announces("delivered"))
    }

    @Test fun updatesAreNotified() {
        for (ev in listOf("updated", "update-needs-root")) {
            assertTrue(NoticeRule.announces(ev))
            val n = notice("x", ev, 3)
            assertEquals(n, NoticeRule.fresh(listOf(n, delivered), emptySet()))
        }
    }
}
