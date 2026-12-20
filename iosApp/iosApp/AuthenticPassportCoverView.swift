import SwiftUI
import Shared

/// Authentic embossed leather passport cover with gold foil text and national emblem.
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
                // Base leather
                RoundedRectangle(cornerRadius: 12)
                    .fill(leatherColor)

                // Leather grain texture overlay
                RoundedRectangle(cornerRadius: 12)
                    .fill(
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
                    )

                // Darker edge/shadow for 3D depth
                RoundedRectangle(cornerRadius: 12)
                    .strokeBorder(
                        LinearGradient(
                            gradient: Gradient(colors: [edgeColor, edgeColor.opacity(0.5)]),
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ),
                        lineWidth: 4
                    )

                // Stitched spine shadow on left edge
                Path { path in
                    let x = width * 0.08
                    path.move(to: CGPoint(x: x, y: height * 0.1))
                    path.addLine(to: CGPoint(x: x, y: height * 0.9))
                }
                .stroke(edgeColor.opacity(0.6), style: StrokeStyle(lineWidth: 2, dash: [8, 4]))

                // Content
                VStack(spacing: 0) {
                    Spacer().frame(height: height * 0.08)

                    // Top header text
                    if let header = nationality.bilingualHeader {
                        Text(header.primaryLine)
                            .font(.system(size: width * 0.038, weight: .bold))
                            .tracking(1.5)
                            .foregroundStyle(goldColor)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 16)

                        Text(header.secondaryLine)
                            .font(.system(size: width * 0.03, weight: .semibold))
                            .tracking(1)
                            .foregroundStyle(goldColor.opacity(0.85))
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 16)
                            .padding(.top, 4)
                    } else {
                        Text(nationality.displayName.uppercased())
                            .font(.system(size: width * 0.045, weight: .bold))
                            .tracking(2)
                            .foregroundStyle(goldColor)
                    }

                    Spacer().frame(height: height * 0.06)

                    // National emblem placeholder (centered crest)
                    EmblemView(
                        countryCode: nationality.iso2,
                        goldColor: goldColor,
                        size: min(width, height) * 0.35
                    )

                    Spacer().frame(height: height * 0.06)

                    // PASSPORT text
                    Text("PASSPORT")
                        .font(.system(size: width * 0.065, weight: .bold, design: .serif))
                        .tracking(4)
                        .foregroundStyle(goldColor)

                    Spacer()

                    // E-passport chip indicator
                    if nationality.hasEPassportChip {
                        HStack(spacing: 4) {
                            Image(systemName: "simcard.fill")
                                .font(.system(size: width * 0.04))
                            Text("ePassport")
                                .font(.system(size: width * 0.03, weight: .medium))
                        }
                        .foregroundStyle(goldColor.opacity(0.6))
                        .padding(.bottom, height * 0.05)
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
    }
}

/// Simplified national emblem/crest visualization.
private struct EmblemView: View {
    let countryCode: String
    let goldColor: Color
    let size: CGFloat

    var body: some View {
        ZStack {
            // Outer emblem circle with decorative border
            Circle()
                .strokeBorder(goldColor, lineWidth: 2)
                .frame(width: size, height: size)

            // Inner emblem design based on country
            emblemContent
                .frame(width: size * 0.7, height: size * 0.7)
        }
    }

    @ViewBuilder
    private var emblemContent: some View {
        switch countryCode {
        case "JP":
            // Chrysanthemum seal
            ChrysanthemumSeal(color: goldColor)
        case "SG":
            // Singapore lion
            SingaporeCrest(color: goldColor)
        case "VN":
            // Vietnam star
            VietnamEmblem(color: goldColor)
        case "US":
            // US eagle
            USEagle(color: goldColor)
        case "GB":
            // UK royal crest
            UKCrest(color: goldColor)
        case "AU":
            // Australian coat of arms
            AustraliaCrest(color: goldColor)
        case "CA":
            // Canadian maple leaf
            CanadaCrest(color: goldColor)
        case "KR":
            // Korean Taegeuk
            KoreaCrest(color: goldColor)
        default:
            // Generic crest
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
                let outerPoint = chrysanthemumPoint(
                    center: center,
                    radius: outerRadius,
                    petalIndex: i,
                    isInner: false
                )
                let innerPoint = chrysanthemumPoint(
                    center: center,
                    radius: innerRadius,
                    petalIndex: i,
                    isInner: true
                )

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
            // Simplified lion head
            Image(systemName: "crown.fill")
                .font(.system(size: 24))
                .foregroundStyle(color)
            Text("🦁")
                .font(.system(size: 32))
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
            .font(.system(size: 48))
            .foregroundStyle(color)
    }
}

private struct UKCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 4) {
            Image(systemName: "crown.fill")
                .font(.system(size: 28))
            Image(systemName: "shield.fill")
                .font(.system(size: 32))
        }
        .foregroundStyle(color)
    }
}

private struct AustraliaCrest: View {
    let color: Color

    var body: some View {
        VStack(spacing: 4) {
            Image(systemName: "star.fill")
                .font(.system(size: 32))
            HStack(spacing: 8) {
                Image(systemName: "leaf.fill")
                Image(systemName: "leaf.fill")
            }
            .font(.system(size: 20))
        }
        .foregroundStyle(color)
    }
}

private struct CanadaCrest: View {
    let color: Color

    var body: some View {
        Image(systemName: "leaf.fill")
            .font(.system(size: 48))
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

private struct GenericCrest: View {
    let color: Color

    var body: some View {
        Image(systemName: "shield.fill")
            .font(.system(size: 48))
            .foregroundStyle(color)
    }
}
