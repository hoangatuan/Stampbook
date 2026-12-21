import MapKit
import QuartzCore
import Shared
import SwiftUI
import UIKit

// MARK: - Interaction Mode

enum FlightGlobeInteractionMode {
    /// Inline Tickets card — camera is programmatic; parent ScrollView keeps vertical pans.
    case preview
    /// Full-screen sheet — free spin / pitch / zoom.
    case interactive
    /// Yearly replay — gestures off; camera + airplane driven by the controller.
    case replay
}

// MARK: - Camera Framing

enum FlightGlobeCamera {
    static let brass = UIColor(red: 0.788, green: 0.635, blue: 0.153, alpha: 1) // #C9A227
    static let brightGold = UIColor(red: 0.961, green: 0.816, blue: 0.380, alpha: 1) // #F5D061
    static let planeGold = UIColor(red: 0.961, green: 0.824, blue: 0.420, alpha: 1) // #F5D26B

    /// Floor so realistic-elevation cameras stay above terrain / tile edges.
    static let minimumScenicDistance: CLLocationDistance = 5_800_000
    static let minimumReplayDistance: CLLocationDistance = 6_500_000

    static func cameraFraming(
        routes: [FlightRoutePair],
        pitch: CGFloat = 52,
        distanceMultiplier: Double = 1.55,
        minimumDistance: CLLocationDistance = minimumScenicDistance
    ) -> MKMapCamera {
        let coords = routes.flatMap { route -> [CLLocationCoordinate2D] in
            [
                CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon),
                CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon),
            ]
        }
        return cameraFraming(
            coordinates: coords,
            pitch: pitch,
            distanceMultiplier: distanceMultiplier,
            minimumDistance: minimumDistance
        )
    }

    static func cameraFraming(
        coordinates: [CLLocationCoordinate2D],
        pitch: CGFloat,
        distanceMultiplier: Double,
        minimumDistance: CLLocationDistance = minimumScenicDistance,
        heading: CLLocationDirection = 0
    ) -> MKMapCamera {
        guard !coordinates.isEmpty else { return defaultCamera(pitch: pitch) }

        var minLat = coordinates[0].latitude
        var maxLat = coordinates[0].latitude
        var minLon = coordinates[0].longitude
        var maxLon = coordinates[0].longitude
        for c in coordinates.dropFirst() {
            minLat = min(minLat, c.latitude)
            maxLat = max(maxLat, c.latitude)
            minLon = min(minLon, c.longitude)
            maxLon = max(maxLon, c.longitude)
        }

        let center = CLLocationCoordinate2D(
            latitude: (minLat + maxLat) / 2,
            longitude: (minLon + maxLon) / 2
        )
        let latSpan = max(maxLat - minLat, 8)
        let lonSpan = max(maxLon - minLon, 8)
        let spanDeg = max(latSpan, lonSpan) * distanceMultiplier
        // Rough meters-per-degree at equator; keep high enough for Earth curvature.
        let distance = max(spanDeg * 140_000, minimumDistance)

        return MKMapCamera(
            lookingAtCenter: center,
            fromDistance: distance,
            pitch: pitch,
            heading: heading
        )
    }

    static func defaultCamera(pitch: CGFloat = 52) -> MKMapCamera {
        MKMapCamera(
            lookingAtCenter: CLLocationCoordinate2D(latitude: 28, longitude: 75),
            fromDistance: 12_000_000,
            pitch: pitch,
            heading: 12
        )
    }

    /// Scenic replay camera: frames the full leg + plane while staying globe-altitude.
    static func replayCamera(
        origin: CLLocationCoordinate2D,
        destination: CLLocationCoordinate2D,
        plane: CLLocationCoordinate2D,
        heading: CLLocationDirection
    ) -> MKMapCamera {
        cameraFraming(
            coordinates: [origin, destination, plane],
            pitch: 44,
            distanceMultiplier: 2.15,
            minimumDistance: minimumReplayDistance,
            heading: heading
        )
    }

    static func bearing(from: CLLocationCoordinate2D, to: CLLocationCoordinate2D) -> CLLocationDirection {
        let lat1 = from.latitude * .pi / 180
        let lat2 = to.latitude * .pi / 180
        let dLon = (to.longitude - from.longitude) * .pi / 180
        let y = sin(dLon) * cos(lat2)
        let x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        let bearing = atan2(y, x) * 180 / .pi
        return (bearing + 360).truncatingRemainder(dividingBy: 360)
    }

    static func makeGeodesic(
        from: CLLocationCoordinate2D,
        to: CLLocationCoordinate2D
    ) -> MKGeodesicPolyline {
        var coords = [from, to]
        return MKGeodesicPolyline(coordinates: &coords, count: coords.count)
    }

    /// Sample a geodesic between two airports as discrete coordinates.
    static func geodesicPoints(
        from: CLLocationCoordinate2D,
        to: CLLocationCoordinate2D,
        steps: Int = 64
    ) -> [CLLocationCoordinate2D] {
        guard steps > 1 else { return [from, to] }
        let polyline = makeGeodesic(from: from, to: to)
        let pointCount = max(polyline.pointCount, 2)
        var coords = [CLLocationCoordinate2D](repeating: kCLLocationCoordinate2DInvalid, count: pointCount)
        polyline.getCoordinates(&coords, range: NSRange(location: 0, length: pointCount))
        if coords.count <= steps {
            return coords.filter { CLLocationCoordinate2DIsValid($0) }
        }
        var sampled: [CLLocationCoordinate2D] = []
        sampled.reserveCapacity(steps + 1)
        for i in 0...steps {
            let t = Double(i) / Double(steps)
            let idx = min(Int(round(t * Double(pointCount - 1))), pointCount - 1)
            sampled.append(coords[idx])
        }
        return sampled
    }

    static func interpolate(
        along points: [CLLocationCoordinate2D],
        progress: Double
    ) -> (coordinate: CLLocationCoordinate2D, heading: CLLocationDirection) {
        guard points.count >= 2 else {
            let c = points.first ?? CLLocationCoordinate2D(latitude: 0, longitude: 0)
            return (c, 0)
        }
        let t = min(max(progress, 0), 1)
        let scaled = t * Double(points.count - 1)
        let i = min(Int(floor(scaled)), points.count - 2)
        let localT = scaled - Double(i)
        let a = points[i]
        let b = points[i + 1]
        let coord = CLLocationCoordinate2D(
            latitude: a.latitude + (b.latitude - a.latitude) * localT,
            longitude: a.longitude + (b.longitude - a.longitude) * localT
        )
        return (coord, bearing(from: a, to: b))
    }
}

