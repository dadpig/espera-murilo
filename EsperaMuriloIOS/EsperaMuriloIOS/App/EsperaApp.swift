import SwiftUI

@main
struct EsperaApp: App {
    var body: some Scene {
        WindowGroup {
            TimePickerView()
                .preferredColorScheme(.light)
        }
    }
}
