import SwiftUI
import Shared

/// Authentic embossed leather passport cover with gold foil text and national emblem.
/// No holder name on outside cover (real passports never show name on front).
struct AuthenticPassportCoverView: View {
    let nationality: NationalityEntry
    let variant: PassportCoverVariant
    let holderName: String

    private var palette: PassportCoverPalette {
        nationality.variants.first { $0.variant == variant }?.palette
            ?? nationality.variants.first?.palette
            ?? PassportCoverPalette(primaryLeather: "#1A2B4C", darkerEdge: "#0F1A2E", goldFoilInk: "#C9A227")
    }

    private var leatherColor: Color { Color(hex: palette.primaryLeather) }
    private var edgeColor: Color { Color(hex: palette.darkerEdge) }
    private var goldColor: Color { Color(hex: palette.goldFoilInk) }

    var body: some View {
        GeometryReader { geometry in
            let width = geometry.size.width
            let height = geometry.size.height

            ZStack {
                leatherBase(width: width, height: height)
                passportContent(width: width, height: height)
            }
        }
    }

    // MARK: - Leather Base

    private func leatherBase(width: CGFloat, height: CGFloat) -> some View {
        ZStack {
            RoundedRectangle(cornerRadius: 12)
                .fill(leatherColor)

            RoundedRectangle(cornerRadius: 12)
                .fill(leatherGrain)

            RoundedRectangle(cornerRadius: 12)
                .strokeBorder(edgeShadow, lineWidth: 4)

            spineStitch(width: width, height: height)
        }
    }

    private var leatherGrain: some ShapeStyle {
        LinearGradient(
            gradient: Gradient(colors: [
                Color.white.opacity(0.05),
                Color.black.opacity(0.08),
                Color.white.opacity(0.03),
                Color.black.opacity(0.1),
            ]),
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }

    private var edgeShadow: some ShapeStyle {
        LinearGradient(
            gradient: Gradient(colors: [edgeColor, edgeColor.opacity(0.5)]),
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }

    private func spineStitch(width: CGFloat, height: CGFloat) -> some View {
        Path { path in
            let x = width * 0.08
            path.move(to: CGPoint(x: x, y: height * 0.1))
            path.addLine(to: CGPoint(x: x, y: height * 0.9))
        }
        .stroke(edgeColor.opacity(0.6), style: StrokeStyle(lineWidth: 2, dash: [8, 4]))
    }

    // MARK: - Content

    @ViewBuilder
    private func passportContent(width: CGFloat, height: CGFloat) -> some View {
        switch nationality.iso2 {
        case "CH":
            swissPassportLayout(width: width, height: height)
        default:
            standardPassportLayout(width: width, height: height)
        }
    }

    // MARK: - Standard Layout

    private func standardPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.08)
            headerText(width: width)
            Spacer().frame(height: height * 0.06)
            emblemView(width: width, height: height)
            Spacer().frame(height: height * 0.06)
            passportLabel(width: width)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private func headerText(width: CGFloat) -> some View {
        Group {
            if let header = nationality.bilingualHeader {
                VStack(spacing: 4) {
                    Text(header.primaryLine)
                        .font(.system(size: width * 0.038, weight: .bold))
                        .tracking(1.5)
                        .foregroundStyle(goldColor)
                        .multilineTextAlignment(.center)
                        .lineLimit(3)
                        .minimumScaleFactor(0.6)

                    if !header.secondaryLine.isEmpty && header.secondaryLine != "PASSPORT" {
                        Text(header.secondaryLine)
                            .font(.system(size: width * 0.03, weight: .semibold))
                            .tracking(1)
                            .foregroundStyle(goldColor.opacity(0.85))
                            .multilineTextAlignment(.center)
                            .lineLimit(2)
                    }
                }
                .padding(.horizontal, 16)
            } else {
                Text(nationality.displayName.uppercased())
                    .font(.system(size: width * 0.045, weight: .bold))
                    .tracking(2)
                    .foregroundStyle(goldColor)
            }
        }
    }

    private func emblemView(width: CGFloat, height: CGFloat) -> some View {
        EmblemView(
            countryCode: nationality.iso2,
            goldColor: goldColor,
            size: min(width, height) * 0.35
        )
    }

    private func passportLabel(width: CGFloat) -> some View {
        Text("PASSPORT")
            .font(.system(size: width * 0.065, weight: .bold, design: .serif))
            .tracking(4)
            .foregroundStyle(goldColor)
    }

    private func biometricChip(width: CGFloat, height: CGFloat) -> some View {
        Group {
            if nationality.hasEPassportChip {
                HStack(spacing: 4) {
                    Image(systemName: "simcard.fill")
                        .font(.system(size: width * 0.04))
                }
                .foregroundStyle(goldColor.opacity(0.6))
                .padding(.bottom, height * 0.05)
            }
        }
    }

    // MARK: - Swiss Layout (Asymmetric)

    private func swissPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        ZStack {
            swissCrossBackground(width: width, height: height)

            VStack(alignment: .leading, spacing: 0) {
                Spacer().frame(height: height * 0.08)
                swissMultilingualTitle(width: width)
                Spacer()
                swissBiometricChip(width: width, height: height)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.leading, width * 0.08)
        }
    }

