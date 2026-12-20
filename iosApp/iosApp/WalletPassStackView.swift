import SwiftUI
import Shared

/// Overlapping Apple-Wallet-style boarding-pass deck with expand-in-place.
struct WalletPassStackView: View {
    let tickets: [FlightTicket]
    let selectedTicketId: String?
    let stampBadge: (FlightTicket) -> String
    let distanceLabel: (FlightTicket) -> String
    let livery: (FlightTicket) -> AirlineLiveryPalette
    let originCity: (FlightTicket) -> String
    let destinationCity: (FlightTicket) -> String
    let onSelect: (FlightTicket) -> Void

    var body: some View {
        LazyVStack(spacing: 12) {
            ForEach(tickets, id: \.id) { ticket in
                let expanded = selectedTicketId == ticket.id
                WalletPassCard(
                    ticket: ticket,
                    expanded: expanded,
                    badge: stampBadge(ticket),
                    distanceLabel: distanceLabel(ticket),
                    livery: livery(ticket),
                    originCity: originCity(ticket),
                    destinationCity: destinationCity(ticket),
                    onTap: { onSelect(ticket) }
                )
                .zIndex(expanded ? 10 : 0)
            }
        }
    }
}

private struct WalletPassCard: View {
    let ticket: FlightTicket
    let expanded: Bool
    let badge: String
    let distanceLabel: String
    let livery: AirlineLiveryPalette
    let originCity: String
    let destinationCity: String
    let onTap: () -> Void

    private var primary: Color { Color(hex: livery.primaryHex) }
    private var textOnHeader: Color { Color(hex: livery.textHex) }
    private var stamped: Bool { !badge.lowercased().contains("not stamped") }

    var body: some View {
        VStack(spacing: 0) {
            header
            collapsedRoute
            if expanded {
                expandedBody
                    .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .background(Color(hex: "#FFFBF4"))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(Color(hex: "#E6DEC8"), lineWidth: 1)
        )
        .shadow(color: .black.opacity(expanded ? 0.16 : 0.08), radius: expanded ? 10 : 4, y: expanded ? 4 : 2)
        .offset(y: expanded ? -4 : 0)
        .onTapGesture {
            withAnimation(.spring(response: 0.35, dampingFraction: 0.86)) {
                onTap()
            }
        }
    }

    private var header: some View {
        HStack {
            Text(ticket.airlineName.isEmpty ? ticket.airlineCode : ticket.airlineName)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(textOnHeader)
                .lineLimit(1)
            Spacer()
            Text(ticket.flightNumber)
                .font(.system(size: 13, weight: .medium, design: .monospaced))
                .foregroundStyle(textOnHeader.opacity(0.92))
            Text("·")
                .foregroundStyle(textOnHeader.opacity(0.55))
            Text(ticket.flightDateIso)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(textOnHeader.opacity(0.92))
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(
            ZStack {
                primary
                if livery.hasStripe, !livery.stripeColors.isEmpty {
                    HStack(spacing: 0) {
                        Spacer()
                        ForEach(Array(livery.stripeColors.enumerated()), id: \.offset) { _, hex in
                            Rectangle()
                                .fill(Color(hex: hex))
                                .frame(width: 4)
                        }
                    }
                }
            }
        )
    }

    private var collapsedRoute: some View {
        HStack(alignment: .center) {
            Text("\(ticket.originIata) ✈ \(ticket.destinationIata)")
                .font(.system(size: 18, weight: .bold, design: .monospaced))
                .foregroundStyle(Color(hex: "#1F2A44"))
            Spacer()
            Text(badge)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(stamped ? Color(hex: "#3D6B4F") : Color(hex: "#8A8274"))
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(
                    (stamped ? Color(hex: "#E7F2E8") : Color(hex: "#F0EBE0"))
                        .clipShape(Capsule())
                )
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
    }

    private var expandedBody: some View {
        VStack(spacing: 0) {
            perforation
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    cityBlock(code: ticket.originIata, city: originCity, align: .leading)
                    Spacer()
                    Image(systemName: "airplane")
                        .foregroundStyle(primary)
                    Spacer()
                    cityBlock(code: ticket.destinationIata, city: destinationCity, align: .trailing)
                }

                HStack {
                    meta("DISTANCE", distanceLabel)
                    meta("SEAT", ticket.seat ?? "—")
                    meta("GATE", ticket.gate ?? "—")
                    meta("CABIN", cabinName(ticket.cabinClass))
                }

                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("PNR")
                            .font(.system(size: 9, weight: .medium))
                            .foregroundStyle(.secondary)
                        Text(ticket.pnr ?? "—")
                            .font(.system(size: 14, weight: .semibold, design: .monospaced))
                    }
                    Spacer()
                    Text(badge)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(stamped ? Color(hex: "#3D6B4F") : Color(hex: "#8A8274"))
                }

                barcodeStrip
            }
            .padding(14)
        }
    }

    private var perforation: some View {
        HStack(spacing: 0) {
            Circle()
                .fill(Color(hex: "#F5EFE4"))
                .frame(width: 18, height: 18)
                .offset(x: -9)
            Path { path in
                path.move(to: CGPoint(x: 0, y: 9))
                path.addLine(to: CGPoint(x: 1000, y: 9))
            }
            .stroke(style: StrokeStyle(lineWidth: 1, dash: [5, 4]))
            .foregroundStyle(Color(hex: "#D7C49A"))
            .frame(height: 18)
            Circle()
                .fill(Color(hex: "#F5EFE4"))
                .frame(width: 18, height: 18)
                .offset(x: 9)
        }
        .padding(.horizontal, 8)
    }

    private var barcodeStrip: some View {
        HStack(spacing: 2) {
            ForEach(0..<36, id: \.self) { i in
                Rectangle()
                    .fill(Color(hex: "#1F2A44").opacity(i % 3 == 0 ? 0.85 : 0.35))
                    .frame(width: CGFloat((i % 4) + 1), height: 34)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 6)
        .background(Color.black.opacity(0.03))
    }

    private func cityBlock(code: String, city: String, align: HorizontalAlignment) -> some View {
        VStack(alignment: align, spacing: 2) {
            Text(code)
                .font(.system(size: 26, weight: .bold, design: .monospaced))
            Text(city)
                .font(.caption)
                .foregroundStyle(.secondary)
        }
    }

    private func meta(_ label: String, _ value: String) -> some View {
        VStack(spacing: 2) {
            Text(label)
                .font(.system(size: 9, weight: .medium))
                .foregroundStyle(.secondary)
            Text(value)
                .font(.system(size: 13, weight: .bold, design: .monospaced))
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
        .frame(maxWidth: .infinity)
    }

    private func cabinName(_ code: String?) -> String {
        switch code?.uppercased() {
        case "F": return "First"
        case "J", "C": return "Business"
        case "W": return "Premium"
        case "Y", "M": return "Economy"
        case .some(let value) where !value.isEmpty: return value
        default: return "—"
        }
    }
}