// MARK: - Overlay Model

final class FlightArcOverlay: NSObject, MKOverlay {
    let routeKey: String
    let ticketId: String?
    let geodesic: MKGeodesicPolyline
    var isSelected: Bool
    var isDimmed: Bool

    var coordinate: CLLocationCoordinate2D { geodesic.coordinate }
    var boundingMapRect: MKMapRect { geodesic.boundingMapRect }

    init(
        origin: CLLocationCoordinate2D,
        destination: CLLocationCoordinate2D,
        routeKey: String,
        ticketId: String?,
        isSelected: Bool,
        isDimmed: Bool
    ) {
        self.routeKey = routeKey
        self.ticketId = ticketId
        self.geodesic = FlightGlobeCamera.makeGeodesic(from: origin, to: destination)
        self.isSelected = isSelected
        self.isDimmed = isDimmed
    }
}

final class GoldGlowArcRenderer: MKOverlayPathRenderer {
    private let arc: FlightArcOverlay

    init(arc: FlightArcOverlay) {
        self.arc = arc
        super.init(overlay: arc)
        lineCap = .round
        lineJoin = .round
    }

    override func createPath() {
        let polyline = arc.geodesic
        let path = CGMutablePath()
        let pointCount = polyline.pointCount
        guard pointCount > 1 else {
            self.path = path
            return
        }
        var coords = [CLLocationCoordinate2D](repeating: kCLLocationCoordinate2DInvalid, count: pointCount)
        polyline.getCoordinates(&coords, range: NSRange(location: 0, length: pointCount))
        // Cap vertices so camera animations stay smooth while still reading as a continuous arc.
        let maxVertices = 72
        let step = max(1, (pointCount - 1 + maxVertices - 1) / maxVertices)
        var index = 0
        while index < pointCount {
            let point = point(for: MKMapPoint(coords[index]))
            if index == 0 {
                path.move(to: point)
            } else {
                path.addLine(to: point)
            }
            if index >= pointCount - 1 { break }
            index = min(index + step, pointCount - 1)
        }
        self.path = path
    }

