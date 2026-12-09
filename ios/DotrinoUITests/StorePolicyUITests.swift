import XCTest

/// CONVENCIONES §16.5: in iOS nothing about paying or donating, anywhere the app draws: its web tabs
/// (home, profile, vault) and its native screen (Requests). App Store rejected Songbook 0.1.13 (2.5.19,
/// 2026-12-09) for the Ko-fi coin of a web page. Same test in every iOS app (model: dotrino-songbook).
final class StorePolicyUITests: XCTestCase {
    static let money = #"(?i)ko-?fi|paypal|patreon|don(ar|ate|ation|aci)|apoy|support the|suscr|subscri|premium|precio|price|\$\s?\d"#

    private func texts(_ app: XCUIApplication) -> [String] {
        let q = [app.staticTexts, app.buttons, app.links, app.webViews.staticTexts, app.webViews.buttons, app.webViews.links]
        return q.flatMap { $0.allElementsBoundByIndex }.filter { $0.exists }.map { $0.label }
    }

    func testNoMoneyOnScreen() {
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.tabBars.firstMatch.waitForExistence(timeout: 30), "the tabs are on screen")
        let re = try! NSRegularExpression(pattern: Self.money)
        func check(_ where_: String) {
            for t in texts(app) where re.firstMatch(in: t, range: NSRange(t.startIndex..., in: t)) != nil {
                XCTFail("«\(t)» on screen (\(where_))")
            }
        }
        for (i, name) in ["home", "profile", "vault"].enumerated() {
            app.tabBars.buttons.element(boundBy: i).tap()
            _ = app.webViews.firstMatch.waitForExistence(timeout: 15)
            sleep(6) // the page draws its top bar after loading
            check("\(name) tab")
        }
        app.tabBars.buttons.element(boundBy: 3).tap()
        let feedback = app.buttons["support-coin"]
        XCTAssertTrue(feedback.waitForExistence(timeout: 10), "the native top bar is on screen")
        check("requests tab")
        feedback.tap()
        XCTAssertTrue(app.staticTexts.matching(NSPredicate(format: "label == 'Comparte y opina' OR label == 'Share and feedback'")).firstMatch.waitForExistence(timeout: 5))
        check("share and feedback sheet")
    }
}
