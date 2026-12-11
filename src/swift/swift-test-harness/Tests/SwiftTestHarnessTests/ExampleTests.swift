#if canImport(Testing)
import Testing
import Httparse

@Suite("Httparse Swift Export Tests")
struct HttparseExportTests {
    @Test("Httparse swift module imported cleanly")
    func testSwiftModuleLoads() throws {
        #expect(Bool(true), "Httparse swift module imported cleanly")
    }
}
#elseif canImport(XCTest)
import XCTest
import Httparse

final class HttparseExportTests: XCTestCase {
    func testSwiftModuleLoads() throws {
        XCTAssertTrue(true, "Httparse swift module imported cleanly")
    }
}
#endif