    override func draw(_ mapRect: MKMapRect, zoomScale: MKZoomScale, in context: CGContext) {
        // Rely on MapKit's invalidatePath → createPath; avoid rebuilding every frame.
        if path == nil { createPath() }
        guard let path else { return }

        let highlighted = arc.isSelected
        let dimmed = arc.isDimmed
        let glowWidth = (highlighted ? 14 : 8) / zoomScale
        let coreWidth = (highlighted ? 3.2 : 1.9) / zoomScale
        let glowAlpha: CGFloat = dimmed ? 0.10 : (highlighted ? 0.42 : 0.32)
        let coreAlpha: CGFloat = dimmed ? 0.22 : 1.0
        let core = highlighted ? FlightGlobeCamera.brightGold : FlightGlobeCamera.brass

        context.saveGState()
        context.setShouldAntialias(true)
        context.setLineCap(.round)
        context.setLineJoin(.round)

        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brass.withAlphaComponent(glowAlpha).cgColor)
        context.setLineWidth(glowWidth)
        context.strokePath()

        context.addPath(path)
        context.setStrokeColor(core.withAlphaComponent(coreAlpha).cgColor)
        context.setLineWidth(coreWidth)
        context.strokePath()
        context.restoreGState()
    }
}

/// Progressive trail used during yearly replay (illuminates as the plane flies).
final class ReplayTrailOverlay: NSObject, MKOverlay {
    /// Full-leg bounds so MapKit keeps the overlay alive while the visible prefix grows.
    private let fullBounds: MKMapRect
    private(set) var visibleCoordinates: [CLLocationCoordinate2D]

    var coordinate: CLLocationCoordinate2D {
        visibleCoordinates.first ?? CLLocationCoordinate2D(latitude: 0, longitude: 0)
    }

    var boundingMapRect: MKMapRect { fullBounds }

    init(fullRoute: [CLLocationCoordinate2D], visible: [CLLocationCoordinate2D]) {
        self.fullBounds = Self.mapRect(for: fullRoute)
        self.visibleCoordinates = visible
    }

    func update(visible: [CLLocationCoordinate2D]) {
        visibleCoordinates = visible
    }

    private static func mapRect(for coordinates: [CLLocationCoordinate2D]) -> MKMapRect {
        guard let first = coordinates.first else { return .world }
        var rect = MKMapRect(origin: MKMapPoint(first), size: MKMapSize(width: 1, height: 1))
        for coord in coordinates.dropFirst() {
            let point = MKMapPoint(coord)
            rect = rect.union(MKMapRect(origin: point, size: MKMapSize(width: 1, height: 1)))
        }
        return rect.insetBy(dx: -rect.size.width * 0.15, dy: -rect.size.height * 0.15)
    }
}

final class ReplayTrailRenderer: MKOverlayPathRenderer {
    override func createPath() {
        guard let trail = overlay as? ReplayTrailOverlay else { return }
        let path = CGMutablePath()
        let coords = trail.visibleCoordinates
        guard coords.count > 1 else {
            self.path = path
            return
        }
        for (index, coord) in coords.enumerated() {
            let point = point(for: MKMapPoint(coord))
            if index == 0 {
                path.move(to: point)
            } else {
                path.addLine(to: point)
            }
        }
        self.path = path
    }

