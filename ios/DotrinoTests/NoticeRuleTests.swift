import DotrinoNative
import XCTest
@testable import Dotrino

/// Which vault notices become a system notification (`NoticeRule`). Same as Android's `NoticeRuleTest.kt`.
final class NoticeRuleTests: XCTestCase {
    private func notice(_ id: String, _ ev: String, _ ts: Int64) -> VaultNotice {
        VaultNotice(id: id, ev: ev, version: "1.0.0", from: "", ts: ts)
    }
    private var updated: VaultNotice { notice("u", "updated", 1) }
    private var delivered: VaultNotice { notice("d", "delivered", 2) }

    func testDeliveredNeverHidesAnUpdateEvenWhenItIsNewer() {
        XCTAssertEqual(NoticeRule.fresh([updated, delivered], shown: [])?.id, "u")
    }

    func testDeliveredAloneSaysNothing() {
        XCTAssertNil(NoticeRule.fresh([delivered], shown: []))
    }

    func testAnUpdateAlreadyShownAndANewDeliveredSayNothing() {
        XCTAssertNil(NoticeRule.fresh([updated, delivered], shown: ["u"]))
    }

    func testADeliveredSubjectIsNotNotified() {
        XCTAssertFalse(NoticeRule.announces("delivered"))
    }

    private let es: [String: String] = [
        "notif_updated_title": "Tu bóveda se actualizó",
        "notif_updated_body": "Ahora corre la %@.",
        "notif_contested_title": "Dos aparatos respondieron a tu invitación",
        "notif_contested_body": "Se canceló y ninguno entró. Genera otra invitación.",
        "notif_nothing_title": "Novedades en tu bóveda",
        "notif_nothing_body": "No hay nada que aprobar. Toca para ver.",
    ]
    private func t(_ key: String, _ args: [CVarArg]) -> String { String(format: es[key]!, arguments: args) }

    func testAContestedPairingSaysWhatHappened() {
        // As it comes in the sealed subject: no version and no devices.
        let n = VaultNotice(id: "p", ev: "pairing-contested", version: "", from: "", ts: 1)
        XCTAssertTrue(NoticeRule.announces(n.ev))
        let m = NoticeRule.message(n, t)
        XCTAssertEqual(m.title, "Dos aparatos respondieron a tu invitación")
        XCTAssertEqual(m.body, "Se canceló y ninguno entró. Genera otra invitación.")
    }

    func testAnUnknownNoticeDoesNotSayItWasUpdated() {
        for ev in ["answered", "log-anchor", "something-new"] {
            let m = NoticeRule.message(notice("x", ev, 1), t)
            XCTAssertEqual(m.title, "Novedades en tu bóveda")
            XCTAssertEqual(m.body, "No hay nada que aprobar. Toca para ver.")
        }
    }

    func testAnUpdateStillSaysItWasUpdated() {
        let m = NoticeRule.message(updated, t)
        XCTAssertEqual(m.title, "Tu bóveda se actualizó")
        XCTAssertEqual(m.body, "Ahora corre la 1.0.0.")
    }

    func testUpdatesAreNotified() {
        for ev in ["updated", "update-needs-root"] {
            XCTAssertTrue(NoticeRule.announces(ev))
            XCTAssertEqual(NoticeRule.fresh([notice("x", ev, 3), delivered], shown: [])?.id, "x")
        }
    }
}
