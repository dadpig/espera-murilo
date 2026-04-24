import SwiftUI

enum Theme {
    enum Palette {
        static let background = Color(red: 0.96, green: 0.97, blue: 1.00)
        static let surface = Color.white
        static let primary = Color(red: 0.45, green: 0.63, blue: 0.95)
        static let primarySoft = Color(red: 0.80, green: 0.87, blue: 0.99)
        static let accent = Color(red: 0.58, green: 0.82, blue: 0.70)
        static let textPrimary = Color(red: 0.18, green: 0.22, blue: 0.32)
        static let textSecondary = Color(red: 0.47, green: 0.52, blue: 0.62)
    }

    enum Layout {
        static let cardCorner: CGFloat = 24
        static let buttonCorner: CGFloat = 18
        static let screenPadding: CGFloat = 24
    }

    static let softGradient = LinearGradient(
        colors: [
            Color(red: 0.93, green: 0.95, blue: 1.00),
            Color(red: 0.98, green: 0.96, blue: 1.00)
        ],
        startPoint: .top,
        endPoint: .bottom
    )
}

extension View {
    func cardStyle() -> some View {
        self
            .background(Theme.Palette.surface, in: RoundedRectangle(cornerRadius: Theme.Layout.cardCorner))
            .shadow(color: .black.opacity(0.05), radius: 12, y: 6)
    }
}
