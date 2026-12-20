import SwiftUI
import Shared

/// V1 · Tactile Thermal Tear-Off Stub boarding pass design.
/// Adapts between vertical (iPhone) and horizontal (iPad) layouts.
struct ThermalBoardingPassView: View {
    let ticket: FlightTicket
    let stamp: PassportStamp?
    let livery: AirlineLiveryPalette
    let originCity: String
    let destinationCity: String

    @Environment(\.horizontalSizeClass) private var horizontalSizeClass
    @State private var stubDetached = false

    private var isWide: Bool {
        horizontalSizeClass == .regular
    }

    private var primaryColor: Color { Color(hex: livery.primaryHex) }
    private var secondaryColor: Color { Color(hex: livery.secondaryHex) }
    private var textColor: Color { Color(hex: livery.textHex) }

    var body: some View {
        if isWide {
            horizontalLayout
        } else {
            verticalLayout
        }
    }

    // MARK: - Vertical Layout (iPhone)

    private var verticalLayout: some View {
        VStack(spacing: 0) {
            // Main boarding pass
            mainPass

            // Perforation line with notches
            perforationLine

            // Tear-off stub
            stubSection
                .offset(y: stubDetached ? 20 : 0)
                .opacity(stubDetached ? 0.7 : 1)
        }
        .background(thermalPaperColor)
        .clipShape(BoardingPassShape(isHorizontal: false, stubDetached: stubDetached))
        .shadow(color: .black.opacity(0.15), radius: 4, y: 2)
        .onTapGesture {
            withAnimation(.spring(response: 0.3)) {
                stubDetached.toggle()
            }
        }
    }

    // MARK: - Horizontal Layout (iPad)

    private var horizontalLayout: some View {
        HStack(spacing: 0) {
            // Main boarding pass (left)
            mainPassWide
                .frame(maxWidth: .infinity)

            // Vertical perforation with notches
            verticalPerforationLine

            // Tear-off stub (right)
            stubSectionWide
                .frame(width: 140)
                .offset(x: stubDetached ? 20 : 0)
                .opacity(stubDetached ? 0.7 : 1)
        }
        .frame(height: 200)
        .background(thermalPaperColor)
        .clipShape(BoardingPassShape(isHorizontal: true, stubDetached: stubDetached))
        .shadow(color: .black.opacity(0.15), radius: 4, y: 2)
        .onTapGesture {
            withAnimation(.spring(response: 0.3)) {
                stubDetached.toggle()
            }
        }
    }

    // MARK: - Main Pass Content

    private var mainPass: some View {
        VStack(spacing: 0) {
            // Airline header bar
            airlineHeader

            // Route section
            routeSection

            // Metadata columns
            metadataSection

            // Passenger info
            passengerSection
        }
    }

    private var mainPassWide: some View {
        VStack(spacing: 0) {
            airlineHeader

            HStack(spacing: 16) {
                VStack(alignment: .leading, spacing: 8) {
                    routeSectionCompact
                    passengerSectionCompact
                }

                Spacer()

                metadataSectionCompact
            }
            .padding(16)
        }
    }

    // MARK: - Airline Header