    private func swissCrossBackground(width: CGFloat, height: CGFloat) -> some View {
        HStack {
            Spacer()
            VStack {
                SwissCrossShape()
                    .fill(goldColor)
                    .frame(width: width * 0.35, height: width * 0.35)
                    .padding(.top, height * 0.12)
                    .padding(.trailing, width * 0.08)
                Spacer()
            }
        }
    }

    private func swissMultilingualTitle(width: CGFloat) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text("Schweizer Pass")
                .font(.system(size: width * 0.045, weight: .semibold))
            Text("Passeport suisse")
                .font(.system(size: width * 0.038, weight: .medium))
            Text("Passaporto svizzero")
                .font(.system(size: width * 0.038, weight: .medium))
            Text("Passaport svizzer")
                .font(.system(size: width * 0.035, weight: .regular))
        }
        .foregroundStyle(goldColor)
    }

    private func swissBiometricChip(width: CGFloat, height: CGFloat) -> some View {
        HStack(spacing: 4) {
            Image(systemName: "simcard.fill")
                .font(.system(size: width * 0.04))
        }
        .foregroundStyle(goldColor.opacity(0.6))
        .padding(.bottom, height * 0.05)
    }
}

// MARK: - Swiss Cross Shape

private struct SwissCrossShape: Shape {
    func path(in rect: CGRect) -> Path {
        let armWidth = rect.width * 0.3
        let armLength = rect.width

        return Path { path in
            let centerX = rect.midX
            let centerY = rect.midY
            let halfArm = armWidth / 2
            let halfLength = armLength / 2

            path.move(to: CGPoint(x: centerX - halfArm, y: centerY - halfLength))
            path.addLine(to: CGPoint(x: centerX + halfArm, y: centerY - halfLength))
            path.addLine(to: CGPoint(x: centerX + halfArm, y: centerY - halfArm))
            path.addLine(to: CGPoint(x: centerX + halfLength, y: centerY - halfArm))
            path.addLine(to: CGPoint(x: centerX + halfLength, y: centerY + halfArm))
            path.addLine(to: CGPoint(x: centerX + halfArm, y: centerY + halfArm))
            path.addLine(to: CGPoint(x: centerX + halfArm, y: centerY + halfLength))
            path.addLine(to: CGPoint(x: centerX - halfArm, y: centerY + halfLength))
            path.addLine(to: CGPoint(x: centerX - halfArm, y: centerY + halfArm))
            path.addLine(to: CGPoint(x: centerX - halfLength, y: centerY + halfArm))
            path.addLine(to: CGPoint(x: centerX - halfLength, y: centerY - halfArm))
            path.addLine(to: CGPoint(x: centerX - halfArm, y: centerY - halfArm))
            path.closeSubpath()
        }
    }
}

// MARK: - Emblem View

private struct EmblemView: View {
    let countryCode: String
    let goldColor: Color
    let size: CGFloat

    var body: some View {
        ZStack {
            Circle()
                .strokeBorder(goldColor, lineWidth: 2)
                .frame(width: size, height: size)

            emblemContent
                .frame(width: size * 0.7, height: size * 0.7)
        }
    }

    @ViewBuilder
    private var emblemContent: some View {
        switch countryCode {
        case "JP":
            ChrysanthemumSeal(color: goldColor)
        case "SG":
            SingaporeCrest(color: goldColor)
        case "VN":
            VietnamEmblem(color: goldColor)
        case "US":
            USEagle(color: goldColor)
        case "GB":
            UKCrest(color: goldColor)
        case "AU":
            AustraliaCrest(color: goldColor)
        case "CA":
            CanadaCrest(color: goldColor)
        case "KR":
            KoreaCrest(color: goldColor)
        case "FR":
            FranceCrest(color: goldColor)
        default:
            GenericCrest(color: goldColor)
        }
    }
}

