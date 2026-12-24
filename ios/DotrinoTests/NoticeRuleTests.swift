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

    func testUpdatesAreNotified() {
        for ev in ["updated", "update-needs-root"] {
            XCTAssertTrue(NoticeRule.announces(ev))
            XCTAssertEqual(NoticeRule.fresh([notice("x", ev, 3), delivered], shown: [])?.id, "x")
        }
    }
}
