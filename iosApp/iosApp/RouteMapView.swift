import Shared
import SwiftUI

/// 1:1 Tickets hero card — MapKit 3D satellite globe with brass arcs, Replay, Expand, KPI.
struct RouteMapView: View {
    let routes: [FlightRoutePair]
    let tickets: [FlightTicket]
    let selectedTicket: FlightTicket?
    let kpiLabel: String
    let replayTitle: String
    let canReplay: Bool
    var reportTitle: String = "Report"
    var canReport: Bool = false
    let onClearSelection: () -> Void
    let onExpand: () -> Void
    let onReplay: () -> Void
    var onReport: (() -> Void)? = nil

    @State private var cameraToken = 0

    private let brass = Color(hex: "#C9A227")

    var body: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)
            ZStack {
                FlightGlobeMapView(
                    routes: routes,
                    tickets: tickets,
                    selectedTicketId: selectedTicket?.id,
                    interactionMode: .preview,
                    cameraToken: cameraToken,
                    replayProgress: nil
                )
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                        .stroke(brass.opacity(0.45), lineWidth: 1)
                )
                // Absorb pans so the parent ScrollView stays smooth; taps clear selection.
                .overlay {
                    Color.clear
                        .contentShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                        .onTapGesture { onClearSelection() }
                }

                VStack {
                    HStack(alignment: .top, spacing: 8) {
                        replayButton
                        reportButton
                        Spacer()
                        expandButton
                    }
                    .padding(10)

                    Spacer()

                    Text(kpiLabel)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 9)
                        .background(Color.black.opacity(0.42), in: Capsule())
                        .overlay(
                            Capsule()
                                .stroke(Color.white.opacity(0.14), lineWidth: 1)
                        )
                        // Sit above Apple Maps Legal attribution inside the clipped card.
                        .padding(.bottom, 22)
                        .allowsHitTesting(false)
                }
            }
            .frame(width: size, height: size)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .aspectRatio(1, contentMode: .fit)
        .onChange(of: selectedTicket?.id) { _, _ in
            cameraToken += 1
        }
        .onChange(of: routesSignature) { _, _ in
            cameraToken += 1
        }
    }

    private var routesSignature: String {
        routes.map { "\($0.originIata)-\($0.destinationIata)" }.joined(separator: "|")
    }

    private var replayButton: some View {
        Button(action: onReplay) {
            HStack(spacing: 6) {
                Image(systemName: "play.fill")
                    .font(.system(size: 11, weight: .bold))
                Text(replayTitle)
                    .font(.system(size: 13, weight: .semibold))
            }
            .foregroundStyle(.white)
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(brass.opacity(canReplay ? 1 : 0.35), in: Capsule())
        }
        .buttonStyle(.plain)
        .disabled(!canReplay)
        .opacity(canReplay ? 1 : 0)
        .accessibilityLabel(replayTitle)
    }

    @ViewBuilder
    private var reportButton: some View {
        if let onReport, canReport {
            Button(action: onReport) {
                HStack(spacing: 6) {
                    Image(systemName: "doc.text.fill")
                        .font(.system(size: 11, weight: .bold))
                    Text(reportTitle)
                        .font(.system(size: 13, weight: .semibold))
                }
                .foregroundStyle(.white)
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(Color.black.opacity(0.42), in: Capsule())
                .overlay(
                    Capsule()
                        .stroke(brass.opacity(0.65), lineWidth: 1)
                )
            }
            .buttonStyle(.plain)
            .accessibilityLabel(reportTitle)
        }
    }

    private var expandButton: some View {
        Button(action: onExpand) {
            Image(systemName: "arrow.up.left.and.arrow.down.right")
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(.white.opacity(0.92))
                .frame(width: 34, height: 34)
                .background(Color.black.opacity(0.36), in: RoundedRectangle(cornerRadius: 8, style: .continuous))
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Expand globe")
    }
}

/// Full-screen interactive MapKit globe (expand from the inline card).
struct FlightGlobeExpandSheet: View {
    let routes: [FlightRoutePair]
    let tickets: [FlightTicket]
    let selectedTicket: FlightTicket?
    let kpiLabel: String
    let replayTitle: String
    let canReplay: Bool
    let onReplay: () -> Void
    let onDismiss: () -> Void

    @State private var cameraToken = 0
    @State private var localSelectedId: String?

    private let spaceBlack = Color(hex: "#050814")

    var body: some View {
        ZStack {
            spaceBlack.ignoresSafeArea()

            FlightGlobeMapView(
                routes: routes,
                tickets: tickets,
                selectedTicketId: localSelectedId ?? selectedTicket?.id,
                interactionMode: .interactive,
                cameraToken: cameraToken,
                replayProgress: nil,
                fadeInWhenReady: true
            )
            .ignoresSafeArea()
            .background(spaceBlack)

            VStack {
                HStack {
                    if canReplay {
                        Button(action: onReplay) {
                            HStack(spacing: 6) {
                                Image(systemName: "play.fill")
                                    .font(.system(size: 11, weight: .bold))
                                Text(replayTitle)
                                    .font(.system(size: 13, weight: .semibold))
                            }
                            .foregroundStyle(.white)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(Color(hex: "#C9A227"), in: Capsule())
                        }
                        .buttonStyle(.plain)
                    }
                    Spacer()
                    Button(action: onDismiss) {
                        Image(systemName: "xmark")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(.white)
                            .frame(width: 34, height: 34)
                            .background(Color.black.opacity(0.45), in: Circle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Close")
                }
                .padding(.horizontal, 16)
                .padding(.top, 12)

                Spacer()

                VStack(spacing: 10) {
                    if let ticket = tickets.first(where: { $0.id == (localSelectedId ?? selectedTicket?.id) }) {
                        let airlineLine = FlightDisplayText.airlineFlightLine(
                            airlineName: ticket.airlineName,
                            airlineCode: ticket.airlineCode,
                            flightNumber: ticket.flightNumber
                        )
                        let routeLine = FlightDisplayText.joined(
                            airlineLine ?? "",
                            "\(ticket.originIata) → \(ticket.destinationIata)"
                        )
                        Text(routeLine)
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(Color.black.opacity(0.45), in: Capsule())
                            .overlay(Capsule().stroke(Color.white.opacity(0.14), lineWidth: 1))
                    }

                    Text(kpiLabel)
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .background(Color.black.opacity(0.45), in: Capsule())
                        .overlay(Capsule().stroke(Color.white.opacity(0.14), lineWidth: 1))
                }
                .padding(.bottom, 36)
            }
        }
        .background(spaceBlack.ignoresSafeArea())
        .onAppear {
            // Seed selection only — makeUIView already frames non-animated; do not bump
            // cameraToken here (that re-triggered an animated zoom while tiles streamed).
            localSelectedId = selectedTicket?.id
        }
    }
}
