import SwiftUI
import Shared

/// Style B · Illustrated Collector stamp rendering with country-specific designs.
struct IllustratedStampBadge: View {
    let stamp: PassportStamp

    @EnvironmentObject private var store: StampbookStore

    private var style: ResolvedStampStyle {
        store.resolveStampStyle(stamp: stamp)
    }

    private var template: CountryStampTemplate {
        style.template
    }

    private var primaryInk: Color { Color(hex: template.primaryInkHex) }
    private var secondaryInk: Color { Color(hex: template.secondaryInkHex) }


    var body: some View {
        stampShape
            .frame(minHeight: 100, maxHeight: 130)
            .rotationEffect(.degrees(stamp.rotationDeg))
    }

    @ViewBuilder
    private var stampShape: some View {
        switch template.shape {
        case .oval:
            ovalStamp
        case .roundedRect:
            roundedRectStamp
        case .square:
            squareStamp
        case .hexagon:
            hexagonStamp
        case .octagon:
            octagonStamp
        case .schengenRect:
            schengenStamp
        }
    }

    // MARK: - Oval Stamp (Singapore, USA, Australia, Canada)

    private var ovalStamp: some View {
        ZStack {
            // Outer oval border
            Ellipse()
                .strokeBorder(primaryInk, lineWidth: 2.5)

            // Inner content
            VStack(spacing: 2) {
                // Header text
                Text(template.headerText)
                    .font(.system(size: 7, weight: .bold))
                    .foregroundStyle(primaryInk)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .minimumScaleFactor(0.7)

                // Landmark icon
                landmarkIcon
                    .frame(width: 24, height: 24)

                // Airport and date
                Text(stamp.airportIata)
                    .font(.system(size: 11, weight: .bold, design: .monospaced))
                    .foregroundStyle(primaryInk)

                Text(style.formattedDate)
                    .font(.system(size: 9, weight: .medium, design: .monospaced))
                    .foregroundStyle(primaryInk)
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)

                if template.showAirplaneIcon {
                    Image(systemName: "airplane")
                        .font(.system(size: 8))
                        .foregroundStyle(primaryInk)
                }
            }
            .padding(8)
        }
    }

    // MARK: - Rounded Rectangle Stamp (Vietnam, Korea, UK, Indonesia)

    private var roundedRectStamp: some View {
        ZStack {
            // Border with corner radius based on entry/exit
            RoundedRectangle(cornerRadius: template.entryRounded ? 10 : 4)
                .strokeBorder(primaryInk, lineWidth: 2.5)

            VStack(spacing: 3) {
                // Header
                Text(template.headerText)
                    .font(.system(size: 7, weight: .bold))
                    .foregroundStyle(primaryInk)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .minimumScaleFactor(0.7)

                // Landmark
                landmarkIcon
                    .frame(width: 22, height: 22)

                // Location and date
                HStack(spacing: 4) {
                    Text(stamp.airportIata)
                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                    Text("•")
                        .font(.system(size: 8))
                    Text(style.formattedDate)
                        .font(.system(size: 9, design: .monospaced))
                        .lineLimit(1)
                        .minimumScaleFactor(0.75)
                }
                .foregroundStyle(primaryInk)

                // Authority text
                if let authority = template.authorityText {
                    Text(authority)
                        .font(.system(size: 6, weight: .medium))
                        .foregroundStyle(secondaryInk)
                }
            }
            .padding(8)
        }
    }

    // MARK: - Square Stamp (Japan)

    private var squareStamp: some View {
        ZStack {
            // Square border
            RoundedRectangle(cornerRadius: 4)
                .strokeBorder(primaryInk, lineWidth: 2.5)

            VStack(spacing: 2) {
                // Header
                Text(template.headerText)
                    .font(.system(size: 6.5, weight: .bold))
                    .foregroundStyle(primaryInk)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .minimumScaleFactor(0.6)

                // Landmark with QR corner
                HStack {
                    landmarkIcon
                        .frame(width: 28, height: 28)

                    if template.showMiniQr {
                        // Mini QR placeholder
                        VStack(spacing: 1) {
                            ForEach(0..<4, id: \.self) { row in
                                HStack(spacing: 1) {
                                    ForEach(0..<4, id: \.self) { col in
                                        Rectangle()
                                            .fill((row + col) % 2 == 0 ? primaryInk : Color.clear)
                                            .frame(width: 3, height: 3)
                                    }
                                }
                            }
                        }
                    }
                }

                // Airport and date
                Text(stamp.airportIata)
                    .font(.system(size: 11, weight: .bold, design: .monospaced))
                    .foregroundStyle(primaryInk)

                Text(style.formattedDate)
                    .font(.system(size: 8, design: .monospaced))
                    .foregroundStyle(primaryInk)
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)

                // Additional text
                if let additional = template.additionalText {
                    Text(additional)
                        .font(.system(size: 5.5, weight: .medium))
                        .foregroundStyle(secondaryInk)
                }
            }
            .padding(6)
        }
    }

    // MARK: - Hexagon/Octagon Stamp (Thailand)

    private var hexagonStamp: some View {
        octagonStamp // Use same rendering
    }

    private var octagonStamp: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)

            ZStack {
                // Octagon shape
                OctagonShape()
                    .strokeBorder(primaryInk, lineWidth: 2.5)

                VStack(spacing: 2) {
                    Text(template.headerText)
                        .font(.system(size: 6, weight: .bold))
                        .foregroundStyle(primaryInk)
                        .multilineTextAlignment(.center)
                        .lineLimit(2)

                    landmarkIcon
                        .frame(width: 20, height: 20)

                    Text(stamp.airportIata)
                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                        .foregroundStyle(primaryInk)

                    Text(style.formattedDate)
                        .font(.system(size: 8, design: .monospaced))
                        .foregroundStyle(primaryInk)
                        .lineLimit(1)
                        .minimumScaleFactor(0.75)

                    if let authority = template.authorityText {
                        Text(authority)
                            .font(.system(size: 5.5, weight: .medium))
                            .foregroundStyle(secondaryInk)
                    }
                }
                .padding(size * 0.1)
            }
        }
    }

    // MARK: - Schengen Stamp (EU countries)

    private var schengenStamp: some View {
        ZStack {
            // Rounded rectangle for Schengen
            RoundedRectangle(cornerRadius: template.entryRounded ? 8 : 2)
                .strokeBorder(primaryInk, lineWidth: 2)

            VStack(spacing: 2) {
                // EU 12-star ring with country code
                if template.showEuStars {
                    EUStarsRing(countryCode: stamp.countryCode, inkColor: primaryInk)
                }

                // Landmark
                landmarkIcon
                    .frame(width: 18, height: 18)

                // Airport and date
                HStack(spacing: 4) {
                    Text(stamp.airportIata)
                        .font(.system(size: 9, weight: .bold, design: .monospaced))

                    if template.showAirplaneIcon {
                        Image(systemName: stamp.stampType == .arrival ? "airplane.arrival" : "airplane.departure")
                            .font(.system(size: 7))
                    }

                    Text(style.formattedDate)
                        .font(.system(size: 8, design: .monospaced))
                        .lineLimit(1)
                        .minimumScaleFactor(0.75)
                }
                .foregroundStyle(primaryInk)
            }
            .padding(6)
        }
    }

    // MARK: - Landmark Icons

    @ViewBuilder
    private var landmarkIcon: some View {
        switch template.landmarkIcon {
        case .mtFujiSakura:
            MtFujiIcon(color: primaryInk)
        case .jewelChangi:
            JewelChangiIcon(color: primaryInk)
        case .lotusLandmark:
            LotusIcon(color: primaryInk)
        case .watArun:
            WatArunIcon(color: primaryInk)
        case .taegeukSeoulTower:
            SeoulTowerIcon(color: primaryInk)
        case .goldenGateLiberty:
            LibertyIcon(color: primaryInk)
        case .crownBigBen:
            BigBenIcon(color: primaryInk)
        case .eiffelTower:
            EiffelTowerIcon(color: primaryInk)
        case .brandenburgGate:
            BrandenburgIcon(color: primaryInk)
        case .colosseum:
            ColosseumIcon(color: primaryInk)
        case .sagradaFamilia:
            SagradaIcon(color: primaryInk)
        case .windmill:
            WindmillIcon(color: primaryInk)
        case .petronasTowers:
            PetronasIcon(color: primaryInk)
        case .baliGateGaruda:
            BaliGateIcon(color: primaryInk)
        case .taipei101:
            Taipei101Icon(color: primaryInk)
        case .sydneyOperaHouse:
            SydneyOperaIcon(color: primaryInk)
        case .matterhornSwissCross:
            MatterhornIcon(color: primaryInk)
        case .mapleLeaf:
            MapleLeafIcon(color: primaryInk)
        case .burjKhalifa:
            BurjKhalifaIcon(color: primaryInk)
        case .airplane:
            AirplaneIcon(color: primaryInk)
        case .globe:
            GlobeIcon(color: primaryInk)
        default:
            GlobeIcon(color: primaryInk)
        }
    }
}