    override func draw(_ mapRect: MKMapRect, zoomScale: MKZoomScale, in context: CGContext) {
        guard let trail = overlay as? ReplayTrailOverlay, trail.visibleCoordinates.count > 1 else { return }
        invalidatePath()
        createPath()
        guard let path else { return }
        context.saveGState()
        context.setShouldAntialias(true)
        context.setLineCap(.round)
        context.setLineJoin(.round)

        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brass.withAlphaComponent(0.45).cgColor)
        context.setLineWidth(12 / zoomScale)
        context.strokePath()

        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brightGold.cgColor)
        context.setLineWidth(3.4 / zoomScale)
        context.strokePath()
        context.restoreGState()
    }
}

// MARK: - Airport Annotation

final class AirportAnnotation: NSObject, MKAnnotation {
    let iata: String
    dynamic var coordinate: CLLocationCoordinate2D
    var title: String? { iata }
    var isHighlighted: Bool

    init(iata: String, coordinate: CLLocationCoordinate2D, isHighlighted: Bool) {
        self.iata = iata.uppercased()
        self.coordinate = coordinate
        self.isHighlighted = isHighlighted
    }
}

final class AirportAnnotationView: MKAnnotationView {
    private let dot = UIView(frame: CGRect(x: 0, y: 5, width: 10, height: 10))
    private let label = UILabel(frame: CGRect(x: 14, y: 0, width: 44, height: 20))

    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        clusteringIdentifier = nil
        canShowCallout = false
        // Stay visible at globe altitude — do not let MapKit cull colliding labels.
        displayPriority = .required
        collisionMode = .none
        zPriority = .max
        centerOffset = CGPoint(x: 18, y: -6)

        bounds = CGRect(x: 0, y: 0, width: 58, height: 20)

        dot.layer.cornerRadius = 5
        dot.backgroundColor = FlightGlobeCamera.brightGold
        dot.layer.borderWidth = 1
        dot.layer.borderColor = UIColor.white.withAlphaComponent(0.55).cgColor
        dot.layer.shadowColor = FlightGlobeCamera.brass.cgColor
        dot.layer.shadowOpacity = 1
        dot.layer.shadowRadius = 5
        dot.layer.shadowOffset = .zero

        label.font = .monospacedSystemFont(ofSize: 12, weight: .bold)
        label.textColor = .white
        label.layer.shadowColor = UIColor.black.cgColor
        label.layer.shadowOpacity = 0.95
        label.layer.shadowRadius = 2.5
        label.layer.shadowOffset = CGSize(width: 0, height: 1)

        addSubview(dot)
        addSubview(label)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func apply(_ annotation: AirportAnnotation) {
        label.text = annotation.iata
        let highlighted = annotation.isHighlighted
        let scale: CGFloat = highlighted ? 1.12 : 1.0
        dot.transform = CGAffineTransform(scaleX: scale, y: scale)
        alpha = highlighted ? 1.0 : 0.95
        label.alpha = highlighted ? 1.0 : 0.9
        displayPriority = .required
        collisionMode = .none
    }
}

final class AirplaneAnnotation: NSObject, MKAnnotation {
    dynamic var coordinate: CLLocationCoordinate2D
    var heading: CLLocationDirection

    init(coordinate: CLLocationCoordinate2D, heading: CLLocationDirection) {
        self.coordinate = coordinate
        self.heading = heading
    }
}

final class AirplaneAnnotationView: MKAnnotationView {
    private let badge = UIView()
    private let planeView = UIImageView()

    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        canShowCallout = false
        displayPriority = .required
        collisionMode = .none
        zPriority = .max
        centerOffset = .zero
        bounds = CGRect(x: 0, y: 0, width: 44, height: 44)

