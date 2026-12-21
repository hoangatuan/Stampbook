import SwiftUI
import Shared

/// Square dark-navy route map with brass great-circle arcs and linked spotlight.
struct RouteMapView: View {
    let routes: [FlightRoutePair]
    let selectedTicket: FlightTicket?
    let kpiLabel: String
    let routePill: String?
    let onClearSelection: () -> Void
    let onExpand: () -> Void

    private let mapNavy = Color(hex: "#1A2B4C")
    private let brass = Color(hex: "#C9A227")
    private let brightGold = Color(hex: "#F5D061")
    private let goldBorder = Color(hex: "#C9A227").opacity(0.55)

    private var bounds: GeoBounds {
        // Kotlin default args do not bridge to Swift — pass padding/min span explicitly.
        MapProjection.shared.boundsForRoutes(
            routes: routes,
            paddingFraction: 0.18,
            minSpanDegrees: 28.0
        )
    }

    var body: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)
            ZStack(alignment: .topLeading) {
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .fill(mapNavy)
                    .overlay(
                        RoundedRectangle(cornerRadius: 20, style: .continuous)
                            .stroke(goldBorder, lineWidth: 1)
                    )

                Canvas { context, canvasSize in
                    drawGraticule(context: context, size: canvasSize)
                    drawCoastSilhouette(context: context, size: canvasSize)
                    drawRoutes(context: context, size: canvasSize)
                    drawAirports(context: context, size: canvasSize)
                }
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .contentShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .onTapGesture { onClearSelection() }

                if let routePill {
                    Text(routePill)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(Color(hex: "#1F2A44"))
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(Color.white.opacity(0.92), in: Capsule())
                        .padding(12)
                        .allowsHitTesting(false)
                }

                Button(action: onExpand) {
                    Text("⤢")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(Color.white.opacity(0.9))
                        .frame(width: 34, height: 34)
                        .background(Color.black.opacity(0.28), in: Circle())
                }
                .buttonStyle(.plain)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
                .padding(10)

                Text(kpiLabel)
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .background(Color.black.opacity(0.38))
                    .frame(maxHeight: .infinity, alignment: .bottom)
                    .clipShape(
                        UnevenRoundedRectangle(
                            topLeadingRadius: 0,
                            bottomLeadingRadius: 20,
                            bottomTrailingRadius: 20,
                            topTrailingRadius: 0,
                            style: .continuous
                        )
                    )
                    .allowsHitTesting(false)
            }
            .frame(width: size, height: size)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .aspectRatio(1, contentMode: .fit)
    }

    private func drawGraticule(context: GraphicsContext, size: CGSize) {
        var path = Path()
        for i in 1..<6 {
            let x = size.width * CGFloat(i) / 6
            path.move(to: CGPoint(x: x, y: 0))
            path.addLine(to: CGPoint(x: x, y: size.height))
            let y = size.height * CGFloat(i) / 6
            path.move(to: CGPoint(x: 0, y: y))
            path.addLine(to: CGPoint(x: size.width, y: y))
        }
        context.stroke(path, with: .color(.white.opacity(0.07)), lineWidth: 1)
    }

    private func drawCoastSilhouette(context: GraphicsContext, size: CGSize) {
        let blobs: [(CGFloat, CGFloat, CGFloat, CGFloat)] = [
            (0.12, 0.28, 0.22, 0.18),
            (0.38, 0.22, 0.18, 0.14),
            (0.58, 0.35, 0.28, 0.20),
            (0.72, 0.55, 0.16, 0.18),
            (0.22, 0.62, 0.20, 0.14),
        ]
        for blob in blobs {
            let rect = CGRect(
                x: size.width * blob.0,
                y: size.height * blob.1,
                width: size.width * blob.2,
                height: size.height * blob.3
            )
            context.fill(Path(ellipseIn: rect), with: .color(.white.opacity(0.045)))
        }
    }

    private func drawRoutes(context: GraphicsContext, size: CGSize) {
        let selectedOrigin = selectedTicket?.originIata.uppercased()
        let selectedDest = selectedTicket?.destinationIata.uppercased()

        for route in routes {
            let isSelected = selectedOrigin == route.originIata.uppercased()
                && selectedDest == route.destinationIata.uppercased()
            let dimmed = selectedTicket != nil && !isSelected
            let points = MapProjection.shared.greatCirclePoints(
                lat1: route.originLat,
                lon1: route.originLon,
                lat2: route.destLat,
                lon2: route.destLon,
                steps: 48
            )
            guard points.count >= 2 else { continue }

            var path = Path()
            for (index, point) in points.enumerated() {
                let projected = MapProjection.shared.project(lat: point.lat, lon: point.lon, bounds: bounds)
                let cg = CGPoint(x: size.width * projected.x, y: size.height * projected.y)
                if index == 0 {
                    path.move(to: cg)
                } else {
                    path.addLine(to: cg)
                }
            }

            let color = isSelected ? brightGold : brass.opacity(dimmed ? 0.22 : 0.85)
            let width: CGFloat = isSelected ? 3.2 : 1.6
            context.stroke(
                path,
                with: .color(color),
                style: StrokeStyle(lineWidth: width, lineCap: .round, lineJoin: .round)
            )
        }
    }

    private func drawAirports(context: GraphicsContext, size: CGSize) {
        var seen = Set<String>()
        let selectedOrigin = selectedTicket?.originIata.uppercased()
        let selectedDest = selectedTicket?.destinationIata.uppercased()

        for route in routes {
            let ends: [(String, Double, Double)] = [
                (route.originIata, route.originLat, route.originLon),
                (route.destinationIata, route.destLat, route.destLon),
            ]
            for end in ends {
                let code = end.0.uppercased()
                if !seen.insert(code).inserted { continue }
                let projected = MapProjection.shared.project(lat: end.1, lon: end.2, bounds: bounds)
                let center = CGPoint(x: size.width * projected.x, y: size.height * projected.y)
                let highlighted = code == selectedOrigin || code == selectedDest
                let radius: CGFloat = highlighted ? 4.5 : 3
                let color = highlighted ? brightGold : brass.opacity(selectedTicket == nil ? 0.95 : 0.35)
                context.fill(
                    Path(ellipseIn: CGRect(x: center.x - radius, y: center.y - radius, width: radius * 2, height: radius * 2)),
                    with: .color(color)
                )

                let label = Text(code)
                    .font(.system(size: 9, weight: .bold, design: .monospaced))
                    .foregroundStyle(Color.white.opacity(highlighted || selectedTicket == nil ? 0.9 : 0.35))
                context.draw(label, at: CGPoint(x: center.x + 6, y: center.y - 8), anchor: .topLeading)
            }
        }
    }
}
