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
        case "VN":
            vietnamPassportLayout(width: width, height: height)
        case "SG":
            singaporePassportLayout(width: width, height: height)
        case "JP":
            japanPassportLayout(width: width, height: height)
        case "US":
            usPassportLayout(width: width, height: height)
        case "FR":
            francePassportLayout(width: width, height: height)
        case "GB":
            ukPassportLayout(width: width, height: height)
        default:
            standardPassportLayout(width: width, height: height)
        }
    }

    // MARK: - Standard Layout (Generic Countries)

    private func standardPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.08)
            headerText(width: width)
            Spacer().frame(height: height * 0.06)
            GenericWreathEmblem(color: goldColor)
                .frame(width: width * 0.4, height: width * 0.4)
            Spacer().frame(height: height * 0.06)
            Text("PASSPORT")
                .font(.system(size: width * 0.065, weight: .bold, design: .serif))
                .tracking(4)
                .foregroundStyle(goldColor)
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

    private func biometricChip(width: CGFloat, height: CGFloat) -> some View {
        Group {
            if nationality.hasEPassportChip {
                BiometricChipSymbol(color: goldColor.opacity(0.6))
                    .frame(width: width * 0.14, height: width * 0.09)
                    .padding(.bottom, height * 0.05)
            }
        }
    }

    // MARK: - Vietnam Layout

    private func vietnamPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.06)
            Text("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM")
                .font(.system(size: width * 0.032, weight: .bold))
                .tracking(0.5)
                .foregroundStyle(goldColor)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .minimumScaleFactor(0.7)
                .padding(.horizontal, 12)
            Spacer().frame(height: height * 0.05)
            VietnamCoatOfArms(color: goldColor)
                .frame(width: width * 0.42, height: width * 0.42)
            Spacer().frame(height: height * 0.04)
            VStack(spacing: 2) {
                Text("HỘ CHIẾU")
                    .font(.system(size: width * 0.055, weight: .bold, design: .serif))
                    .tracking(3)
                Text("PASSPORT")
                    .font(.system(size: width * 0.045, weight: .semibold))
                    .tracking(2)
            }
            .foregroundStyle(goldColor)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - Singapore Layout

    private func singaporePassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.08)
            Text("REPUBLIC OF SINGAPORE")
                .font(.system(size: width * 0.04, weight: .bold))
                .tracking(2)
                .foregroundStyle(goldColor)
            Spacer().frame(height: height * 0.05)
            SingaporeCoatOfArms(color: goldColor)
                .frame(width: width * 0.45, height: width * 0.4)
            Spacer().frame(height: height * 0.04)
            Text("PASSPORT")
                .font(.system(size: width * 0.065, weight: .bold, design: .serif))
                .tracking(4)
                .foregroundStyle(goldColor)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - Japan Layout

    private func japanPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.08)
            Text("日本国旅券")
                .font(.system(size: width * 0.065, weight: .bold))
                .tracking(4)
                .foregroundStyle(goldColor)
            Spacer().frame(height: height * 0.05)
            ImperialChrysanthemum(color: goldColor)
                .frame(width: width * 0.42, height: width * 0.42)
            Spacer().frame(height: height * 0.04)
            Text("JAPAN PASSPORT")
                .font(.system(size: width * 0.045, weight: .bold))
                .tracking(2)
                .foregroundStyle(goldColor)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - US Layout

    private func usPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.06)
            VStack(spacing: 2) {
                Text("PASSPORT")
                    .font(.system(size: width * 0.055, weight: .bold))
                    .tracking(3)
                Text("United States of America")
                    .font(.system(size: width * 0.035, weight: .medium, design: .serif))
                    .tracking(1)
            }
            .foregroundStyle(goldColor)
            Spacer().frame(height: height * 0.04)
            USGreatSealEagle(color: goldColor)
                .frame(width: width * 0.5, height: width * 0.45)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - France Layout

    private func francePassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.06)
            VStack(spacing: 2) {
                Text("UNION EUROPÉENNE")
                    .font(.system(size: width * 0.03, weight: .semibold))
                    .tracking(1.5)
                Text("RÉPUBLIQUE FRANÇAISE")
                    .font(.system(size: width * 0.038, weight: .bold))
                    .tracking(1.5)
            }
            .foregroundStyle(goldColor)
            Spacer().frame(height: height * 0.05)
            FranceRFEmblem(color: goldColor)
                .frame(width: width * 0.38, height: width * 0.38)
            Spacer().frame(height: height * 0.04)
            Text("PASSEPORT")
                .font(.system(size: width * 0.06, weight: .bold, design: .serif))
                .tracking(3)
                .foregroundStyle(goldColor)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - UK Layout

    private func ukPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        VStack(spacing: 0) {
            Spacer().frame(height: height * 0.06)
            Text("BRITISH PASSPORT")
                .font(.system(size: width * 0.04, weight: .bold))
                .tracking(2)
                .foregroundStyle(goldColor)
            Spacer().frame(height: height * 0.04)
            UKRoyalCoatOfArms(color: goldColor)
                .frame(width: width * 0.5, height: width * 0.45)
            Spacer().frame(height: height * 0.03)
            Text("UNITED KINGDOM OF\nGREAT BRITAIN AND\nNORTHERN IRELAND")
                .font(.system(size: width * 0.025, weight: .semibold))
                .tracking(1)
                .multilineTextAlignment(.center)
                .lineLimit(3)
                .foregroundStyle(goldColor)
            Spacer()
            biometricChip(width: width, height: height)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - Swiss Layout (Asymmetric)

    private func swissPassportLayout(width: CGFloat, height: CGFloat) -> some View {
        ZStack {
            swissCrossBackground(width: width, height: height)

            VStack(alignment: .leading, spacing: 0) {
                Spacer().frame(height: height * 0.08)
                swissMultilingualTitle(width: width)
                Spacer()
                BiometricChipSymbol(color: goldColor.opacity(0.6))
                    .frame(width: width * 0.14, height: width * 0.09)
                    .padding(.bottom, height * 0.05)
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
}

// MARK: - ICAO Biometric Chip Symbol (Official e-Passport Icon)

struct BiometricChipSymbol: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            let strokeW: CGFloat = w * 0.06
            let circleR: CGFloat = min(w, h) * 0.22

            ZStack {
                RoundedRectangle(cornerRadius: h * 0.2)
                    .stroke(color, lineWidth: strokeW)

                Circle()
                    .stroke(color, lineWidth: strokeW)
                    .frame(width: circleR * 2, height: circleR * 2)

                Path { path in
                    let centerY = h / 2
                    path.move(to: CGPoint(x: strokeW, y: centerY))
                    path.addLine(to: CGPoint(x: w / 2 - circleR - strokeW / 2, y: centerY))
                }
                .stroke(color, lineWidth: strokeW)

                Path { path in
                    let centerY = h / 2
                    path.move(to: CGPoint(x: w / 2 + circleR + strokeW / 2, y: centerY))
                    path.addLine(to: CGPoint(x: w - strokeW, y: centerY))
                }
                .stroke(color, lineWidth: strokeW)
            }
        }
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

// MARK: - Vietnam Coat of Arms (Star + Rice Wreath + Cogwheel + Ribbon)

private struct VietnamCoatOfArms: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                VietnamRiceWreath(color: color)
                VietnamCogwheel(color: color)
                    .frame(width: w * 0.6, height: h * 0.25)
                    .offset(y: h * 0.32)
                FivePointedStar(color: color)
                    .frame(width: w * 0.35, height: w * 0.35)
                    .offset(y: -h * 0.08)
                VietnamRibbon(color: color)
                    .frame(width: w * 0.7, height: h * 0.12)
                    .offset(y: h * 0.42)
            }
        }
    }
}

