import CoreLocation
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
    static let planeGold = UIColor(red: 0.961, green: 0.824, blue: 0.420, alpha: 1) // #F5D26B
    static let spaceBlack = UIColor(red: 0.020, green: 0.031, blue: 0.078, alpha: 1) // #050814

    /// Floor so realistic-elevation cameras stay above terrain / tile edges.
    static let minimumScenicDistance: CLLocationDistance = 5_800_000
    /// Chase floor — stay in the global satellite LOD tier (avoids grey uncached tiles).
    static let minimumReplayDistance: CLLocationDistance = 5_600_000
    static let chaseDistanceNear: CLLocationDistance = 5_800_000
    static let chaseDistanceFar: CLLocationDistance = 7_600_000
    static let chasePitch: CGFloat = 48
    /// Look-ahead along the geodesic so the plane sits slightly below frame center.
    static let chaseLookAhead: Double = 0.04
    /// Peak mid-glide altitude multiplier (≈ +28%) so MapKit stays on cached globe LODs.
    static let legTransitionAltitudeBoost: Double = 0.28
    /// Wall-clock leg glide — must be time-based (ProMotion 120 Hz makes frame counts too fast).
    static let legGlideDuration: CFTimeInterval = 0.85
    static let selectionFlyDuration: TimeInterval = 0.70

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

    /// True chase camera: center on the plane (or a slight geodesic look-ahead),
    /// altitude adapts to leg length with a gentle mid-cruise arc, pitch ~50°.
    static func replayCamera(
        origin: CLLocationCoordinate2D,
        destination: CLLocationCoordinate2D,
        lookAt: CLLocationCoordinate2D,
        heading: CLLocationDirection,
        progress: Double
    ) -> MKMapCamera {
        let legMeters = greatCircleMeters(from: origin, to: destination)
        let distance = chaseDistance(legMeters: legMeters, progress: progress)
        let pitch = chasePitch + CGFloat(sin(min(max(progress, 0), 1) * .pi) * 4) // 48°…52° mid-cruise
        return MKMapCamera(
            lookingAtCenter: lookAt,
            fromDistance: distance,
            pitch: pitch,
            heading: heading
        )
    }

    /// Map short hops near, long-haul farther; bump altitude slightly mid-cruise.
    static func chaseDistance(legMeters: CLLocationDistance, progress: Double) -> CLLocationDistance {
        // ~500 km → near chase; ~10_000 km+ → far chase.
        let spanT = min(max((legMeters - 500_000) / 9_500_000, 0), 1)
        let base = chaseDistanceNear + (chaseDistanceFar - chaseDistanceNear) * spanT
        let midArc = sin(min(max(progress, 0), 1) * .pi) * 0.07
        return max(minimumReplayDistance, base * (1 + midArc))
    }

    static func greatCircleMeters(from: CLLocationCoordinate2D, to: CLLocationCoordinate2D) -> CLLocationDistance {
        let a = CLLocation(latitude: from.latitude, longitude: from.longitude)
        let b = CLLocation(latitude: to.latitude, longitude: to.longitude)
        return a.distance(from: b)
    }

    /// Shortest signed delta in degrees, in (-180, 180].
    static func shortestAngleDelta(from: CLLocationDirection, to: CLLocationDirection) -> CLLocationDirection {
        ((to - from + 540).truncatingRemainder(dividingBy: 360)) - 180
    }

    static func lerpAngle(from: CLLocationDirection, to: CLLocationDirection, t: Double) -> CLLocationDirection {
        let clamped = min(max(t, 0), 1)
        let next = from + shortestAngleDelta(from: from, to: to) * clamped
        return (next + 360).truncatingRemainder(dividingBy: 360)
    }

    static func lerpCoordinate(
        from: CLLocationCoordinate2D,
        to: CLLocationCoordinate2D,
        t: Double
    ) -> CLLocationCoordinate2D {
        let clamped = min(max(t, 0), 1)
        let lat = from.latitude + (to.latitude - from.latitude) * clamped
        var dLon = to.longitude - from.longitude
        if dLon > 180 { dLon -= 360 }
        if dLon < -180 { dLon += 360 }
        var lon = from.longitude + dLon * clamped
        if lon > 180 { lon -= 360 }
        if lon < -180 { lon += 360 }
        return CLLocationCoordinate2D(latitude: lat, longitude: lon)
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

// MARK: - GPU Stock Polyline Metadata
// Never subclass MKGeodesicPolyline / MKPolyline (ObjC class clusters) with Swift stored
// properties — that crashes. Keep plain MapKit overlays + side metadata instead.

enum PolylineRole {
    case glow
    case core
}

struct RoutePolylineStyle {
    let routeKey: String
    let role: PolylineRole
    var isSelected: Bool
    var isDimmed: Bool
}

struct TrailPolylineStyle {
    let role: PolylineRole
}

enum PolylineStyle {
    static func apply(to renderer: MKPolylineRenderer, style: RoutePolylineStyle) {
        renderer.lineCap = .round
        renderer.lineJoin = .round
        switch style.role {
        case .glow:
            renderer.lineWidth = style.isSelected ? 10 : 6
            renderer.strokeColor = FlightGlobeCamera.brass.withAlphaComponent(
                style.isDimmed ? 0.08 : (style.isSelected ? 0.36 : 0.28)
            )
        case .core:
            renderer.lineWidth = style.isSelected ? 3.2 : 2.0
            let base = style.isSelected ? FlightGlobeCamera.brightGold : FlightGlobeCamera.brass
            renderer.strokeColor = base.withAlphaComponent(style.isDimmed ? 0.20 : 1.0)
        }
    }

    static func apply(to renderer: MKPolylineRenderer, trail: TrailPolylineStyle) {
        renderer.lineCap = .round
        renderer.lineJoin = .round
        switch trail.role {
        case .glow:
            renderer.lineWidth = 10
            renderer.strokeColor = FlightGlobeCamera.brass.withAlphaComponent(0.40)
        case .core:
            renderer.lineWidth = 3.2
            renderer.strokeColor = FlightGlobeCamera.brightGold
        }
    }

    static func makeGeodesic(from: CLLocationCoordinate2D, to: CLLocationCoordinate2D) -> MKGeodesicPolyline {
        var coords = [from, to]
        return MKGeodesicPolyline(coordinates: &coords, count: coords.count)
    }

    static func makePolyline(coordinates: [CLLocationCoordinate2D]) -> MKPolyline {
        var coords = coordinates
        return MKPolyline(coordinates: &coords, count: coords.count)
    }
}

// MARK: - Airport / Airplane Art (pre-rasterized)

enum AirportAnnotationArt {
    private static var cache: [String: UIImage] = [:]

    static func image(iata: String, highlighted: Bool) -> UIImage {
        let key = "\(iata)-\(highlighted ? "h" : "n")"
        if let cached = cache[key] { return cached }

        let size = CGSize(width: 58, height: 20)
        let image = UIGraphicsImageRenderer(size: size).image { ctx in
            let cg = ctx.cgContext
            let dotRect = CGRect(x: 0, y: 5, width: 10, height: 10)
            cg.setFillColor(FlightGlobeCamera.brightGold.cgColor)
            cg.fillEllipse(in: dotRect)
            cg.setStrokeColor(UIColor.white.withAlphaComponent(0.55).cgColor)
            cg.setLineWidth(1)
            cg.strokeEllipse(in: dotRect.insetBy(dx: 0.5, dy: 0.5))

            let attrs: [NSAttributedString.Key: Any] = [
                .font: UIFont.monospacedSystemFont(ofSize: 12, weight: .bold),
                .foregroundColor: UIColor.white,
            ]
            let text = iata as NSString
            text.draw(at: CGPoint(x: 14, y: 2), withAttributes: attrs)
        }
        cache[key] = image
        return image
    }
}

enum AirplaneAnnotationArt {
    private static var cached: UIImage?

    /// Pre-rasterized glyph with the nose pointing **north / up** (SF Symbol `airplane` is east by default).
    static func image() -> UIImage {
        if let cached { return cached }
        let size = CGSize(width: 44, height: 44)
        let image = UIGraphicsImageRenderer(size: size).image { ctx in
            let cg = ctx.cgContext
            let circle = CGRect(x: 2, y: 2, width: 40, height: 40)
            cg.setFillColor(UIColor.black.withAlphaComponent(0.40).cgColor)
            cg.fillEllipse(in: circle)
            cg.setStrokeColor(FlightGlobeCamera.planeGold.cgColor)
            cg.setLineWidth(1.5)
            cg.strokeEllipse(in: circle.insetBy(dx: 0.75, dy: 0.75))

            let config = UIImage.SymbolConfiguration(pointSize: 18, weight: .bold)
            if let symbol = UIImage(systemName: "airplane", withConfiguration: config)?
                .withTintColor(FlightGlobeCamera.planeGold, renderingMode: .alwaysOriginal) {
                let symbolSize = symbol.size
                // Rotate −90° so the east-pointing SF Symbol noses straight up (north).
                cg.saveGState()
                cg.translateBy(x: size.width / 2, y: size.height / 2)
                cg.rotate(by: -.pi / 2)
                symbol.draw(at: CGPoint(x: -symbolSize.width / 2, y: -symbolSize.height / 2))
                cg.restoreGState()
            }
        }
        cached = image
        return image
    }
}

// MARK: - Annotations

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
    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        clusteringIdentifier = nil
        canShowCallout = false
        displayPriority = .required
        collisionMode = .none
        zPriority = .max
        centerOffset = CGPoint(x: 18, y: -6)
        // Pre-rasterized image — no live shadows during pan/zoom.
        layer.shouldRasterize = true
        layer.rasterizationScale = UIScreen.main.scale
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func apply(_ annotation: AirportAnnotation) {
        image = AirportAnnotationArt.image(iata: annotation.iata, highlighted: annotation.isHighlighted)
        alpha = annotation.isHighlighted ? 1.0 : 0.92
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
    /// MapKit resets `MKAnnotationView.transform` when `coordinate` moves — rotate a child instead.
    private let planeImageView = UIImageView(image: AirplaneAnnotationArt.image())
    /// Radians clockwise from screen-up; re-applied in `layoutSubviews` so layout never drops it.
    private var noseRotationRadians: CGFloat = 0

    override init(annotation: MKAnnotation?, reuseIdentifier: String?) {
        super.init(annotation: annotation, reuseIdentifier: reuseIdentifier)
        canShowCallout = false
        displayPriority = .required
        collisionMode = .none
        zPriority = .max
        centerOffset = .zero
        backgroundColor = .clear
        // Keep `image` nil so MapKit doesn't own / reset the glyph transform.
        image = nil
        planeImageView.contentMode = .center
        planeImageView.isUserInteractionEnabled = false
        planeImageView.backgroundColor = .clear
        addSubview(planeImageView)
        let size = AirplaneAnnotationArt.image().size
        bounds = CGRect(origin: .zero, size: size)
        planeImageView.bounds = bounds
        planeImageView.center = CGPoint(x: bounds.midX, y: bounds.midY)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func prepareForReuse() {
        super.prepareForReuse()
        noseRotationRadians = 0
        planeImageView.transform = .identity
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        // bounds/center (not frame) so we don't clobber transform; then re-assert rotation.
        planeImageView.bounds = CGRect(origin: .zero, size: bounds.size)
        planeImageView.center = CGPoint(x: bounds.midX, y: bounds.midY)
        planeImageView.transform = CGAffineTransform(rotationAngle: noseRotationRadians)
    }

    /// Nose is baked pointing north/up. Rotate by geographic bearing `H` minus camera heading `C`.
    /// On a north-up globe (`C ≈ 0`): East=90°, North=0°, West=270°, NW=315°.
    func apply(heading planeHeading: CLLocationDirection, cameraHeading: CLLocationDirection) {
        let screenDegrees = planeHeading - cameraHeading
        noseRotationRadians = CGFloat(screenDegrees * .pi / 180)
        planeImageView.transform = CGAffineTransform(rotationAngle: noseRotationRadians)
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
    /// Fade map in after first satellite render (expanded sheet).
    var fadeInWhenReady: Bool = false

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
        map.backgroundColor = FlightGlobeCamera.spaceBlack
        map.cameraZoomRange = MKMapView.CameraZoomRange(
            minCenterCoordinateDistance: 900_000,
            maxCenterCoordinateDistance: 22_000_000
        )

        let config = MKImageryMapConfiguration(elevationStyle: .realistic)
        map.preferredConfiguration = config

        context.coordinator.mapView = map
        context.coordinator.fadeInWhenReady = fadeInWhenReady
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

        if fadeInWhenReady {
            map.alpha = 0
            context.coordinator.awaitingFirstRender = true
            context.coordinator.scheduleRenderFallback(on: map)
        }

        return map
    }

    func updateUIView(_ map: MKMapView, context: Context) {
        let coordinator = context.coordinator
        coordinator.fadeInWhenReady = fadeInWhenReady
        coordinator.applyInteractionMode(interactionMode, on: map)

        let routesChanged = coordinator.routesSignature != Self.signature(for: routes)
        let selectionChanged = coordinator.selectedTicketId != selectedTicketId

        if routesChanged {
            coordinator.installRoutes(
                routes: routes,
                tickets: tickets,
                selectedTicketId: selectedTicketId,
                on: map
            )
        } else if selectionChanged {
            coordinator.applySelectionHighlight(
                selectedTicketId: selectedTicketId,
                tickets: tickets,
                on: map
            )
        }

        let cameraTokenChanged = cameraToken != coordinator.lastCameraToken
        if interactionMode != .replay, routesChanged || selectionChanged || cameraTokenChanged {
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
        } else if interactionMode == .replay, cameraTokenChanged {
            // Prev/Next/Restart — accelerate chase blend without snapping.
            coordinator.noteReplayCameraJump()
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
        var fadeInWhenReady = false
        var awaitingFirstRender = false
        private var airplaneAnnotation: AirplaneAnnotation?
        /// Retained so we can rotate every tick even when `map.view(for:)` is briefly nil.
        private weak var airplaneView: AirplaneAnnotationView?
        private var trailGlow: MKPolyline?
        private var trailCore: MKPolyline?
        private var trailTicketId: String?
        private var lastTrailPointCount: Int = 0
        private var cachedGeodesics: [String: [CLLocationCoordinate2D]] = [:]
        private var renderFallbackWorkItem: DispatchWorkItem?
        /// Style metadata for plain MapKit polylines (never store on MKPolyline subclasses).
        private var routeStyles: [ObjectIdentifier: RoutePolylineStyle] = [:]
        private var trailStyles: [ObjectIdentifier: TrailPolylineStyle] = [:]

        // Chase-camera smoothing (kept on Coordinator — lightweight, no per-frame allocs).
        private var chaseCenter: CLLocationCoordinate2D?
        private var chaseDistance: CLLocationDistance?
        private var chaseHeading: CLLocationDirection?
        private var chasePitch: CGFloat?
        private var chaseTicketId: String?
        private var lastChaseProgress: Double = 0
        /// Elevated blend for a few frames after scrub snaps / camera-token jumps.
        private var chaseCatchUpFrames: Int = 0
        /// Time-based display-link glide between legs (ProMotion-safe; not frame-counted).
        private var legGlideLink: CADisplayLink?
        private var isLegGliding = false
        private var legGlideStartTime: CFTimeInterval = 0
        private var legGlideStartCenter: CLLocationCoordinate2D?
        private var legGlideStartDistance: CLLocationDistance?
        private var legGlideStartPitch: CGFloat?
        private var legGlideEndCamera: MKMapCamera?

        deinit {
            legGlideLink?.invalidate()
        }

        func noteReplayCameraJump() {
            // Scrub / Prev / Next — responsive catch-up only (leg glides use startLegGlide).
            guard !isLegGliding else { return }
            chaseCatchUpFrames = max(chaseCatchUpFrames, 12)
        }

        func applyInteractionMode(_ mode: FlightGlobeInteractionMode, on map: MKMapView) {
            switch mode {
            case .interactive:
                map.isScrollEnabled = true
                map.isZoomEnabled = true
                map.isRotateEnabled = true
                map.isPitchEnabled = true
                map.isUserInteractionEnabled = true
            case .replay:
                // MapKit clamps camera.heading to 0° when isRotateEnabled is false (and
                // similarly clamps pitch when isPitchEnabled is false) — even for
                // programmatic camera updates. Keep rotate/pitch/scroll/zoom ON and
                // block user gestures via isUserInteractionEnabled instead.
                map.isScrollEnabled = true
                map.isZoomEnabled = true
                map.isRotateEnabled = true
                map.isPitchEnabled = true
                map.isUserInteractionEnabled = false
            case .preview:
                map.isScrollEnabled = false
                map.isZoomEnabled = false
                map.isRotateEnabled = false
                map.isPitchEnabled = false
                map.isUserInteractionEnabled = false
            }
        }

        func scheduleRenderFallback(on map: MKMapView) {
            renderFallbackWorkItem?.cancel()
            let work = DispatchWorkItem { [weak self, weak map] in
                guard let self, let map, self.awaitingFirstRender else { return }
                self.revealMap(map)
            }
            renderFallbackWorkItem = work
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.6, execute: work)
        }

        private func revealMap(_ map: MKMapView) {
            guard awaitingFirstRender else { return }
            awaitingFirstRender = false
            renderFallbackWorkItem?.cancel()
            renderFallbackWorkItem = nil
            UIView.animate(
                withDuration: 0.35,
                delay: 0,
                options: [.curveEaseOut, .allowUserInteraction]
            ) {
                map.alpha = 1
            }
        }

        func installRoutes(
            routes: [FlightRoutePair],
            tickets: [FlightTicket],
            selectedTicketId: String?,
            on map: MKMapView
        ) {
            self.routesSignature = FlightGlobeMapView.signature(for: routes)
            self.selectedTicketId = selectedTicketId

            // Remove route overlays only; keep replay trail overlays if present.
            let trailIds = Set(
                [trailGlow, trailCore].compactMap { $0 }.map { ObjectIdentifier($0 as AnyObject) }
            )
            let routeOverlays = map.overlays.filter { overlay in
                !trailIds.contains(ObjectIdentifier(overlay as AnyObject))
            }
            if !routeOverlays.isEmpty {
                map.removeOverlays(routeOverlays)
            }
            for overlay in routeOverlays {
                routeStyles.removeValue(forKey: ObjectIdentifier(overlay as AnyObject))
            }

            map.removeAnnotations(map.annotations.filter { !($0 is AirplaneAnnotation) })

            let selected = tickets.first { $0.id == selectedTicketId }
            let selectedKey = Self.routeKey(for: selected)

            for route in routes {
                let key = "\(route.originIata.uppercased())|\(route.destinationIata.uppercased())"
                let isSelected = selectedKey == key
                let isDimmed = selectedTicketId != nil && !isSelected
                let origin = CLLocationCoordinate2D(latitude: route.originLat, longitude: route.originLon)
                let dest = CLLocationCoordinate2D(latitude: route.destLat, longitude: route.destLon)

                let glow = PolylineStyle.makeGeodesic(from: origin, to: dest)
                let core = PolylineStyle.makeGeodesic(from: origin, to: dest)
                routeStyles[ObjectIdentifier(glow)] = RoutePolylineStyle(
                    routeKey: key,
                    role: .glow,
                    isSelected: isSelected,
                    isDimmed: isDimmed
                )
                routeStyles[ObjectIdentifier(core)] = RoutePolylineStyle(
                    routeKey: key,
                    role: .core,
                    isSelected: isSelected,
                    isDimmed: isDimmed
                )
                // Glow under core — both use MapKit Metal polyline renderer.
                map.addOverlay(glow, level: .aboveRoads)
                map.addOverlay(core, level: .aboveRoads)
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
                    map.addAnnotation(
                        AirportAnnotation(
                            iata: code,
                            coordinate: CLLocationCoordinate2D(latitude: end.1, longitude: end.2),
                            isHighlighted: highlighted
                        )
                    )
                }
            }
        }

        func applySelectionHighlight(
            selectedTicketId: String?,
            tickets: [FlightTicket],
            on map: MKMapView
        ) {
            self.selectedTicketId = selectedTicketId
            let selected = tickets.first { $0.id == selectedTicketId }
            let selectedKey = Self.routeKey(for: selected)

            for overlay in map.overlays {
                let id = ObjectIdentifier(overlay as AnyObject)
                guard var style = routeStyles[id] else { continue }
                let isSelected = selectedKey == style.routeKey
                let isDimmed = selectedTicketId != nil && !isSelected
                guard style.isSelected != isSelected || style.isDimmed != isDimmed else { continue }
                style.isSelected = isSelected
                style.isDimmed = isDimmed
                routeStyles[id] = style
                if let renderer = map.renderer(for: overlay) as? MKPolylineRenderer {
                    PolylineStyle.apply(to: renderer, style: style)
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
                camera = FlightGlobeCamera.cameraFraming(routes: routes, pitch: 48)
            }

            if animated {
                // Ease-in-out glide (~0.7s) — native Metal camera interpolation.
                UIView.animate(
                    withDuration: FlightGlobeCamera.selectionFlyDuration,
                    delay: 0,
                    options: [.curveEaseInOut, .allowUserInteraction, .beginFromCurrentState]
                ) {
                    map.camera = camera
                }
            } else {
                map.camera = camera
            }
        }

        func updateReplay(_ snapshot: FlightGlobeMapView.ReplayProgressSnapshot?, on map: MKMapView) {
            guard let snapshot else {
                if let airplaneAnnotation {
                    map.removeAnnotation(airplaneAnnotation)
                    self.airplaneAnnotation = nil
                    self.airplaneView = nil
                }
                clearTrail(on: map)
                trailTicketId = nil
                resetChaseSmoothing()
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
            // Throttle trail overlay swaps — stock renderer is cheap, remove/add is not free.
            let shouldReplaceTrail = trailTicketId != key
                || illuminated.count - lastTrailPointCount >= 2
                || illuminated.count == points.count
            if shouldReplaceTrail {
                replaceTrail(with: illuminated, ticketId: key, on: map)
                lastTrailPointCount = illuminated.count
            }

            let pose = FlightGlobeCamera.interpolate(along: points, progress: snapshot.progress)
            let lookAheadT = min(snapshot.progress + FlightGlobeCamera.chaseLookAhead, 1)
            let lookAt = FlightGlobeCamera.interpolate(along: points, progress: lookAheadT).coordinate

            let ticketChanged = chaseTicketId != nil && chaseTicketId != key
            let progressJump = abs(snapshot.progress - lastChaseProgress) > 0.12
            if ticketChanged {
                // Never nil out chaseCenter — glide from the previous destination into the new origin.
                let takeoffLook = FlightGlobeCamera.interpolate(along: points, progress: FlightGlobeCamera.chaseLookAhead).coordinate
                let takeoffTarget = FlightGlobeCamera.replayCamera(
                    origin: snapshot.origin,
                    destination: snapshot.destination,
                    lookAt: takeoffLook,
                    heading: pose.heading,
                    progress: 0
                )
                startLegGlide(toward: takeoffTarget, on: map)
            } else if progressJump, !isLegGliding {
                chaseCatchUpFrames = max(chaseCatchUpFrames, 10)
            }
            chaseTicketId = key
            lastChaseProgress = snapshot.progress

            // While the display-link glide owns the camera, do NOT overwrite with chase updates.
            if !isLegGliding {
                let target = FlightGlobeCamera.replayCamera(
                    origin: snapshot.origin,
                    destination: snapshot.destination,
                    lookAt: lookAt,
                    heading: pose.heading,
                    progress: snapshot.progress
                )
                map.camera = smoothChaseCamera(toward: target)
            }

            // Always read the heading MapKit actually applied (may clamp at extreme altitudes).
            let renderedHeading = map.camera.heading
            updateAirplane(pose: pose, cameraHeading: renderedHeading, on: map)
        }

        private func updateAirplane(
            pose: (coordinate: CLLocationCoordinate2D, heading: CLLocationDirection),
            cameraHeading: CLLocationDirection,
            on map: MKMapView
        ) {
            if let airplaneAnnotation {
                UIView.performWithoutAnimation {
                    airplaneAnnotation.coordinate = pose.coordinate
                }
                airplaneAnnotation.heading = pose.heading
                let view = airplaneView ?? (map.view(for: airplaneAnnotation) as? AirplaneAnnotationView)
                if let view {
                    airplaneView = view
                    view.apply(heading: pose.heading, cameraHeading: cameraHeading)
                }
            } else {
                let plane = AirplaneAnnotation(coordinate: pose.coordinate, heading: pose.heading)
                airplaneAnnotation = plane
                map.addAnnotation(plane)
                // View is created synchronously for on-screen annotations in most cases.
                if let view = map.view(for: plane) as? AirplaneAnnotationView {
                    airplaneView = view
                    view.apply(heading: pose.heading, cameraHeading: cameraHeading)
                }
            }
        }

        private func resetChaseSmoothing() {
            stopLegGlide()
            chaseCenter = nil
            chaseDistance = nil
            chaseHeading = nil
            chasePitch = nil
            chaseTicketId = nil
            lastChaseProgress = 0
            chaseCatchUpFrames = 0
        }

        private func startLegGlide(toward target: MKMapCamera, on map: MKMapView) {
            stopLegGlide()
            chaseCatchUpFrames = 0
            // Preserve prior chase pose as the glide start (do not snap).
            legGlideStartCenter = chaseCenter ?? map.camera.centerCoordinate
            legGlideStartDistance = max(
                chaseDistance ?? map.camera.centerCoordinateDistance,
                FlightGlobeCamera.minimumReplayDistance
            )
            legGlideStartPitch = chasePitch ?? map.camera.pitch
            legGlideEndCamera = target
            legGlideStartTime = CACurrentMediaTime()
            isLegGliding = true
            let link = CADisplayLink(target: self, selector: #selector(legGlideTick(_:)))
            link.add(to: .main, forMode: .common)
            legGlideLink = link
            // Apply the first interpolated frame immediately (don't wait for the next vsync).
            legGlideTick(link)
        }

        private func stopLegGlide() {
            legGlideLink?.invalidate()
            legGlideLink = nil
            isLegGliding = false
            legGlideStartTime = 0
            legGlideStartCenter = nil
            legGlideStartDistance = nil
            legGlideStartPitch = nil
            legGlideEndCamera = nil
        }

        @objc func legGlideTick(_ link: CADisplayLink) {
            guard isLegGliding,
                  let map = mapView,
                  let start = legGlideStartCenter,
                  let end = legGlideEndCamera
            else {
                stopLegGlide()
                return
            }

            let rawT = (CACurrentMediaTime() - legGlideStartTime) / FlightGlobeCamera.legGlideDuration
            let t = min(max(rawT, 0), 1)
            let eased = t * t * (3 - 2 * t) // smoothstep ease-in-out

            let center = FlightGlobeCamera.lerpCoordinate(from: start, to: end.centerCoordinate, t: eased)
            let startDistance = legGlideStartDistance ?? end.centerCoordinateDistance
            let baseDistance = startDistance + (end.centerCoordinateDistance - startDistance) * eased
            // Arc +28% at midpoint so MapKit stays on cached lower-LOD globe tiles.
            let midBoost = sin(t * .pi) * FlightGlobeCamera.legTransitionAltitudeBoost
            let distance = max(baseDistance * (1 + midBoost), FlightGlobeCamera.minimumReplayDistance)
            let startPitch = legGlideStartPitch ?? end.pitch
            let pitch = startPitch + (end.pitch - startPitch) * CGFloat(eased)

            let camera = MKMapCamera(
                lookingAtCenter: center,
                fromDistance: distance,
                pitch: pitch,
                heading: 0 // north-up chase
            )
            map.camera = camera

            chaseCenter = center
            chaseDistance = max(baseDistance, FlightGlobeCamera.minimumReplayDistance)
            chasePitch = pitch
            chaseHeading = map.camera.heading

            if t >= 1 {
                chaseCenter = end.centerCoordinate
                chaseDistance = max(end.centerCoordinateDistance, FlightGlobeCamera.minimumReplayDistance)
                chasePitch = end.pitch
                chaseHeading = map.camera.heading
                // Leave isLegGliding true until after this assignment, then clear.
                legGlideLink?.invalidate()
                legGlideLink = nil
                isLegGliding = false
                legGlideStartCenter = nil
                legGlideStartDistance = nil
                legGlideStartPitch = nil
                legGlideEndCamera = nil
            }
        }

        /// Exponential damp of center / distance / heading / pitch toward the chase target.
        private func smoothChaseCamera(toward target: MKMapCamera) -> MKMapCamera {
            let catchingUp = chaseCatchUpFrames > 0
            if catchingUp { chaseCatchUpFrames -= 1 }

            let centerT = catchingUp ? 0.28 : 0.18
            let distanceT = catchingUp ? 0.24 : 0.14
            let headingT = catchingUp ? 0.26 : 0.16
            let pitchT = catchingUp ? 0.26 : 0.18

            let center: CLLocationCoordinate2D
            if let prior = chaseCenter {
                center = FlightGlobeCamera.lerpCoordinate(from: prior, to: target.centerCoordinate, t: centerT)
            } else {
                center = target.centerCoordinate
            }

            let blendedDistance: CLLocationDistance
            if let prior = chaseDistance {
                blendedDistance = prior + (target.centerCoordinateDistance - prior) * distanceT
            } else {
                blendedDistance = target.centerCoordinateDistance
            }
            let storedDistance = max(blendedDistance, FlightGlobeCamera.minimumReplayDistance)

            let heading: CLLocationDirection
            if let prior = chaseHeading {
                heading = FlightGlobeCamera.lerpAngle(from: prior, to: target.heading, t: headingT)
            } else {
                heading = target.heading
            }

            let pitch: CGFloat
            if let prior = chasePitch {
                pitch = prior + (target.pitch - prior) * CGFloat(pitchT)
            } else {
                pitch = target.pitch
            }

            chaseCenter = center
            chaseDistance = storedDistance
            chaseHeading = heading
            chasePitch = pitch

            return MKMapCamera(
                lookingAtCenter: center,
                fromDistance: storedDistance,
                pitch: pitch,
                heading: heading
            )
        }

        private func clearTrail(on map: MKMapView) {
            if let trailGlow {
                trailStyles.removeValue(forKey: ObjectIdentifier(trailGlow))
                map.removeOverlay(trailGlow)
                self.trailGlow = nil
            }
            if let trailCore {
                trailStyles.removeValue(forKey: ObjectIdentifier(trailCore))
                map.removeOverlay(trailCore)
                self.trailCore = nil
            }
        }

        private func replaceTrail(
            with coordinates: [CLLocationCoordinate2D],
            ticketId: String,
            on map: MKMapView
        ) {
            clearTrail(on: map)
            trailTicketId = ticketId
            guard coordinates.count > 1 else { return }
            let glow = PolylineStyle.makePolyline(coordinates: coordinates)
            let core = PolylineStyle.makePolyline(coordinates: coordinates)
            trailStyles[ObjectIdentifier(glow)] = TrailPolylineStyle(role: .glow)
            trailStyles[ObjectIdentifier(core)] = TrailPolylineStyle(role: .core)
            trailGlow = glow
            trailCore = core
            map.addOverlay(glow, level: .aboveLabels)
            map.addOverlay(core, level: .aboveLabels)
        }

        // MARK: MKMapViewDelegate

        func mapView(_ mapView: MKMapView, rendererFor overlay: MKOverlay) -> MKOverlayRenderer {
            let id = ObjectIdentifier(overlay as AnyObject)
            if let style = routeStyles[id], let polyline = overlay as? MKPolyline {
                let renderer = MKPolylineRenderer(polyline: polyline)
                PolylineStyle.apply(to: renderer, style: style)
                return renderer
            }
            if let trail = trailStyles[id], let polyline = overlay as? MKPolyline {
                let renderer = MKPolylineRenderer(polyline: polyline)
                PolylineStyle.apply(to: renderer, trail: trail)
                return renderer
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
                view.apply(heading: plane.heading, cameraHeading: mapView.camera.heading)
                airplaneView = view
                return view
            }
            return nil
        }

        func mapViewDidFinishRenderingMap(_ mapView: MKMapView, fullyRendered: Bool) {
            guard fadeInWhenReady, awaitingFirstRender else { return }
            // Prefer a fully rendered frame; still reveal on first callback after fallback window starts.
            if fullyRendered || mapView.alpha < 1 {
                revealMap(mapView)
            }
        }
    }
}