// MARK: - Octagon Shape

private struct OctagonShape: InsettableShape {
    var insetAmount: CGFloat = 0

    func path(in rect: CGRect) -> Path {
        let insetRect = rect.insetBy(dx: insetAmount, dy: insetAmount)
        let cornerInset = insetRect.width * 0.15
        return Path { path in
            path.move(to: CGPoint(x: insetRect.minX + cornerInset, y: insetRect.minY))
            path.addLine(to: CGPoint(x: insetRect.maxX - cornerInset, y: insetRect.minY))
            path.addLine(to: CGPoint(x: insetRect.maxX, y: insetRect.minY + cornerInset))
            path.addLine(to: CGPoint(x: insetRect.maxX, y: insetRect.maxY - cornerInset))
            path.addLine(to: CGPoint(x: insetRect.maxX - cornerInset, y: insetRect.maxY))
            path.addLine(to: CGPoint(x: insetRect.minX + cornerInset, y: insetRect.maxY))
            path.addLine(to: CGPoint(x: insetRect.minX, y: insetRect.maxY - cornerInset))
            path.addLine(to: CGPoint(x: insetRect.minX, y: insetRect.minY + cornerInset))
            path.closeSubpath()
        }
    }

    func inset(by amount: CGFloat) -> some InsettableShape {
        var shape = self
        shape.insetAmount += amount
        return shape
    }
}

