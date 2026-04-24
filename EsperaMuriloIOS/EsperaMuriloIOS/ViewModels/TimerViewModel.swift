import Foundation
import Combine

@MainActor
final class TimerViewModel: ObservableObject {
    @Published private(set) var remaining: TimeInterval
    @Published private(set) var isRunning: Bool = false
    @Published private(set) var isFinished: Bool = false

    let total: TimeInterval
    private var timer: AnyCancellable?

    init(total: TimeInterval) {
        self.total = total
        self.remaining = total
    }

    var progress: Double {
        guard total > 0 else { return 0 }
        return 1 - (remaining / total)
    }

    var formattedRemaining: String {
        let seconds = max(0, Int(remaining.rounded(.up)))
        let minutes = seconds / 60
        let secs = seconds % 60
        return minutes > 0
            ? String(format: "%d:%02d", minutes, secs)
            : "\(secs)"
    }

    func start() {
        guard !isRunning, !isFinished else { return }
        isRunning = true
        let tick: TimeInterval = 0.05
        timer = Timer.publish(every: tick, on: .main, in: .common)
            .autoconnect()
            .sink { [weak self] _ in
                guard let self else { return }
                self.remaining = max(0, self.remaining - tick)
                if self.remaining <= 0 {
                    self.finish()
                }
            }
    }

    func pause() {
        timer?.cancel()
        timer = nil
        isRunning = false
    }

    func reset() {
        pause()
        remaining = total
        isFinished = false
    }

    private func finish() {
        pause()
        isFinished = true
    }
}
