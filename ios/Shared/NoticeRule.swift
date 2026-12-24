import DotrinoNative

/// WHICH VAULT NOTICES BECOME A SYSTEM NOTIFICATION. Same as Android's `NoticeRule.kt`.
///
/// `delivered` (an unattended device took keys or a password) never does (owner, 2026-12-23:
/// «dotrino app sigue recibiendo notificaciones de dispositivos unattended»). It is still listed in
/// «Last 24 hours» (`MoveText`). A vault before 0.207.4 still rings for it, with it as the subject.
enum NoticeRule {
    /// Two devices answered the same pairing invitation and it was cancelled.
    static let evContested = "pairing-contested"

    /// WHAT A NOTICE SAYS in its system notification. A type this app does not know says only that
    /// there is news: never that something was updated.
    static func message(_ n: VaultNotice, _ t: RequestText.T) -> (title: String, body: String) {
        switch n.ev {
        case "updated":
            return (n.device.map { t("notif_updated_device_title", [$0]) } ?? t("notif_updated_title", []),
                    t("notif_updated_body", [n.version]))
        case "update-needs-root":
            return (n.device.map { t("notif_needs_root_device_title", [$0]) } ?? t("notif_needs_root_title", []),
                    t("notif_needs_root_body", [n.version]))
        case evContested:
            return (t("notif_contested_title", []), t("notif_contested_body", []))
        default:
            return (t("notif_nothing_title", []), t("notif_nothing_body", []))
        }
    }

    /// The subject of a ring that is a notice and not a request: is it said?
    static func announces(_ ev: String) -> Bool { ev != "delivered" }

    /// The notices of the list that are news worth a notification. The rest never hides them.
    static func news(_ notices: [VaultNotice]) -> [VaultNotice] {
        notices.filter { $0.ev == "updated" || $0.ev == "update-needs-root" }
    }

    /// The newest piece of news this phone has not shown yet, or `nil`.
    static func fresh(_ notices: [VaultNotice], shown: Set<String>) -> VaultNotice? {
        news(notices).filter { !shown.contains($0.id) }.max(by: { $0.ts < $1.ts })
    }
}
