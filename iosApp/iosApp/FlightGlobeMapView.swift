import MapKit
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

    static func cameraFraming(
        routes: [FlightRoutePair],
        pitch: CGFloat = 52,
        distanceMultiplier: Double = 1.55
    ) -> MKMapCamera {
        let coords = routes.flatMap { route -> [CLLocationCoordinate2D] in
            [
                CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon),
                CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon),
            ]
        }
        return cameraFraming(coordinates: coords, pitch: pitch, distanceMultiplier: distanceMultiplier)
    }

    static func cameraFraming(
        coordinates: [CLLocationCoordinate2D],
        pitch: CGFloat,
        distanceMultiplier: Double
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
        // Rough meters-per-degree at equator; enough for a globe-like overview.
        let distance = max(spanDeg * 120_000, 1_800_000)

        return MKMapCamera(
            lookingAtCenter: center,
            fromDistance: distance,
            pitch: pitch,
            heading: 0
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
        for (index, coord) in coords.enumerated() {
            let mapPoint = MKMapPoint(coord)
            let point = point(for: mapPoint)
            if index == 0 {
                path.move(to: point)
            } else {
                path.addLine(to: point)
            }
        }
        self.path = path
    }

    override func draw(_ mapRect: MKMapRect, zoomScale: MKZoomScale) {
        createPath()
        guard let path else { return }
        guard let context = UIGraphicsGetCurrentContext() else { return }

        let highlighted = arc.isSelected
        let dimmed = arc.isDimmed
        let glowWidth = (highlighted ? 16 : 9) / zoomScale
        let coreWidth = (highlighted ? 3.6 : 2.0) / zoomScale

        let glowAlpha: CGFloat = dimmed ? 0.10 : (highlighted ? 0.55 : 0.38)
        let coreAlpha: CGFloat = dimmed ? 0.22 : 1.0
        let core = highlighted ? FlightGlobeCamera.brightGold : FlightGlobeCamera.brass

        context.saveGState()
        context.setLineCap(.round)
        context.setLineJoin(.round)

        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brass.withAlphaComponent(glowAlpha).cgColor)
        context.setLineWidth(glowWidth)
        context.setShadow(
            offset: .zero,
            blur: (highlighted ? 10 : 6) / zoomScale,
            color: FlightGlobeCamera.brass.withAlphaComponent(dimmed ? 0.08 : 0.45).cgColor
        )
        context.strokePath()

        context.setShadow(offset: .zero, blur: 0, color: nil)
        context.addPath(path)
        context.setStrokeColor(core.withAlphaComponent(coreAlpha).cgColor)
        context.setLineWidth(coreWidth)
        context.strokePath()
        context.restoreGState()
    }
}

/// Progressive trail used during yearly replay (illuminates as the plane flies).
final class ReplayTrailOverlay: NSObject, MKOverlay {
    private(set) var polyline: MKPolyline
    var coordinate: CLLocationCoordinate2D { polyline.coordinate }
    var boundingMapRect: MKMapRect { polyline.boundingMapRect }

    init(coordinates: [CLLocationCoordinate2D]) {
        if coordinates.isEmpty {
            self.polyline = MKPolyline(coordinates: [], count: 0)
        } else {
            var coords = coordinates
            self.polyline = MKPolyline(coordinates: &coords, count: coords.count)
        }
    }

    func update(coordinates: [CLLocationCoordinate2D]) {
        if coordinates.isEmpty {
            polyline = MKPolyline(coordinates: [], count: 0)
        } else {
            var coords = coordinates
            polyline = MKPolyline(coordinates: &coords, count: coords.count)
        }
    }
}