        badge.frame = bounds
        badge.backgroundColor = UIColor.black.withAlphaComponent(0.38)
        badge.layer.cornerRadius = 22
        badge.layer.borderWidth = 1.5
        badge.layer.borderColor = FlightGlobeCamera.planeGold.cgColor
        badge.layer.shadowColor = FlightGlobeCamera.brass.cgColor
        badge.layer.shadowOpacity = 0.9
        badge.layer.shadowRadius = 8
        badge.layer.shadowOffset = .zero

        let config = UIImage.SymbolConfiguration(pointSize: 20, weight: .bold)
        let symbol = UIImage(systemName: "airplane", withConfiguration: config)
        planeView.image = symbol?.withRenderingMode(.alwaysTemplate)
        planeView.tintColor = FlightGlobeCamera.planeGold
        planeView.contentMode = .center
        planeView.frame = bounds

        addSubview(badge)
        addSubview(planeView)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func apply(heading: CLLocationDirection) {
        // SF Symbol airplane points up-right (~45°); rotate so nose follows route heading.
        planeView.transform = CGAffineTransform(rotationAngle: CGFloat((heading - 45) * .pi / 180))
    }
}

// MARK: - SwiftUI Bridge

struct FlightGlobeMapView: UIViewRepresentable {
    var routes: [FlightRoutePair]
    var tickets: [FlightTicket]
    var selectedTicketId: String?
    var interactionMode: FlightGlobeInteractionMode
    var cameraToken: Int
    /// When non-nil, show progressive trail + airplane for the active replay leg.
    var replayProgress: ReplayProgressSnapshot?

    struct ReplayProgressSnapshot: Equatable {
        let ticketId: String
        let progress: Double
        let origin: CLLocationCoordinate2D
        let destination: CLLocationCoordinate2D

        static func == (lhs: ReplayProgressSnapshot, rhs: ReplayProgressSnapshot) -> Bool {
            lhs.ticketId == rhs.ticketId
                && abs(lhs.progress - rhs.progress) < 0.0005
                && lhs.origin.latitude == rhs.origin.latitude
                && lhs.origin.longitude == rhs.origin.longitude
                && lhs.destination.latitude == rhs.destination.latitude
                && lhs.destination.longitude == rhs.destination.longitude
        }
    }

    func makeCoordinator() -> Coordinator {
        Coordinator()
    }

    func makeUIView(context: Context) -> MKMapView {
        let map = MKMapView(frame: .zero)
        map.delegate = context.coordinator
        map.pointOfInterestFilter = .excludingAll
        map.showsCompass = false
        map.showsScale = false
        map.showsTraffic = false
        map.isPitchEnabled = true
        map.overrideUserInterfaceStyle = .dark
        // Deep space so unloaded tiles never flash light grey.
        map.backgroundColor = UIColor(red: 0.020, green: 0.031, blue: 0.078, alpha: 1) // #050814
        map.cameraZoomRange = MKMapView.CameraZoomRange(
            minCenterCoordinateDistance: 900_000,
            maxCenterCoordinateDistance: 22_000_000
        )

        let config = MKImageryMapConfiguration(elevationStyle: .realistic)
        map.preferredConfiguration = config

        context.coordinator.mapView = map
        context.coordinator.applyInteractionMode(interactionMode, on: map)
        context.coordinator.installRoutes(
            routes: routes,
            tickets: tickets,
            selectedTicketId: selectedTicketId,
            on: map
        )
        context.coordinator.frameCamera(
            routes: routes,
            tickets: tickets,
            selectedTicketId: selectedTicketId,
            animated: false,
            on: map
        )
        context.coordinator.lastCameraToken = cameraToken
        context.coordinator.hasPresentedCamera = true
        return map
    }

