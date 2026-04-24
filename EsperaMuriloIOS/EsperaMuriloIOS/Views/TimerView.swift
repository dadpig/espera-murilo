import SwiftUI

struct TimerView: View {
    let totalSeconds: Double

    @StateObject private var viewModel: TimerViewModel
    @Environment(\.dismiss) private var dismiss

    init(totalSeconds: Double) {
        self.totalSeconds = totalSeconds
        _viewModel = StateObject(wrappedValue: TimerViewModel(total: totalSeconds))
    }

    var body: some View {
        ZStack {
            Theme.softGradient.ignoresSafeArea()

            VStack(spacing: 32) {
                header

                animationStage

                countdownLabel

                Spacer(minLength: 0)

                controls
            }
            .padding(.horizontal, Theme.Layout.screenPadding)
            .padding(.vertical, 16)
        }
        .navigationBarBackButtonHidden(true)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button {
                    viewModel.pause()
                    dismiss()
                } label: {
                    Image(systemName: "xmark")
                        .font(.system(.headline, weight: .semibold))
                        .foregroundStyle(Theme.Palette.textSecondary)
                        .padding(10)
                        .background(Theme.Palette.surface, in: Circle())
                        .shadow(color: .black.opacity(0.05), radius: 4, y: 2)
                }
                .accessibilityLabel("Fechar")
            }
        }
        .onAppear {
            viewModel.start()
        }
    }

    private var header: some View {
        Text(viewModel.isFinished ? "Muito bem!" : "Espere um pouquinho")
            .font(.system(.title2, design: .rounded, weight: .bold))
            .foregroundStyle(Theme.Palette.textPrimary)
            .contentTransition(.opacity)
            .animation(.easeInOut, value: viewModel.isFinished)
    }

    private var animationStage: some View {
        ZStack {
            progressRing

            WaitAnimationView(
                progress: viewModel.progress,
                isRunning: viewModel.isRunning,
                isFinished: viewModel.isFinished
            )
            .padding(28)
        }
        .frame(maxWidth: .infinity)
        .aspectRatio(1, contentMode: .fit)
        .padding(16)
        .cardStyle()
    }

    private var progressRing: some View {
        ZStack {
            Circle()
                .stroke(Theme.Palette.primarySoft, lineWidth: 14)

            Circle()
                .trim(from: 0, to: max(0.001, viewModel.progress))
                .stroke(
                    viewModel.isFinished ? Theme.Palette.accent : Theme.Palette.primary,
                    style: StrokeStyle(lineWidth: 14, lineCap: .round)
                )
                .rotationEffect(.degrees(-90))
                .animation(.linear(duration: 0.1), value: viewModel.progress)
        }
        .padding(6)
    }

    private var countdownLabel: some View {
        Text(viewModel.formattedRemaining)
            .font(.system(size: 56, weight: .bold, design: .rounded))
            .foregroundStyle(Theme.Palette.primary)
            .monospacedDigit()
            .contentTransition(.numericText(countsDown: true))
            .animation(.snappy, value: viewModel.formattedRemaining)
    }

    private var controls: some View {
        HStack(spacing: 16) {
            SecondaryActionButton(
                systemImage: "arrow.counterclockwise",
                label: "Reiniciar"
            ) {
                viewModel.reset()
                viewModel.start()
            }

            PrimaryActionButton(
                systemImage: viewModel.isFinished
                    ? "checkmark"
                    : (viewModel.isRunning ? "pause.fill" : "play.fill"),
                label: viewModel.isFinished
                    ? "Pronto"
                    : (viewModel.isRunning ? "Pausar" : "Continuar")
            ) {
                if viewModel.isFinished {
                    dismiss()
                } else if viewModel.isRunning {
                    viewModel.pause()
                } else {
                    viewModel.start()
                }
            }
        }
    }
}

private struct PrimaryActionButton: View {
    let systemImage: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                Image(systemName: systemImage)
                Text(label)
            }
            .font(.system(.title3, design: .rounded, weight: .bold))
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 18)
            .background(Theme.Palette.primary, in: RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner))
            .shadow(color: Theme.Palette.primary.opacity(0.35), radius: 12, y: 6)
        }
        .buttonStyle(.plain)
    }
}

private struct SecondaryActionButton: View {
    let systemImage: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                Image(systemName: systemImage)
                Text(label)
            }
            .font(.system(.title3, design: .rounded, weight: .semibold))
            .foregroundStyle(Theme.Palette.primary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 18)
            .background(Theme.Palette.surface, in: RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner))
            .overlay(
                RoundedRectangle(cornerRadius: Theme.Layout.buttonCorner)
                    .stroke(Theme.Palette.primarySoft, lineWidth: 1)
            )
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    NavigationStack {
        TimerView(totalSeconds: 30)
    }
}