private struct VietnamRiceWreath: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                riceSheafPath(leftSide: true, width: w, height: h)
                    .stroke(color, lineWidth: 1.5)
                riceSheafPath(leftSide: false, width: w, height: h)
                    .stroke(color, lineWidth: 1.5)
            }
        }
    }

    private func riceSheafPath(leftSide: Bool, width: CGFloat, height: CGFloat) -> Path {
        Path { path in
            // Start from bottom, curve outward, and meet at top
            let startX: CGFloat = leftSide ? width * 0.35 : width * 0.65
            let direction: CGFloat = leftSide ? -1 : 1

            for i in 0..<8 {
                let t = CGFloat(i) / 7.0
                let y = height * (0.75 - t * 0.55)
                // Curve outward from center to form ( ) shape around the star
                let curve = sin(t * .pi) * width * 0.25 * direction
                let x = startX + curve

                if i == 0 {
                    path.move(to: CGPoint(x: x, y: y))
                } else {
                    path.addLine(to: CGPoint(x: x, y: y))
                }

                // Rice grains pointing outward
                let grainX = x + width * 0.04 * direction
                let grainY = y + height * 0.02
                path.addLine(to: CGPoint(x: grainX, y: grainY))
                path.move(to: CGPoint(x: x, y: y))
            }
        }
    }
}

