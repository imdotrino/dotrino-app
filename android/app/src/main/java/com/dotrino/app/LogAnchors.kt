package com.dotrino.app

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.dotrino.sdk.LogAnchor
import com.dotrino.sdk.VaultNotice

/**
 * EL ANCLA DE LA BITÁCORA, guardada en este teléfono (vault ≥ 0.104.0).
 *
 * La bóveda sella cada pocas horas la cabeza de su bitácora y la manda, callada, a quien
 * aprueba. Este teléfono guarda la última DE CADA BÓVEDA de cada cuenta: si llega una con menos
 * entradas, o con las mismas y otra cabeza, alguien cortó o reescribió el final de la bitácora
 * en esa máquina, y eso es justo lo que la cadena sola no deja ver. Entonces se avisa, una vez
 * por ancla distinta, y la buena (la vieja) se queda guardada.
 *
 * Por bóveda, no por cuenta: cada bóveda de una cuenta lleva su propia bitácora con su propio
 * contador. Guardando una por cuenta, el ancla de una hermana contra la de otra avisaba de un
 * corte que no existía (2026-12-06, «Your vault lost records»).
 */
object LogAnchors {
    private const val TAG = "LogAnchors"
    private const val PREFS = "log-anchors"

    /**
     * Compara el ancla más nueva de cada bóveda de [notices] con la guardada de esa bóveda en
     * [accountId]. Devuelve el veredicto de [LogAnchor.compare] por bóveda (vacío si no vino ninguna).
     */
    fun check(ctx: Context, accountId: String, notices: List<VaultNotice>): Map<String, String> {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // Lo que se guardó por cuenta, antes de saber de qué bóveda era cada ancla, no se puede
        // comparar con nada: fuera.
        if (prefs.contains(accountId) || prefs.contains("alarm:$accountId")) {
            prefs.edit().remove(accountId).remove("alarm:$accountId").apply()
        }
        return LogAnchor.latestByVault(notices).mapNotNull { (vault, next) ->
            val seq = next.logSeq ?: return@mapNotNull null
            val head = next.head ?: return@mapNotNull null
            val key = "$accountId|$vault"
            val kept = prefs.getString(key, null)?.split('|')
            val verdict = LogAnchor.compare(kept?.getOrNull(0)?.toLongOrNull(), kept?.getOrNull(1), seq, head)
            if (LogAnchor.isAlarm(verdict)) {
                val alarmKey = "alarm:$key"
                val incoming = "$seq|$head"
                if (prefs.getString(alarmKey, null) != incoming) {
                    Log.w(TAG, "account $accountId, vault $vault: log anchor $verdict (kept ${kept?.getOrNull(0)}, got $seq)")
                    prefs.edit().putString(alarmKey, incoming).apply()
                    notifyCut(ctx)
                }
            } else if (verdict != LogAnchor.SAME) {
                prefs.edit().putString(key, "$seq|$head").apply()
            }
            vault to verdict
        }.toMap()
    }

    private fun notifyCut(ctx: Context) {
        PushService.ensureChannel(ctx)
        val body = ctx.getString(R.string.notif_log_cut_body)
        val open = Intent(ctx, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP }
        val pi = PendingIntent.getActivity(ctx, 3, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, PushService.CHANNEL)
            .setSmallIcon(R.drawable.ic_vault)
            .setContentTitle(ctx.getString(R.string.notif_log_cut_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try { (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(1003, n) } catch (_: SecurityException) {}
    }
}
