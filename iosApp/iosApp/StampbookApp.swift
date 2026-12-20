import SwiftUI
import Shared

@main
struct StampbookApp: App {
    @StateObject private var store = StampbookStore()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
                .task {
                    await store.start()
                }
        }
    }
}