private struct VietnamCogwheel: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            CogwheelArcShape()
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct CogwheelArcShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height
            let teeth = 12
            let toothH: CGFloat = h * 0.3

            path.addArc(
                center: CGPoint(x: w / 2, y: 0),
                radius: w * 0.45,
                startAngle: .degrees(30),
                endAngle: .degrees(150),
                clockwise: false
            )

            for i in 0..<teeth {
                let angle = Double(30 + i * 10)
                let rad = angle * .pi / 180
                let x = w / 2 + cos(rad) * w * 0.45
                let y = sin(rad) * w * 0.45
                let toothX = w / 2 + cos(rad) * (w * 0.45 + toothH * 0.4)
                let toothY = sin(rad) * (w * 0.45 + toothH * 0.4)

                path.move(to: CGPoint(x: x, y: y))
                path.addLine(to: CGPoint(x: toothX, y: toothY))
            }
        }
    }
}

private struct FivePointedStar: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            StarShape(points: 5, innerRatio: 0.4)
                .fill(color)
        }
    }
}

struct StarShape: Shape {
    let points: Int
    let innerRatio: CGFloat

    func path(in rect: CGRect) -> Path {
        let center = CGPoint(x: rect.midX, y: rect.midY)
        let outerRadius = min(rect.width, rect.height) / 2
        let innerRadius = outerRadius * innerRatio

        return Path { path in
            for i in 0..<(points * 2) {
                let angle = CGFloat(i) * .pi / CGFloat(points) - .pi / 2
                let radius = i.isMultiple(of: 2) ? outerRadius : innerRadius
                let point = CGPoint(
                    x: center.x + cos(angle) * radius,
                    y: center.y + sin(angle) * radius
                )
                if i == 0 {
                    path.move(to: point)
                } else {
                    path.addLine(to: point)
                }
            }
            path.closeSubpath()
        }
    }
}

private struct VietnamRibbon: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            RibbonShape()
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct RibbonShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w * 0.1, y: h * 0.3))
            path.addQuadCurve(
                to: CGPoint(x: w * 0.5, y: h * 0.5),
                control: CGPoint(x: w * 0.3, y: h * 0.1)
            )
            path.addQuadCurve(
                to: CGPoint(x: w * 0.9, y: h * 0.3),
                control: CGPoint(x: w * 0.7, y: h * 0.1)
            )

            path.move(to: CGPoint(x: w * 0.15, y: h * 0.6))
            path.addQuadCurve(
                to: CGPoint(x: w * 0.5, y: h * 0.8),
                control: CGPoint(x: w * 0.3, y: h * 0.4)
            )
            path.addQuadCurve(
                to: CGPoint(x: w * 0.85, y: h * 0.6),
                control: CGPoint(x: w * 0.7, y: h * 0.4)
            )
        }
    }
}