    func updateUIView(_ map: MKMapView, context: Context) {
        let coordinator = context.coordinator
        coordinator.applyInteractionMode(interactionMode, on: map)

        let routesChanged = coordinator.routesSignature != Self.signature(for: routes)
        let selectionChanged = coordinator.selectedTicketId != selectedTicketId

        if routesChanged {
            // Full rebuild only when the filtered route set changes.
            coordinator.installRoutes(
                routes: routes,
                tickets: tickets,
                selectedTicketId: selectedTicketId,
                on: map
            )
        } else if selectionChanged {
            // Keep overlays/annotations alive — only refresh highlight + camera.
            coordinator.applySelectionHighlight(
                selectedTicketId: selectedTicketId,
                tickets: tickets,
                on: map
            )
        }

        let cameraTokenChanged = cameraToken != coordinator.lastCameraToken
        if interactionMode != .replay, routesChanged || selectionChanged || cameraTokenChanged {
            // First mount already framed in makeUIView; animate subsequent zooms only.
            let animated = coordinator.hasPresentedCamera && (selectionChanged || cameraTokenChanged)
            coordinator.frameCamera(
                routes: routes,
                tickets: tickets,
                selectedTicketId: selectedTicketId,
                animated: animated,
                on: map
            )
            coordinator.hasPresentedCamera = true
            coordinator.lastCameraToken = cameraToken
        }

        coordinator.updateReplay(replayProgress, on: map)
    }

    static func signature(for routes: [FlightRoutePair]) -> String {
        routes.map { "\($0.originIata)-\($0.destinationIata)" }.joined(separator: "|")
    }

    final class Coordinator: NSObject, MKMapViewDelegate {
        weak var mapView: MKMapView?
        var routesSignature: String = ""
        var selectedTicketId: String?
        var lastCameraToken: Int = -1
        var hasPresentedCamera = false
        private var airplaneAnnotation: AirplaneAnnotation?
        private var trailOverlay: ReplayTrailOverlay?
        private var trailTicketId: String?
        private var cachedGeodesics: [String: [CLLocationCoordinate2D]] = [:]

        func applyInteractionMode(_ mode: FlightGlobeInteractionMode, on map: MKMapView) {
            let interactive = mode == .interactive
            map.isScrollEnabled = interactive
            map.isZoomEnabled = interactive
            map.isRotateEnabled = interactive
            map.isPitchEnabled = interactive
            // Preview: parent ScrollView owns pans; overlay buttons handle taps.
            // Replay: programmatic camera only.
            map.isUserInteractionEnabled = interactive
        }

        /// Full install when the filtered route set changes.
        func installRoutes(
            routes: [FlightRoutePair],
            tickets: [FlightTicket],
            selectedTicketId: String?,
            on map: MKMapView
        ) {
            self.routesSignature = FlightGlobeMapView.signature(for: routes)
            self.selectedTicketId = selectedTicketId

            map.removeOverlays(map.overlays.filter { !($0 is ReplayTrailOverlay) })
            map.removeAnnotations(map.annotations.filter { !($0 is AirplaneAnnotation) })

            let selected = tickets.first { $0.id == selectedTicketId }
            let selectedKey = Self.routeKey(for: selected)

            for route in routes {
                let key = "\(route.originIata.uppercased())|\(route.destinationIata.uppercased())"
                let isSelected = selectedKey == key
                let isDimmed = selectedTicketId != nil && !isSelected
                let origin = CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon)
                let dest = CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon)
                let matchingTicket = tickets.first {
                    $0.originIata.uppercased() == route.originIata.uppercased()
                        && $0.destinationIata.uppercased() == route.destinationIata.uppercased()
                }
                let overlay = FlightArcOverlay(
                    origin: origin,
                    destination: dest,
                    routeKey: key,
                    ticketId: matchingTicket?.id,
                    isSelected: isSelected,
                    isDimmed: isDimmed
                )
                map.addOverlay(overlay, level: .aboveRoads)
            }

