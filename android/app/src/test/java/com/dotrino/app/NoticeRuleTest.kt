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

    private val words = MoveText.Strings { id, args ->
        String.format(mapOf(
            R.string.notif_updated_title to "Tu bóveda se actualizó",
            R.string.notif_updated_body to "Ahora corre la %1\$s.",
            R.string.notif_contested_title to "Dos aparatos respondieron a tu invitación",
            R.string.notif_contested_body to "Se canceló y ninguno entró. Genera otra invitación.",
            R.string.notif_nothing_title to "Novedades en tu bóveda",
            R.string.notif_nothing_body to "No hay nada que aprobar. Toca para ver.",
        ).getValue(id), *args)
    }

    @Test fun aContestedPairingSaysWhatHappened() {
        // As it comes in the sealed subject: no version and no devices.
        val n = VaultNotice(id = "p", ev = "pairing-contested", version = "", from = "", ts = 1)
        assertTrue(NoticeRule.announces(n.ev))
        assertEquals(NoticeRule.Message("Dos aparatos respondieron a tu invitación", "Se canceló y ninguno entró. Genera otra invitación."),
            NoticeRule.message(words, n))
    }

    @Test fun anUnknownNoticeDoesNotSayItWasUpdated() {
        for (ev in listOf("answered", "log-anchor", "something-new")) {
            assertEquals(NoticeRule.Message("Novedades en tu bóveda", "No hay nada que aprobar. Toca para ver."),
                NoticeRule.message(words, notice("x", ev, 1)))
        }
    }

    @Test fun anUpdateStillSaysItWasUpdated() {
        assertEquals(NoticeRule.Message("Tu bóveda se actualizó", "Ahora corre la 1.0.0."), NoticeRule.message(words, updated))
    }

    @Test fun anIncidentDoesNotReplaceAnUpdateOrARequest() {
        val ids = listOf(1001, NoticeRule.notificationId("updated"), NoticeRule.notificationId("pairing-contested"), NoticeRule.notificationId("something-new"))
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun updatesAreNotified() {
        for (ev in listOf("updated", "update-needs-root")) {
            assertTrue(NoticeRule.announces(ev))
            val n = notice("x", ev, 3)
            assertEquals(n, NoticeRule.fresh(listOf(n, delivered), emptySet()))
        }
    }
}
