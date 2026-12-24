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
    /** The subject of a ring that is a notice and not a request: is it said? */
    fun announces(ev: String): Boolean = ev != "delivered"

    /** The notices of the list that are news worth a notification. The rest never hides them. */
    fun news(notices: List<VaultNotice>): List<VaultNotice> =
        notices.filter { it.ev == "updated" || it.ev == "update-needs-root" }

    /** The newest piece of news this phone has not shown yet, or `null`. */
    fun fresh(notices: List<VaultNotice>, shown: Set<String>): VaultNotice? =
        news(notices).filter { it.id !in shown }.maxByOrNull { it.ts }
}