    private var airlineHeader: some View {
        HStack {
            Text(ticket.airlineName.isEmpty ? "Boarding Pass" : ticket.airlineName)
                .font(.headline.weight(.semibold))
                .foregroundStyle(textColor)

            Spacer()

            if !ticket.flightNumber.isEmpty {
                Text(ticket.flightNumber)
                    .font(.body.monospaced().weight(.medium))
                    .foregroundStyle(textColor)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(
            ZStack {
                primaryColor

                // Optional stripe accent
                if livery.hasStripe, !livery.stripeColors.isEmpty {
                    HStack(spacing: 0) {
                        Spacer()
                        ForEach(livery.stripeColors.indices, id: \.self) { index in
                            Rectangle()
                                .fill(Color(hex: livery.stripeColors[index]))
                                .frame(width: 4)
                        }
                    }
                }
            }
        )
    }

    // MARK: - Route Section

    private var routeSection: some View {
        HStack(alignment: .center, spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text(ticket.originIata)
                    .font(.system(size: 32, weight: .bold, design: .monospaced))
                Text(originCityName)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            VStack(spacing: 4) {
                Image(systemName: "airplane")
                    .font(.title3)
                Rectangle()
                    .frame(width: 40, height: 1)
            }
            .foregroundStyle(primaryColor)

            VStack(alignment: .trailing, spacing: 2) {
                Text(ticket.destinationIata)
                    .font(.system(size: 32, weight: .bold, design: .monospaced))
                Text(destinationCityName)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()

            VStack(alignment: .trailing, spacing: 4) {
                Text(ticket.flightDateIso)
                    .font(.subheadline.weight(.medium))
                if let cabin = ticket.cabinClass {
                    Text(cabinClassName(cabin))
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
        }
        .padding(16)
    }

    private var routeSectionCompact: some View {
        HStack(spacing: 8) {
            Text(ticket.originIata)
                .font(.system(size: 28, weight: .bold, design: .monospaced))

            Image(systemName: "airplane")
                .foregroundStyle(primaryColor)

            Text(ticket.destinationIata)
                .font(.system(size: 28, weight: .bold, design: .monospaced))
        }
    }

    // MARK: - Metadata Section

    private var metadataSection: some View {
        HStack(spacing: 0) {
            metadataColumn(label: "BOARD", value: "NOW")
            metadataColumn(label: "GATE", value: ticket.gate ?? "—")
            metadataColumn(label: "SEAT", value: ticket.seat ?? "—")
            metadataColumn(label: "SEQ", value: "001")
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(Color.black.opacity(0.03))
    }

    private var metadataSectionCompact: some View {
        VStack(alignment: .trailing, spacing: 8) {
            HStack(spacing: 16) {
                metadataColumnCompact(label: "GATE", value: ticket.gate ?? "—")
                metadataColumnCompact(label: "SEAT", value: ticket.seat ?? "—")
            }
            Text(ticket.flightDateIso)
                .font(.caption.monospaced())
                .foregroundStyle(.secondary)
        }
    }

    private func metadataColumn(label: String, value: String) -> some View {
        VStack(spacing: 2) {
            Text(label)
                .font(.system(size: 9, weight: .medium))
                .foregroundStyle(.secondary)
            Text(value)
                .font(.system(size: 16, weight: .bold, design: .monospaced))
        }
        .frame(maxWidth: .infinity)
    }

    private func metadataColumnCompact(label: String, value: String) -> some View {
        VStack(alignment: .trailing, spacing: 2) {
            Text(label)
                .font(.system(size: 8, weight: .medium))
                .foregroundStyle(.secondary)
            Text(value)
                .font(.system(size: 14, weight: .bold, design: .monospaced))
        }
    }

    // MARK: - Passenger Section

    private var passengerSection: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text("PASSENGER")
                    .font(.system(size: 9, weight: .medium))
                    .foregroundStyle(.secondary)
                Text(ticket.passengerName ?? "PASSENGER")
                    .font(.subheadline.weight(.medium))
            }

            Spacer()

            if let pnr = ticket.pnr {
                VStack(alignment: .trailing, spacing: 2) {
                    Text("PNR")
                        .font(.system(size: 9, weight: .medium))
                        .foregroundStyle(.secondary)
                    Text(pnr)
                        .font(.subheadline.monospaced().weight(.medium))
                }
            }
        }
        .padding(16)
    }

    private var passengerSectionCompact: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(ticket.passengerName ?? "PASSENGER")
                .font(.subheadline.weight(.medium))
            if let pnr = ticket.pnr {
                Text("PNR: \(pnr)")
                    .font(.caption.monospaced())
                    .foregroundStyle(.secondary)
            }
        }
    }

    // MARK: - Perforation Line

    private var perforationLine: some View {
        HStack(spacing: 0) {
            // Left semicircle notch
            Circle()
                .fill(Color(UIColor.systemBackground))
                .frame(width: 20, height: 20)
                .offset(x: -10)

            // Dashed perforation
            Path { path in
                path.move(to: CGPoint(x: 0, y: 10))
                path.addLine(to: CGPoint(x: 1000, y: 10))
            }
            .stroke(style: StrokeStyle(lineWidth: 1, dash: [6, 4]))
            .foregroundStyle(Color.gray.opacity(0.4))
            .frame(height: 20)

            // Right semicircle notch
            Circle()
                .fill(Color(UIColor.systemBackground))
                .frame(width: 20, height: 20)
                .offset(x: 10)
        }
        .frame(height: 20)
    }

    private var verticalPerforationLine: some View {
        VStack(spacing: 0) {
            // Top semicircle notch
            Circle()
                .fill(Color(UIColor.systemBackground))
                .frame(width: 20, height: 20)
                .offset(y: -10)

            // Dashed perforation
            Path { path in
                path.move(to: CGPoint(x: 10, y: 0))
                path.addLine(to: CGPoint(x: 10, y: 1000))
            }
            .stroke(style: StrokeStyle(lineWidth: 1, dash: [6, 4]))
            .foregroundStyle(Color.gray.opacity(0.4))
            .frame(width: 20)

            // Bottom semicircle notch
            Circle()
                .fill(Color(UIColor.systemBackground))
                .frame(width: 20, height: 20)
                .offset(y: 10)
        }
        .frame(width: 20)
    }

    // MARK: - Stub Section

    private var stubSection: some View {
        VStack(spacing: 8) {
            // PDF417 barcode placeholder
            BarcodeView()
                .frame(height: 50)
                .padding(.horizontal, 24)

            // Stub summary
            HStack {
                if !ticket.airlineCode.isEmpty || !ticket.flightNumber.isEmpty {
                    Text(flightLabel)
                        .font(.system(size: 11, weight: .medium, design: .monospaced))
                    Text("•")
                }
                Text(ticket.seat ?? "—")
                    .font(.system(size: 11, weight: .medium, design: .monospaced))
                Text("•")
                Text("GATE \(ticket.gate ?? "—")")
                    .font(.system(size: 11, weight: .medium, design: .monospaced))
            }
            .foregroundStyle(.secondary)
        }
        .padding(.vertical, 12)
    }

    private var stubSectionWide: some View {
        VStack(spacing: 8) {
            // Rotated barcode for vertical stub
            BarcodeView()
                .frame(width: 100, height: 40)
                .rotationEffect(.degrees(90))

            VStack(spacing: 4) {
                if !ticket.airlineCode.isEmpty || !ticket.flightNumber.isEmpty {
                    Text(flightLabel)
                        .font(.system(size: 10, weight: .medium, design: .monospaced))
                }
                Text(ticket.seat ?? "—")
                    .font(.system(size: 12, weight: .bold, design: .monospaced))
                Text("GATE \(ticket.gate ?? "—")")
                    .font(.system(size: 10, weight: .medium, design: .monospaced))
            }
            .foregroundStyle(.secondary)
        }
        .padding(12)
    }

    private var flightLabel: String {
        let code = ticket.airlineCode
        let number = ticket.flightNumber
        if code.isEmpty && number.isEmpty { return "" }
        if code.isEmpty { return number }
        if number.isEmpty { return code }
        return "\(code) \(number)"
    }

    // MARK: - Helpers

    private var thermalPaperColor: Color {
        Color(red: 1.0, green: 0.98, blue: 0.96)
    }

    private var originCityName: String {
        originCity.isEmpty ? ticket.originIata : originCity
    }

    private var destinationCityName: String {
        destinationCity.isEmpty ? ticket.destinationIata : destinationCity
    }

    private func cabinClassName(_ code: String) -> String {
        switch code.uppercased() {
        case "F": return "First"
        case "J", "C": return "Business"
        case "W": return "Premium Economy"
        case "Y": return "Economy"
        default: return code
        }
    }
}

// MARK: - Barcode View

private struct BarcodeView: View {
    var body: some View {
        GeometryReader { geo in
            let bars = generateBars(totalWidth: geo.size.width)
            HStack(spacing: 0) {
                ForEach(bars.indices, id: \.self) { i in
                    Rectangle()
                        .fill(bars[i].isBar ? Color.black : Color.white)
                        .frame(width: bars[i].width)
                }
            }
            .frame(maxWidth: .infinity)
        }
    }