// MARK: - Singapore Coat of Arms (Shield + Lion & Tiger)

private struct SingaporeCoatOfArms: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                HeraldLion(color: color, flipped: false)
                    .frame(width: w * 0.25, height: h * 0.5)
                    .offset(x: -w * 0.3, y: h * 0.1)

                SingaporeShield(color: color)
                    .frame(width: w * 0.4, height: h * 0.5)
                    .offset(y: h * 0.05)

                HeraldTiger(color: color)
                    .frame(width: w * 0.25, height: h * 0.5)
                    .offset(x: w * 0.3, y: h * 0.1)

                SingaporeRibbon(color: color)
                    .frame(width: w * 0.8, height: h * 0.15)
                    .offset(y: h * 0.4)
            }
        }
    }
}

private struct SingaporeShield: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            ZStack {
                ShieldShape()
                    .stroke(color, lineWidth: 2)

                VStack(spacing: geo.size.height * 0.05) {
                    CrescentAndStars(color: color)
                        .frame(width: geo.size.width * 0.6, height: geo.size.height * 0.4)
                }
                .offset(y: -geo.size.height * 0.05)
            }
        }
    }
}

struct ShieldShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: 0, y: h * 0.1))
            path.addLine(to: CGPoint(x: 0, y: h * 0.6))
            path.addQuadCurve(
                to: CGPoint(x: w / 2, y: h),
                control: CGPoint(x: 0, y: h * 0.9)
            )
            path.addQuadCurve(
                to: CGPoint(x: w, y: h * 0.6),
                control: CGPoint(x: w, y: h * 0.9)
            )
            path.addLine(to: CGPoint(x: w, y: h * 0.1))
            path.addLine(to: CGPoint(x: w / 2, y: 0))
            path.closeSubpath()
        }
    }
}

private struct CrescentAndStars: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                CrescentShape()
                    .stroke(color, lineWidth: 1.5)
                    .frame(width: w * 0.4, height: w * 0.4)
                    .offset(y: -h * 0.1)

                HStack(spacing: w * 0.08) {
                    ForEach(0..<5, id: \.self) { _ in
                        StarShape(points: 5, innerRatio: 0.4)
                            .fill(color)
                            .frame(width: w * 0.12, height: w * 0.12)
                    }
                }
                .offset(y: h * 0.25)
            }
        }
    }
}

private struct CrescentShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let r = min(rect.width, rect.height) / 2
            let center = CGPoint(x: rect.midX, y: rect.midY)

            path.addArc(center: center, radius: r, startAngle: .degrees(30), endAngle: .degrees(330), clockwise: false)
            path.addArc(center: CGPoint(x: center.x + r * 0.3, y: center.y), radius: r * 0.75, startAngle: .degrees(330), endAngle: .degrees(30), clockwise: true)
        }
    }
}

private struct HeraldLion: View {
    let color: Color
    let flipped: Bool

    var body: some View {
        GeometryReader { geo in
            LionSilhouette()
                .stroke(color, lineWidth: 1.5)
                .scaleEffect(x: flipped ? -1 : 1, y: 1)
        }
    }
}

private struct LionSilhouette: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w * 0.2, y: h))
            path.addLine(to: CGPoint(x: w * 0.3, y: h * 0.6))
            path.addQuadCurve(to: CGPoint(x: w * 0.5, y: h * 0.3), control: CGPoint(x: w * 0.3, y: h * 0.4))
            path.addQuadCurve(to: CGPoint(x: w * 0.8, y: h * 0.1), control: CGPoint(x: w * 0.7, y: h * 0.2))
            path.addQuadCurve(to: CGPoint(x: w * 0.9, y: h * 0.3), control: CGPoint(x: w * 0.95, y: h * 0.15))
            path.addLine(to: CGPoint(x: w * 0.7, y: h * 0.5))
            path.addLine(to: CGPoint(x: w * 0.8, y: h))
        }
    }
}

