import SwiftUI

/// Placeholder for the custom wait animation.
///
/// Drop your animation implementation here — for example, a Lottie view,
/// a SpriteKit scene, a custom `Canvas`/`TimelineView`, or a `SwiftUI`
/// animation driven by `progress` (0 → 1 as the wait elapses) and
/// `isRunning` (true while the timer is ticking).
///
/// The placeholder shown below is intentionally minimal so the screen
/// stays calm while you plug in the final animation.
struct WaitAnimationView: View {
    /// 0 at start, 1 when the wait finishes.
    let progress: Double
    /// True while the countdown is actively running.
    let isRunning: Bool
    /// True when the countdown has reached zero.
    let isFinished: Bool

    var body: some View {
        ZStack {
            // TODO: Replace this block with the final animation.
            placeholder
        }
        .accessibilityHidden(true)
    }

    private var placeholder: some View {
        ZStack {
            Circle()
                .fill(Theme.Palette.primarySoft.opacity(0.6))
                .scaleEffect(isRunning ? 1.05 : 1.0)
                .animation(
                    .easeInOut(duration: 1.8).repeatForever(autoreverses: true),
                    value: isRunning
                )

            Image(systemName: isFinished ? "star.fill" : "hourglass")
                .font(.system(size: 72, weight: .regular))
                .foregroundStyle(Theme.Palette.primary)
                .symbolEffect(.pulse, options: .repeating, isActive: isRunning && !isFinished)
        }
    }
}

#Preview {
    WaitAnimationView(progress: 0.4, isRunning: true, isFinished: false)
        .frame(width: 260, height: 260)
        .padding()
        .background(Theme.softGradient)
}
