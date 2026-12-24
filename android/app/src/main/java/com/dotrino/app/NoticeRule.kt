package com.dotrino.app

import com.dotrino.sdk.VaultNotice

/**
 * WHICH VAULT NOTICES BECOME A SYSTEM NOTIFICATION. Same as iOS's `NoticeRule.swift`.
 *
 * `delivered` (an unattended device took keys or a password) never does (owner, 2026-12-23: «dotrino
 * app sigue recibiendo notificaciones de dispositivos unattended»). It is still listed in «Last 24
 * hours» (`MoveText`). A vault before 0.207.4 still rings for it, with it as the sealed subject.
 */
object NoticeRule {
    /** Two devices answered the same pairing invitation and it was cancelled. */
    private const val EV_CONTESTED = "pairing-contested"

    data class Message(val title: String, val body: String)

    /**
     * WHAT A NOTICE SAYS in its system notification. A type this app does not know says only that
     * there is news: never that something was updated.
     */
    fun message(s: MoveText.Strings, n: VaultNotice): Message = when (n.ev) {
        "updated" -> Message(
            n.device?.let { s.get(R.string.notif_updated_device_title, it) } ?: s.get(R.string.notif_updated_title),
            s.get(R.string.notif_updated_body, n.version))
        "update-needs-root" -> Message(
            n.device?.let { s.get(R.string.notif_needs_root_device_title, it) } ?: s.get(R.string.notif_needs_root_title),
            s.get(R.string.notif_needs_root_body, n.version))
        EV_CONTESTED -> Message(s.get(R.string.notif_contested_title), s.get(R.string.notif_contested_body))
        else -> Message(s.get(R.string.notif_nothing_title), s.get(R.string.notif_nothing_body))
    }

    /** Its own slot per matter, so one does not replace another (1001 is the requests'). */
    fun notificationId(ev: String): Int = when (ev) {
        "updated", "update-needs-root" -> 1002
        EV_CONTESTED -> 1004
        else -> 1005
    }

    /** The subject of a ring that is a notice and not a request: is it said? */
    fun announces(ev: String): Boolean = ev != "delivered"

    /** The notices of the list that are news worth a notification. The rest never hides them. */
    fun news(notices: List<VaultNotice>): List<VaultNotice> =
        notices.filter { it.ev == "updated" || it.ev == "update-needs-root" }

    /** The newest piece of news this phone has not shown yet, or `null`. */
    fun fresh(notices: List<VaultNotice>, shown: Set<String>): VaultNotice? =
        news(notices).filter { it.id !in shown }.maxByOrNull { it.ts }
}