private struct HeraldTiger: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            TigerSilhouette()
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct TigerSilhouette: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w * 0.8, y: h))
            path.addLine(to: CGPoint(x: w * 0.7, y: h * 0.6))
            path.addQuadCurve(to: CGPoint(x: w * 0.5, y: h * 0.3), control: CGPoint(x: w * 0.7, y: h * 0.4))
            path.addQuadCurve(to: CGPoint(x: w * 0.2, y: h * 0.15), control: CGPoint(x: w * 0.3, y: h * 0.2))
            path.addQuadCurve(to: CGPoint(x: w * 0.1, y: h * 0.35), control: CGPoint(x: w * 0.05, y: h * 0.2))
            path.addLine(to: CGPoint(x: w * 0.3, y: h * 0.5))
            path.addLine(to: CGPoint(x: w * 0.2, y: h))
        }
    }
}

private struct SingaporeRibbon: View {
    let color: Color

    var body: some View {
        RibbonShape()
            .stroke(color, lineWidth: 1.5)
    }
}

// MARK: - Japan Imperial Chrysanthemum (16-petal)

private struct ImperialChrysanthemum: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let center = CGPoint(x: geo.size.width / 2, y: geo.size.height / 2)
            let radius = min(geo.size.width, geo.size.height) / 2

            ZStack {
                ChrysanthemumPetals(center: center, radius: radius, color: color)

                Circle()
                    .fill(color)
                    .frame(width: radius * 0.35, height: radius * 0.35)
            }
        }
    }
}

private struct ChrysanthemumPetals: View {
    let center: CGPoint
    let radius: CGFloat
    let color: Color

    var body: some View {
        ForEach(0..<16, id: \.self) { i in
            ChrysanthemumPetal(color: color)
                .frame(width: radius * 0.4, height: radius * 0.9)
                .rotationEffect(.degrees(Double(i) * 22.5))
        }
    }
}

private struct ChrysanthemumPetal: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            PetalShape()
                .fill(color)
        }
    }
}

private struct PetalShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w / 2, y: h))
            path.addQuadCurve(
                to: CGPoint(x: w / 2, y: 0),
                control: CGPoint(x: 0, y: h * 0.4)
            )
            path.addQuadCurve(
                to: CGPoint(x: w / 2, y: h),
                control: CGPoint(x: w, y: h * 0.4)
            )
        }
    }
}

// MARK: - US Great Seal Eagle

private struct USGreatSealEagle: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                EagleWings(color: color)
                    .frame(width: w, height: h * 0.5)
                    .offset(y: -h * 0.15)

                EagleShield(color: color)
                    .frame(width: w * 0.3, height: h * 0.45)
                    .offset(y: h * 0.05)

                EagleTailFeathers(color: color)
                    .frame(width: w * 0.4, height: h * 0.25)
                    .offset(y: h * 0.35)

                EagleHead(color: color)
                    .frame(width: w * 0.15, height: w * 0.15)
                    .offset(y: -h * 0.25)
            }
        }
    }
}

private struct EagleWings: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            WingShape()
                .stroke(color, lineWidth: 2)
        }
    }
}

