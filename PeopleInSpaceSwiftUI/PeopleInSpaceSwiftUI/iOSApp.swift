import SwiftUI
import common

@main
struct iOSApp: App {
    init() {
        di.initKoin()
    }

	var body: some Scene {
		WindowGroup {
			ContentView()
		}
	}
}