final class ReplayTrailRenderer: MKOverlayPathRenderer {
    override func createPath() {
        guard let trail = overlay as? ReplayTrailOverlay else { return }
        let polyline = trail.polyline
        let path = CGMutablePath()
        let pointCount = polyline.pointCount
        guard pointCount > 0 else {
            self.path = path
            return
        }
        var coords = [CLLocationCoordinate2D](repeating: kCLLocationCoordinate2DInvalid, count: pointCount)
        polyline.getCoordinates(&coords, range: NSRange(location: 0, length: pointCount))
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

    override func draw(_ mapRect: MKMapRect, zoomScale: MKZoomScale) {
        createPath()
        guard let path else { return }
        guard let context = UIGraphicsGetCurrentContext() else { return }
        context.saveGState()
        context.setLineCap(.round)
        context.setLineJoin(.round)
        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brass.withAlphaComponent(0.5).cgColor)
        context.setLineWidth(12 / zoomScale)
        context.setShadow(offset: .zero, blur: 8 / zoomScale, color: FlightGlobeCamera.brass.withAlphaComponent(0.55).cgColor)
        context.strokePath()
        context.setShadow(offset: .zero, blur: 0, color: nil)
        context.addPath(path)
        context.setStrokeColor(FlightGlobeCamera.brightGold.cgColor)
        context.setLineWidth(3.2 / zoomScale)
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
    private let dot = UIView()
    private let label = UILabel()

    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        clusteringIdentifier = nil
        canShowCallout = false
        centerOffset = CGPoint(x: 10, y: -8)

        dot.translatesAutoresizingMaskIntoConstraints = false
        dot.layer.cornerRadius = 4
        dot.backgroundColor = FlightGlobeCamera.brightGold
        dot.layer.shadowColor = FlightGlobeCamera.brass.cgColor
        dot.layer.shadowOpacity = 0.9
        dot.layer.shadowRadius = 4
        dot.layer.shadowOffset = .zero

        label.translatesAutoresizingMaskIntoConstraints = false
        label.font = .monospacedSystemFont(ofSize: 11, weight: .bold)
        label.textColor = .white
        label.layer.shadowColor = UIColor.black.cgColor
        label.layer.shadowOpacity = 0.85
        label.layer.shadowRadius = 2
        label.layer.shadowOffset = CGSize(width: 0, height: 1)

        addSubview(dot)
        addSubview(label)
        NSLayoutConstraint.activate([
            dot.widthAnchor.constraint(equalToConstant: 8),
            dot.heightAnchor.constraint(equalToConstant: 8),
            dot.leadingAnchor.constraint(equalTo: leadingAnchor),
            dot.centerYAnchor.constraint(equalTo: centerYAnchor),
            label.leadingAnchor.constraint(equalTo: dot.trailingAnchor, constant: 4),
            label.centerYAnchor.constraint(equalTo: centerYAnchor),
            label.trailingAnchor.constraint(equalTo: trailingAnchor),
            topAnchor.constraint(equalTo: label.topAnchor),
            bottomAnchor.constraint(equalTo: label.bottomAnchor),
        ])
        frame = CGRect(x: 0, y: 0, width: 52, height: 18)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func apply(_ annotation: AirportAnnotation) {
        label.text = annotation.iata
        let highlighted = annotation.isHighlighted
        let scale: CGFloat = highlighted ? 1.15 : 1.0
        dot.transform = CGAffineTransform(scaleX: scale, y: scale)
        alpha = highlighted ? 1.0 : 0.92
        label.alpha = highlighted ? 1.0 : 0.88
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
    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        canShowCallout = false
        let config = UIImage.SymbolConfiguration(pointSize: 22, weight: .bold)
        image = UIImage(systemName: "airplane", withConfiguration: config)?
            .withTintColor(FlightGlobeCamera.brightGold, renderingMode: .alwaysOriginal)
        centerOffset = .zero
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func apply(heading: CLLocationDirection) {
        // SF Symbol airplane points up-right (~45°); rotate so nose follows route heading.
        transform = CGAffineTransform(rotationAngle: CGFloat((heading - 45) * .pi / 180))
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

        let config = MKImageryMapConfiguration(elevationStyle: .realistic)
        map.preferredConfiguration = config

        context.coordinator.mapView = map
        context.coordinator.applyInteractionMode(interactionMode, on: map)
        context.coordinator.rebuildOverlays(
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
        return map
    }

    func updateUIView(_ map: MKMapView, context: Context) {
        let coordinator = context.coordinator
        coordinator.applyInteractionMode(interactionMode, on: map)

        let routesChanged = coordinator.routesSignature != Self.signature(for: routes)
        let selectionChanged = coordinator.selectedTicketId != selectedTicketId
        if routesChanged || selectionChanged {
            coordinator.rebuildOverlays(
                routes: routes,
                tickets: tickets,
                selectedTicketId: selectedTicketId,
                on: map
            )
        }

        if cameraToken != coordinator.lastCameraToken || routesChanged || selectionChanged {
            if interactionMode != .replay {
                coordinator.frameCamera(
                    routes: routes,
                    tickets: tickets,
                    selectedTicketId: selectedTicketId,
                    animated: true,
                    on: map
                )
            }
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
        private var airplaneAnnotation: AirplaneAnnotation?
        private var trailOverlay: ReplayTrailOverlay?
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

        func rebuildOverlays(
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
            let selectedKey = selected.map {
                "\($0.originIata.uppercased())|\($0.destinationIata.uppercased())"
            }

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
                    let highlighted = selected.map {
                        code == $0.originIata.uppercased() || code == $0.destinationIata.uppercased()
                    } ?? true
                    let annotation = AirportAnnotation(
                        iata: code,
                        coordinate: CLLocationCoordinate2D(latitude: end.1, longitude: end.2),
                        isHighlighted: selectedTicketId == nil || highlighted
                    )
                    map.addAnnotation(annotation)
                }
            }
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
                    pitch: 58,
                    distanceMultiplier: 1.4
                )
            } else {
                camera = FlightGlobeCamera.cameraFraming(routes: routes, pitch: 52)
            }
            map.setCamera(camera, animated: animated)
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
                    steps: 80
                )
                cachedGeodesics[key] = sampled
                points = sampled
            }