private struct WingShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w / 2, y: h * 0.6))
            path.addQuadCurve(to: CGPoint(x: 0, y: h * 0.2), control: CGPoint(x: w * 0.2, y: h * 0.3))
            path.addLine(to: CGPoint(x: w * 0.1, y: 0))
            path.addLine(to: CGPoint(x: w * 0.2, y: h * 0.15))
            path.addLine(to: CGPoint(x: w * 0.25, y: 0))
            path.addLine(to: CGPoint(x: w * 0.35, y: h * 0.2))
            path.move(to: CGPoint(x: w / 2, y: h * 0.6))
            path.addQuadCurve(to: CGPoint(x: w, y: h * 0.2), control: CGPoint(x: w * 0.8, y: h * 0.3))
            path.addLine(to: CGPoint(x: w * 0.9, y: 0))
            path.addLine(to: CGPoint(x: w * 0.8, y: h * 0.15))
            path.addLine(to: CGPoint(x: w * 0.75, y: 0))
            path.addLine(to: CGPoint(x: w * 0.65, y: h * 0.2))
        }
    }
}

private struct EagleShield: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            ZStack {
                ShieldShape()
                    .stroke(color, lineWidth: 1.5)

                VStack(spacing: 0) {
                    Rectangle()
                        .fill(color)
                        .frame(height: geo.size.height * 0.2)
                    ForEach(0..<6, id: \.self) { i in
                        Rectangle()
                            .fill(i.isMultiple(of: 2) ? color : Color.clear)
                            .frame(height: geo.size.height * 0.1)
                    }
                }
                .clipShape(ShieldShape())
                .padding(2)
            }
        }
    }
}

private struct EagleTailFeathers: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            TailFeathersShape()
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct TailFeathersShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            for i in 0..<7 {
                let x = w * (0.15 + CGFloat(i) * 0.1)
                path.move(to: CGPoint(x: x, y: 0))
                path.addLine(to: CGPoint(x: x, y: h))
            }
        }
    }
}

private struct EagleHead: View {
    let color: Color

    var body: some View {
        Circle()
            .stroke(color, lineWidth: 2)
    }
}

// MARK: - France RF Emblem (Oak/Olive Wreath + RF)

private struct FranceRFEmblem: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width

            ZStack {
                FranceWreath(color: color)

                Text("RF")
                    .font(.system(size: w * 0.28, weight: .bold, design: .serif))
                    .foregroundStyle(color)
            }
        }
    }
}

private struct FranceWreath: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            ZStack {
                WreathBranch(leftSide: true, color: color)
                WreathBranch(leftSide: false, color: color)
            }
        }
    }
}

private struct WreathBranch: View {
    let leftSide: Bool
    let color: Color

    var body: some View {
        GeometryReader { geo in
            BranchShape(leftSide: leftSide)
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct BranchShape: Shape {
    let leftSide: Bool

    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height
            let direction: CGFloat = leftSide ? 1 : -1

            path.move(to: CGPoint(x: w / 2, y: h * 0.95))

            for i in 0..<6 {
                let t = CGFloat(i) / 5.0
                let y = h * (0.9 - t * 0.8)
                let curve = sin(t * .pi * 0.8) * w * 0.35 * direction
                let x = w / 2 + curve

                path.addLine(to: CGPoint(x: x, y: y))

                let leafX = x + w * 0.08 * direction
                let leafY = y - h * 0.03
                path.addLine(to: CGPoint(x: leafX, y: leafY))
                path.move(to: CGPoint(x: x, y: y))
            }
        }
    }
}

// MARK: - UK Royal Coat of Arms

private struct UKRoyalCoatOfArms: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                UKCrown(color: color)
                    .frame(width: w * 0.35, height: h * 0.25)
                    .offset(y: -h * 0.32)

                HeraldLion(color: color, flipped: false)
                    .frame(width: w * 0.22, height: h * 0.4)
                    .offset(x: -w * 0.35, y: h * 0.05)

                UKShield(color: color)
                    .frame(width: w * 0.35, height: h * 0.45)
                    .offset(y: h * 0.05)

                UKUnicorn(color: color)
                    .frame(width: w * 0.22, height: h * 0.4)
                    .offset(x: w * 0.35, y: h * 0.05)

                UKMotto(color: color)
                    .frame(width: w * 0.8, height: h * 0.1)
                    .offset(y: h * 0.42)
            }
        }
    }
}

