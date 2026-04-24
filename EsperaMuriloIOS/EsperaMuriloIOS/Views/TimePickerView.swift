import SwiftUI

struct TimePickerView: View {
    @State private var selectedSeconds: Double = 30
    @State private var showTimer = false

    private let minSeconds: Double = 5
    private let maxSeconds: Double = 600

    private let presets: [Int] = [5, 15, 30, 60, 180, 600]

    var body: some View {
        NavigationStack {
            ZStack {
                Theme.softGradient.ignoresSafeArea()

                VStack(spacing: 28) {
                    header

                    timeDisplay

                    presetGrid

                    fineSlider

                    Spacer(minLength: 0)

                    startButton
                }
                .padding(.horizontal, Theme.Layout.screenPadding)
                .padding(.vertical, 16)
            }
            .navigationDestination(isPresented: $showTimer) {
                TimerView(totalSeconds: selectedSeconds)
            }
        }
    }

    private var header: some View {
        VStack(spacing: 6) {
            Text("Vamos esperar")
                .font(.system(.largeTitle, design: .rounded, weight: .bold))
                .foregroundStyle(Theme.Palette.textPrimary)
            Text("Escolha o tempo da espera")
                .font(.system(.subheadline, design: .rounded))
                .foregroundStyle(Theme.Palette.textSecondary)
        }
        .padding(.top, 8)
    }

    private var timeDisplay: some View {
        VStack(spacing: 4) {
            Text(format(seconds: Int(selectedSeconds)))
                .font(.system(size: 64, weight: .bold, design: .rounded))
                .foregroundStyle(Theme.Palette.primary)
                .contentTransition(.numericText())
                .animation(.snappy, value: selectedSeconds)

            Text(unitLabel(seconds: Int(selectedSeconds)))
                .font(.system(.headline, design: .rounded))
                .foregroundStyle(Theme.Palette.textSecondary)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 28)
        .cardStyle()
    }

    private var presetGrid: some View {
        LazyVGrid(
            columns: [GridItem(.adaptive(minimum: 90), spacing: 12)],
            spacing: 12
        ) {
            ForEach(presets, id: \.self) { value in
                PresetButton(
                    label: format(seconds: value),
                    isSelected: Int(selectedSeconds) == value
                ) {
                    withAnimation(.snappy) {
                        selectedSeconds = Double(value)
                    }
                }
            }
        }
    }

    private var fineSlider: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Ajuste fino")
                .font(.system(.subheadline, design: .rounded, weight: .semibold))
                .foregroundStyle(Theme.Palette.textSecondary)

            Slider(
                value: $selectedSeconds,
                in: minSeconds...maxSeconds,
                step: 5
            )
            .tint(Theme.Palette.primary)

            HStack {
                Text("5s")
                Spacer()
                Text("10min")
            }
            .font(.system(.caption, design: .rounded))
            .foregroundStyle(Theme.Palette.textSecondary)
        }
        .padding(16)
        .cardStyle()
    }

    private var startButton: some View {
        Button {
            showTimer = true
        } label: {
            HStack(spacing: 10) {
                Image(systemName: "play.fill")
                Text("Começar")
            }
            .font(.system(.title3, design: .rounded, weight: .bold))
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 18)
            .background(Theme.Palette.primary, in: RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner))
            .shadow(color: Theme.Palette.primary.opacity(0.35), radius: 12, y: 6)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Começar a espera")
    }

    private func format(seconds: Int) -> String {
        if seconds < 60 {
            return "\(seconds)s"
        }
        let minutes = seconds / 60
        let remainder = seconds % 60
        return remainder == 0 ? "\(minutes)min" : "\(minutes)m \(remainder)s"
    }

    private func unitLabel(seconds: Int) -> String {
        seconds < 60 ? "segundos" : "minutos"
    }
}

private struct PresetButton: View {
    let label: String
    let isSelected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(label)
                .font(.system(.headline, design: .rounded, weight: .semibold))
                .foregroundStyle(isSelected ? .white : Theme.Palette.textPrimary)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 16)
                .background(
                    RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner)
                        .fill(isSelected ? Theme.Palette.primary : Theme.Palette.surface)
                )
                .overlay(
                    RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner)
                        .stroke(Theme.Palette.primarySoft, lineWidth: isSelected ? 0 : 1)
                )
                .shadow(color: .black.opacity(isSelected ? 0.08 : 0.03), radius: 6, y: 3)
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    TimePickerView()
}