            let illuminatedCount = max(2, Int(round(snapshot.progress * Double(max(points.count - 1, 1)))) + 1)
            let illuminated = Array(points.prefix(illuminatedCount))

            if let trailOverlay {
                map.removeOverlay(trailOverlay)
                trailOverlay.update(coordinates: illuminated)
                map.addOverlay(trailOverlay, level: .aboveRoads)
            } else {
                let trail = ReplayTrailOverlay(coordinates: illuminated)
                trailOverlay = trail
                map.addOverlay(trail, level: .aboveRoads)
            }

            let pose = FlightGlobeCamera.interpolate(along: points, progress: snapshot.progress)
            if let airplaneAnnotation {
                airplaneAnnotation.coordinate = pose.coordinate
                airplaneAnnotation.heading = pose.heading
                if let view = map.view(for: airplaneAnnotation) as? AirplaneAnnotationView {
                    view.apply(heading: pose.heading)
                }
            } else {
                let plane = AirplaneAnnotation(coordinate: pose.coordinate, heading: pose.heading)
                airplaneAnnotation = plane
                map.addAnnotation(plane)
            }

            let look = MKMapCamera(
                lookingAtCenter: pose.coordinate,
                fromDistance: 2_400_000,
                pitch: 62,
                heading: pose.heading
            )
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
                view.apply(airport)
                return view
            }
            if let plane = annotation as? AirplaneAnnotation {
                let id = "replay-plane"
                let view = (mapView.dequeueReusableAnnotationView(withIdentifier: id) as? AirplaneAnnotationView)
                    ?? AirplaneAnnotationView(annotation: plane, reuseIdentifier: id)
                view.annotation = plane
                view.apply(heading: plane.heading)
                return view
            }
            return nil
        }
    }
}