private struct UKCrown: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            CrownShape()
                .stroke(color, lineWidth: 2)
        }
    }
}

private struct CrownShape: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: 0, y: h))
            path.addLine(to: CGPoint(x: 0, y: h * 0.6))
            path.addLine(to: CGPoint(x: w * 0.15, y: h * 0.3))
            path.addLine(to: CGPoint(x: w * 0.25, y: h * 0.5))
            path.addLine(to: CGPoint(x: w * 0.35, y: h * 0.2))
            path.addLine(to: CGPoint(x: w * 0.5, y: h * 0.4))
            path.addLine(to: CGPoint(x: w * 0.5, y: 0))
            path.addLine(to: CGPoint(x: w * 0.5, y: h * 0.4))
            path.addLine(to: CGPoint(x: w * 0.65, y: h * 0.2))
            path.addLine(to: CGPoint(x: w * 0.75, y: h * 0.5))
            path.addLine(to: CGPoint(x: w * 0.85, y: h * 0.3))
            path.addLine(to: CGPoint(x: w, y: h * 0.6))
            path.addLine(to: CGPoint(x: w, y: h))
            path.closeSubpath()
        }
    }
}

private struct UKShield: View {
    let color: Color

    var body: some View {
        ShieldShape()
            .stroke(color, lineWidth: 2)
    }
}

private struct UKUnicorn: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            UnicornSilhouette()
                .stroke(color, lineWidth: 1.5)
        }
    }
}

private struct UnicornSilhouette: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            let w = rect.width
            let h = rect.height

            path.move(to: CGPoint(x: w * 0.8, y: h))
            path.addLine(to: CGPoint(x: w * 0.7, y: h * 0.6))
            path.addQuadCurve(to: CGPoint(x: w * 0.5, y: h * 0.35), control: CGPoint(x: w * 0.65, y: h * 0.45))
            path.addQuadCurve(to: CGPoint(x: w * 0.3, y: h * 0.2), control: CGPoint(x: w * 0.4, y: h * 0.25))
            path.addLine(to: CGPoint(x: w * 0.15, y: 0))
            path.move(to: CGPoint(x: w * 0.3, y: h * 0.2))
            path.addQuadCurve(to: CGPoint(x: w * 0.1, y: h * 0.4), control: CGPoint(x: w * 0.15, y: h * 0.25))
            path.addLine(to: CGPoint(x: w * 0.2, y: h))
        }
    }
}

private struct UKMotto: View {
    let color: Color

    var body: some View {
        RibbonShape()
            .stroke(color, lineWidth: 1)
    }
}

// MARK: - Generic Wreath Emblem (for ~190 other countries)

private struct GenericWreathEmblem: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                Circle()
                    .strokeBorder(color, lineWidth: 2)

                GenericWreath(color: color)
                    .frame(width: w * 0.9, height: h * 0.9)

                GenericGlobe(color: color)
                    .frame(width: w * 0.4, height: w * 0.4)
            }
        }
    }
}

private struct GenericWreath: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            ZStack {
                WreathBranch(leftSide: true, color: color)
                WreathBranch(leftSide: false, color: color)
            }
        }
    }
}

private struct GenericGlobe: View {
    let color: Color

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height

            ZStack {
                Circle()
                    .stroke(color, lineWidth: 1.5)

                Ellipse()
                    .stroke(color, lineWidth: 1)
                    .frame(width: w * 0.5, height: h)

                Path { path in
                    path.move(to: CGPoint(x: 0, y: h / 2))
                    path.addLine(to: CGPoint(x: w, y: h / 2))
                }
                .stroke(color, lineWidth: 1)

                Path { path in
                    path.move(to: CGPoint(x: w / 2, y: 0))
                    path.addLine(to: CGPoint(x: w / 2, y: h))
                }
                .stroke(color, lineWidth: 1)
            }
        }
    }
}