    private struct Bar {
        let isBar: Bool
        let width: CGFloat
    }

    private func generateBars(totalWidth: CGFloat) -> [Bar] {
        let pattern: [Int] = [2, 1, 1, 3, 2, 1, 2, 1, 3, 1, 2, 1, 1, 2, 3, 1, 2, 1, 2, 1]
        let totalUnits = pattern.reduce(0, +)
        let unitWidth = totalWidth / CGFloat(totalUnits)

        var bars: [Bar] = []
        for (index, units) in pattern.enumerated() {
            bars.append(Bar(isBar: index % 2 == 0, width: CGFloat(units) * unitWidth))
        }
        return bars
    }
}

// MARK: - Boarding Pass Shape

private struct BoardingPassShape: Shape {
    let isHorizontal: Bool
    let stubDetached: Bool

    func path(in rect: CGRect) -> Path {
        var path = Path()

        let cornerRadius: CGFloat = 12

        if isHorizontal {
            // Horizontal layout with right stub
            path.addRoundedRect(in: rect, cornerSize: CGSize(width: cornerRadius, height: cornerRadius))
        } else {
            // Vertical layout with bottom stub
            path.addRoundedRect(in: rect, cornerSize: CGSize(width: cornerRadius, height: cornerRadius))
        }

        return path
    }
}