// MARK: - Emblem Shapes

private struct ChrysanthemumSeal: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let center = CGPoint(x: geo.size.width / 2, y: geo.size.height / 2)
            let radius: CGFloat = min(geo.size.width, geo.size.height) / 2

            chrysanthemumPath(center: center, radius: radius)
                .fill(color)
        }
    }

    private func chrysanthemumPath(center: CGPoint, radius: CGFloat) -> Path {
        let outerRadius: CGFloat = radius
        let innerRadius: CGFloat = radius * 0.5

        return Path { path in
            for i in 0..<16 {
                let outerPoint = chrysanthemumPoint(center: center, radius: outerRadius, petalIndex: i, isInner: false)
                let innerPoint = chrysanthemumPoint(center: center, radius: innerRadius, petalIndex: i, isInner: true)

                if i == 0 {
                    path.move(to: outerPoint)
                } else {
                    path.addLine(to: outerPoint)
                }
                path.addLine(to: innerPoint)
            }
            path.closeSubpath()
        }
    }

    private func chrysanthemumPoint(center: CGPoint, radius: CGFloat, petalIndex: Int, isInner: Bool) -> CGPoint {
        let baseAngle: CGFloat = CGFloat(petalIndex) * .pi / 8
        let angle: CGFloat = isInner ? baseAngle + .pi / 16 : baseAngle
        let x: CGFloat = center.x + cos(angle) * radius
        let y: CGFloat = center.y + sin(angle) * radius
        return CGPoint(x: x, y: y)
    }
}

private struct SingaporeCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 2) {
            Image(systemName: "crown.fill")
                .font(.system(size: 20))
                .foregroundStyle(color)
            Image(systemName: "shield.fill")
                .font(.system(size: 24))
                .foregroundStyle(color)
        }
    }
}

private struct VietnamEmblem: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let center = CGPoint(x: geo.size.width / 2, y: geo.size.height / 2)
            let radius: CGFloat = min(geo.size.width, geo.size.height) / 2

            fivePointedStarPath(center: center, radius: radius)
                .fill(color)
        }
    }

    private func fivePointedStarPath(center: CGPoint, radius: CGFloat) -> Path {
        let points = starPoints(center: center, radius: radius, pointCount: 5)
        return Path { path in
            for (index, point) in points.enumerated() {
                if index == 0 {
                    path.move(to: point)
                } else {
                    path.addLine(to: point)
                }
            }
            path.closeSubpath()
        }
    }

    private func starPoints(center: CGPoint, radius: CGFloat, pointCount: Int) -> [CGPoint] {
        (0..<pointCount).map { i in
            let angle: CGFloat = CGFloat(i) * 2 * .pi / CGFloat(pointCount) - .pi / 2
            let x: CGFloat = center.x + cos(angle) * radius
            let y: CGFloat = center.y + sin(angle) * radius
            return CGPoint(x: x, y: y)
        }
    }
}

private struct USEagle: View {
    let color: Color

    var body: some View {
        Image(systemName: "bird.fill")
            .font(.system(size: 40))
            .foregroundStyle(color)
    }
}

private struct UKCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 4) {
            Image(systemName: "crown.fill")
                .font(.system(size: 24))
            Image(systemName: "shield.fill")
                .font(.system(size: 28))
        }
        .foregroundStyle(color)
    }
}

private struct AustraliaCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 4) {
            Image(systemName: "star.fill")
                .font(.system(size: 28))
            HStack(spacing: 8) {
                Image(systemName: "leaf.fill")
                Image(systemName: "leaf.fill")
            }
            .font(.system(size: 18))
        }
        .foregroundStyle(color)
    }
}

private struct CanadaCrest: View {
    let color: Color

    var body: some View {
        Image(systemName: "leaf.fill")
            .font(.system(size: 42))
            .foregroundStyle(color)
    }
}

private struct KoreaCrest: View {
    let color: Color

    var body: some View {
        Circle()
            .fill(
                AngularGradient(
                    colors: [color, color.opacity(0.3), color, color.opacity(0.3)],
                    center: .center
                )
            )
    }
}

private struct FranceCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 2) {
            Text("RF")
                .font(.system(size: 24, weight: .bold, design: .serif))
            Image(systemName: "laurel.leading")
                .font(.system(size: 20))
        }
        .foregroundStyle(color)
    }
}

private struct GenericCrest: View {
    let color: Color

    var body: some View {
        Image(systemName: "shield.fill")
            .font(.system(size: 42))
            .foregroundStyle(color)
    }
}