// MARK: - Landmark Icon Views

private struct MtFujiIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "mountain.2.fill")
            .foregroundStyle(color)
    }
}

private struct JewelChangiIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.2.fill")
            .foregroundStyle(color)
    }
}

private struct LotusIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "leaf.fill")
            .foregroundStyle(color)
    }
}

private struct WatArunIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.columns.fill")
            .foregroundStyle(color)
    }
}

private struct SeoulTowerIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "antenna.radiowaves.left.and.right")
            .foregroundStyle(color)
    }
}

private struct LibertyIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "figure.stand")
            .foregroundStyle(color)
    }
}

private struct BigBenIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.fill")
            .foregroundStyle(color)
    }
}

private struct EiffelTowerIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "antenna.radiowaves.left.and.right.slash")
            .foregroundStyle(color)
    }
}

private struct BrandenburgIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.columns.fill")
            .foregroundStyle(color)
    }
}

private struct ColosseumIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.columns.circle.fill")
            .foregroundStyle(color)
    }
}

private struct SagradaIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.2.crop.circle.fill")
            .foregroundStyle(color)
    }
}

private struct WindmillIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "wind")
            .foregroundStyle(color)
    }
}

private struct PetronasIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.2.fill")
            .foregroundStyle(color)
    }
}

private struct BaliGateIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "door.garage.closed")
            .foregroundStyle(color)
    }
}

private struct Taipei101Icon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.fill")
            .foregroundStyle(color)
    }
}

private struct SydneyOperaIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "music.note.house.fill")
            .foregroundStyle(color)
    }
}

private struct MatterhornIcon: View {
    let color: Color
    var body: some View {
        ZStack {
            Image(systemName: "mountain.2.fill")
            Image(systemName: "plus")
                .font(.system(size: 6, weight: .bold))
                .offset(y: 4)
        }
        .foregroundStyle(color)
    }
}

private struct MapleLeafIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "leaf.fill")
            .foregroundStyle(color)
    }
}

private struct BurjKhalifaIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "building.fill")
            .foregroundStyle(color)
    }
}

private struct AirplaneIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "airplane")
            .foregroundStyle(color)
    }
}

private struct GlobeIcon: View {
    let color: Color
    var body: some View {
        Image(systemName: "globe")
            .foregroundStyle(color)
    }
}

// MARK: - EU Stars Ring

private struct EUStarsRing: View {
    let countryCode: String
    let inkColor: Color

    var body: some View {
        ZStack {
            ForEach(0..<12, id: \.self) { i in
                Image(systemName: "star.fill")
                    .font(.system(size: 4))
                    .foregroundStyle(inkColor)
                    .offset(starOffset(index: i))
            }

            Text(countryCode)
                .font(.system(size: 10, weight: .bold))
                .foregroundStyle(inkColor)
        }
        .frame(width: 36, height: 36)
    }

    private func starOffset(index: Int) -> CGSize {
        let radius: CGFloat = 14
        let angle: CGFloat = CGFloat(index) * .pi / 6 - .pi / 2
        let x: CGFloat = cos(angle) * radius
        let y: CGFloat = sin(angle) * radius
        return CGSize(width: x, height: y)
    }
}