            var seen = Set<String>()
            for route in routes {
                let ends: [(String, Double, Double)] = [
                    (route.originIata, route.originLat, route.originLon),
                    (route.destinationIata, route.destLat, route.destLon),
                ]
                for end in ends {
                    let code = end.0.uppercased()
                    if !seen.insert(code).inserted { continue }
                    let highlighted = Self.airportHighlighted(
                        code: code,
                        selected: selected,
                        hasSelection: selectedTicketId != nil
                    )
                    let annotation = AirportAnnotation(
                        iata: code,
                        coordinate: CLLocationCoordinate2D(latitude: end.1, longitude: end.2),
                        isHighlighted: highlighted
                    )
                    map.addAnnotation(annotation)
                }
            }
        }

        /// In-place highlight update — no overlay/annotation teardown during camera zoom.
        func applySelectionHighlight(
            selectedTicketId: String?,
            tickets: [FlightTicket],
            on map: MKMapView
        ) {
            self.selectedTicketId = selectedTicketId
            let selected = tickets.first { $0.id == selectedTicketId }
            let selectedKey = Self.routeKey(for: selected)

            for case let arc as FlightArcOverlay in map.overlays {
                let isSelected = selectedKey == arc.routeKey
                let isDimmed = selectedTicketId != nil && !isSelected
                guard arc.isSelected != isSelected || arc.isDimmed != isDimmed else { continue }
                arc.isSelected = isSelected
                arc.isDimmed = isDimmed
                if let renderer = map.renderer(for: arc) as? GoldGlowArcRenderer {
                    // Geometry unchanged — redraw styles only (do not invalidatePath).
                    renderer.setNeedsDisplay()
                }
            }

            for annotation in map.annotations {
                guard let airport = annotation as? AirportAnnotation else { continue }
                let highlighted = Self.airportHighlighted(
                    code: airport.iata,
                    selected: selected,
                    hasSelection: selectedTicketId != nil
                )
                guard airport.isHighlighted != highlighted else { continue }
                airport.isHighlighted = highlighted
                if let view = map.view(for: airport) as? AirportAnnotationView {
                    view.apply(airport)
                }
            }
        }

        private static func routeKey(for ticket: FlightTicket?) -> String? {
            guard let ticket else { return nil }
            return "\(ticket.originIata.uppercased())|\(ticket.destinationIata.uppercased())"
        }

        private static func airportHighlighted(
            code: String,
            selected: FlightTicket?,
            hasSelection: Bool
        ) -> Bool {
            guard hasSelection, let selected else { return true }
            return code == selected.originIata.uppercased()
                || code == selected.destinationIata.uppercased()
        }

        func frameCamera(
            routes: [FlightRoutePair],
            tickets: [FlightTicket],
            selectedTicketId: String?,
            animated: Bool,
            on map: MKMapView
        ) {
            let selected = tickets.first { $0.id == selectedTicketId }
            let camera: MKMapCamera
            if let selected,
               let originRoute = routes.first(where: {
                   $0.originIata.uppercased() == selected.originIata.uppercased()
                       && $0.destinationIata.uppercased() == selected.destinationIata.uppercased()
               }) {
                let origin = CLLocationCoordinate2D(latitude: originRoute.originLat, longitude: originRoute.originLon)
                let dest = CLLocationCoordinate2D(latitude: originRoute.destLat, longitude: originRoute.destLon)
                camera = FlightGlobeCamera.cameraFraming(
                    coordinates: [origin, dest],
                    pitch: 46,
                    distanceMultiplier: 1.85,
                    minimumDistance: FlightGlobeCamera.minimumScenicDistance
                )
            } else {
                // Milder pitch keeps horizon tiles happier while spinning.
                camera = FlightGlobeCamera.cameraFraming(routes: routes, pitch: 48)
            }

            // Drive MapKit camera directly — avoid nesting under SwiftUI withAnimation.
            CATransaction.begin()
            CATransaction.setDisableActions(!animated)
            if animated {
                CATransaction.setAnimationDuration(0.55)
                CATransaction.setAnimationTimingFunction(
                    CAMediaTimingFunction(name: .easeInEaseOut)
                )
            }
            map.setCamera(camera, animated: animated)
            CATransaction.commit()
        }

        func updateReplay(_ snapshot: FlightGlobeMapView.ReplayProgressSnapshot?, on map: MKMapView) {
            guard let snapshot else {
                if let airplaneAnnotation {
                    map.removeAnnotation(airplaneAnnotation)
                    self.airplaneAnnotation = nil
                }
                if let trailOverlay {
                    map.removeOverlay(trailOverlay)
                    self.trailOverlay = nil
                }
                trailTicketId = nil
                return
            }

            let key = snapshot.ticketId
            let points: [CLLocationCoordinate2D]
            if let cached = cachedGeodesics[key] {
                points = cached
            } else {
                let sampled = FlightGlobeCamera.geodesicPoints(
                    from: snapshot.origin,
                    to: snapshot.destination,
                    steps: 96
                )
                cachedGeodesics[key] = sampled
                points = sampled
            }

            let illuminatedCount = max(2, Int(round(snapshot.progress * Double(max(points.count - 1, 1)))) + 1)
            let illuminated = Array(points.prefix(illuminatedCount))

            if trailTicketId != key {
                if let trailOverlay {
                    map.removeOverlay(trailOverlay)
                }
                let trail = ReplayTrailOverlay(fullRoute: points, visible: illuminated)
                trailOverlay = trail
                trailTicketId = key
                map.addOverlay(trail, level: .aboveLabels)
            } else if let trailOverlay {
                trailOverlay.update(visible: illuminated)
                if let renderer = map.renderer(for: trailOverlay) as? ReplayTrailRenderer {
                    renderer.invalidatePath()
                    renderer.setNeedsDisplay()
                }
            }

            let pose = FlightGlobeCamera.interpolate(along: points, progress: snapshot.progress)
            if let airplaneAnnotation {
                UIView.performWithoutAnimation {
                    airplaneAnnotation.coordinate = pose.coordinate
                }
                airplaneAnnotation.heading = pose.heading
                if let view = map.view(for: airplaneAnnotation) as? AirplaneAnnotationView {
                    view.apply(heading: pose.heading)
                }
            } else {
                let plane = AirplaneAnnotation(coordinate: pose.coordinate, heading: pose.heading)
                airplaneAnnotation = plane
                map.addAnnotation(plane)
            }

            let look = FlightGlobeCamera.replayCamera(
                origin: snapshot.origin,
                destination: snapshot.destination,
                plane: pose.coordinate,
                heading: pose.heading
            )
            // Smooth follow without diving into terrain.
            map.setCamera(look, animated: false)
        }

        func mapView(_ mapView: MKMapView, rendererFor overlay: MKOverlay) -> MKOverlayRenderer {
            if let arc = overlay as? FlightArcOverlay {
                return GoldGlowArcRenderer(arc: arc)
            }
            if overlay is ReplayTrailOverlay {
                return ReplayTrailRenderer(overlay: overlay)
            }
            return MKOverlayRenderer(overlay: overlay)
        }

        func mapView(_ mapView: MKMapView, viewFor annotation: MKAnnotation) -> MKAnnotationView? {
            if let airport = annotation as? AirportAnnotation {
                let id = "airport-iata"
                let view = (mapView.dequeueReusableAnnotationView(withIdentifier: id) as? AirportAnnotationView)
                    ?? AirportAnnotationView(annotation: airport, reuseIdentifier: id)
                view.annotation = airport
                view.displayPriority = .required
                view.collisionMode = .none
                view.apply(airport)
                return view
            }
            if let plane = annotation as? AirplaneAnnotation {
                let id = "replay-plane"
                let view = (mapView.dequeueReusableAnnotationView(withIdentifier: id) as? AirplaneAnnotationView)
                    ?? AirplaneAnnotationView(annotation: plane, reuseIdentifier: id)
                view.annotation = plane
                view.displayPriority = .required
                view.collisionMode = .none
                view.apply(heading: plane.heading)
                return view
            }
            return nil
        }
    }
}
