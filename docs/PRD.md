# Stampbook: Product Requirements Document (v1)

**Digital Passport & Boarding Pass Collector for iOS**

> Build-ready PRD for a first indie iOS app that turns flights into a digital passport of ink stamps and a collectible stack of boarding passes, with no live flight tracking, no server, and no paid APIs.

| | |
|---|---|
| **Working name** | Stampbook (alternate: Jetstamp). Not "Passbook", which was Apple's earlier name for Wallet. |
| **Platform** | iPhone, iPhone Duo (folded and unfolded), iPad. SwiftUI, built solo in Cursor and Xcode. |
| **Goal of v1** | Ship a small, polished first app: two tabs, one capture button, fully offline. |
| **Out of scope by choice** | Live flight status, delays, gates, and flight tracking. |

---

## 1. Product Overview & Problem

Many borders have stopped stamping paper passports. Singapore, Japan, Australia, Hong Kong and much of Europe now clear travelers through e-gates, so a well-traveled passport can stay almost blank. At the same time, many travelers still keep paper boarding passes as souvenirs, and those end up loose in drawers. The memory of a trip survives, but the physical keepsake is disappearing.

Stampbook gives that keepsake back in digital form. Each flight becomes a collectible boarding pass in a ticket box, and its arrival becomes an ink stamp in a tactile digital passport. Scanning a pass takes one tap, the app works without a network, and the design stays intuitive: two tabs and a plus button.

**Shipping philosophy.** No paid flight APIs, no backend, no account. Every boarding pass barcode follows the IATA BCBP standard, so the phone can read the airline, flight number, route, date, seat and cabin offline for free. That keeps v1 cheap to run and small enough for one developer to finish in four weeks.

---

## 2. Competitive Comparison & Positioning

| Dimension | **Stampbook (v1)** | Flighty | Fleet: Planes You've Flown | Polarsteps | Bounded / iReside |
|---|---|---|---|---|---|
| **Core focus** | Collecting trips as keepsakes: a stamp in a digital passport plus the boarding pass you kept | Live flight status, delays, gates, aircraft tracking | A log and stats of the planes and flights you have flown | GPS travel diary and trip maps, mostly for road trips | Counting days spent in each country for visa and tax residency |
| **Digital passport stamps** | Yes, the core: country and airport ink stamps in a tactile booklet | No; has a stats "passport" of numbers, not stamps | No | No | No |
| **Collectible boarding passes** | Yes: scanned or imported passes become a ticket stack with a flip side for notes and photos | Stores flight records, not ticket keepsakes | Stores flight records, not ticket keepsakes | No | No |
| **Offline, zero API cost** | Yes: on-device barcode parsing and bundled airport data, no server, no paid flight API | Needs live flight-data feeds and a network | Mostly a log, but flight lookup relies on online data | Needs network for maps and sync | Auto-detection and sync lean on network and location |
| **iPhone Duo / iPad booklet UX** | Yes: two-page open passport spread when unfolded or on iPad | No | No | No | No |
| **Monetization** | Free tier, then one Pro unlock (about $9.99/yr or $19.99–$29.99 lifetime) | Freemium with a Pro subscription | Paid app or in-app purchase | Free app, paid print books and premium features | Subscription, often around $20–$100/yr |

*Competitor details are summarized from general product knowledge; check current App Store listings before quoting them publicly.*

Stampbook does not compete on flight operations or trip planning. Its difference is emotional and tactile: it is the only one of these that treats a flight as a collectible object, a stamp and a ticket, rather than a record, a status, or a count.

### Non-Goals (What We Intentionally Cut for v1)

- No live flight status, delay predictions, gate changes, or push alerts about flights.
- No background GPS tracking, which drains the battery and needs Always location permission.
- No social feed, followers, or public profiles; sharing is an exported image only.
- No trip planning, itineraries, hotel or booking management.
- No country-days or tax-residency reports (a possible later add-on built from stamps).
- No account sign-up or own backend; sync, if shipped, uses the user's private iCloud.
- No Android or web version.

---

## 3. Core User Experience (2-Tab Architecture)

The tab bar holds **Passport** and **Tickets**, with a prominent **+** button for capture. Settings (cover, haptics, export, Pro) sit behind a small button on the Passport cover. Nothing else is needed to understand the app on first launch.

### Tab 1 — Digital Passport

- Opens on the cover. The user picks a country style, a cover color, and an optional monogram of up to 3 letters.
- Pages hold a fixed grid of stamp slots (for example 2 by 3 per page); stamps fill in date order and new pages are added automatically.
- Each stamp shows the country or airport motif, city name, airport code, date, and ARRIVAL or DEPARTURE. Arrival stamps are created by default; departure stamps are an optional setting.
- Each stamp gets a small random rotation (about ±8°) and ink wear, saved on creation so it never changes between launches.
- Placing a stamp plays a short page-turn or stamp animation and a CoreHaptics thud; both respect Reduce Motion and the system haptics setting.
- Page turns use a realistic curl or flip driven by a drag gesture, with tap on the page edge as an alternative.
- Tapping a stamp opens its details and jumps to the paired boarding pass in the Ticket Box.
- A header line shows totals: countries, airports, and stamps.

**Adaptive layout**

| Device | Layout | Implementation |
|---|---|---|
| iPhone, portrait | Single page, swipe or drag to turn | `horizontalSizeClass == .compact` |
| iPhone Duo, folded | Single page, same as iPhone | `horizontalSizeClass == .compact` |
| iPhone Duo, unfolded | Two-page open passport spread, turning a leaf reveals the next spread | `horizontalSizeClass == .regular` |
| iPad | Two-page open passport spread | `horizontalSizeClass == .regular` |

Drive the layout from the horizontal size class and the available width, not from a device model check, so folding, unfolding, rotation, and Split View on iPad all switch layouts correctly. Stamp positions are stored as page and slot indexes, so the same passport reads correctly in both layouts.

### Tab 2 — Ticket Box (Boarding Pass Stack)

- A stack or grid of collectible boarding pass cards, newest first, with optional grouping by year or trip.
- Each card uses the airline's accent color and a perforated tear-off stub, and shows the route as IATA codes (for example SIN → NRT), flight number, date, seat, and cabin.
- Tapping a card flips it in 3D. The back holds a trip note, 1–3 photos, and a button that opens the paired passport stamp.
- Long-press offers edit, share as image, and delete. Deleting a ticket asks whether to remove its stamp too.
- Airline colors come from the bundled `airlines.json`; unknown airlines fall back to a neutral design.

### Instant Capture Flow (`+` Button)

1. **Scan a boarding pass.** VisionKit `DataScannerViewController` reads PDF417, Aztec, and QR codes from paper or another screen, live and offline.
2. **Or import.** Pick a screenshot or photo from the library (Vision barcode detection), or open a `.pkpass` file from Files, Mail, or the share sheet.
3. **Or enter manually.** Type an airline, flight number, route, and date with offline autocomplete from `airports.json` and `airlines.json`.
4. **Review.** A confirmation card shows the parsed flight. Every field can be edited, and the year is confirmed because the barcode stores only the day of the year.
5. **Collect.** The ticket drops into the Ticket Box, the arrival stamp is minted in the passport with the haptic thud, and the user can add a note or photo right away.

**Fields read from the IATA BCBP barcode:** passenger name, booking reference, origin and destination airport codes, operating carrier, flight number, Julian flight date, compartment (cabin) code, seat number, and check-in sequence. A barcode with several legs creates one ticket and one arrival stamp per leg. Duplicate scans of the same flight, matched on flight number, date, and route, open the existing ticket instead of creating a copy.

Sample single-leg BCBP string for parser tests (YUL → CDG, carrier AC, flight 0834, Julian day 326, cabin J, seat 001A):

```text
M1DESMARAIS/LUC       EABC123 YULFRAAC 0834 326J001A0025 100
```

---

## 4. Data Model (SwiftData + CloudKit-Ready)

| Model | Fields | Relationships | Notes |
|---|---|---|---|
| `PassportProfile` | `id: UUID` · `holderName: String` · `coverStyle: String` (country style) · `coverColorHex: String` · `monogram: String` · `showDepartureStamps: Bool` · `createdAt: Date` | `stamps: [PassportStamp]` (one-to-many, cascade) · `passes: [BoardingPass]` (one-to-many, cascade) | One profile per user in v1 |
| `BoardingPass` | `id: UUID` · `passengerName: String?` · `airlineCode: String` (IATA, e.g. SQ) · `airlineName: String` · `flightNumber: String` · `originIATA: String` · `destinationIATA: String` · `flightDate: Date` · `seat: String?` · `cabinCode: String?` · `bookingRef: String?` · `source: String` (scan, photo, pkpass, manual) · `rawBarcode: String?` · `createdAt: Date` | `profile: PassportProfile?` · `stamp: PassportStamp?` (one-to-one) · `memory: TripMemory?` (one-to-one, cascade) | One record per flight leg; a multi-leg barcode makes several |
| `PassportStamp` | `id: UUID` · `kind: String` (arrival, departure) · `countryCode: String` (ISO) · `airportIATA: String` · `cityName: String` · `date: Date` · `stampStyleID: String` · `rotationDegrees: Double` · `inkWear: Double` (0–1) · `pageIndex: Int` · `slotIndex: Int` · `createdAt: Date` | `profile: PassportProfile?` · `boardingPass: BoardingPass?` (inverse of `BoardingPass.stamp`) | Rotation and wear are saved once so a stamp always looks the same |
| `TripMemory` | `id: UUID` · `note: String` · `photoData: [Data]` (max 3, downscaled JPEG, external storage) · `updatedAt: Date` | `boardingPass: BoardingPass?` (inverse of `BoardingPass.memory`) | Shown on the back of the ticket |

To stay CloudKit-compatible, every property needs a default value or must be optional, every relationship must be optional, and models cannot use unique constraints, so duplicates are checked in code. Static reference data (airports, airlines, stamp artwork) lives in bundled JSON and asset catalogs, not in SwiftData.

### Suggested Swift skeleton

```swift
import SwiftData

@Model
final class PassportProfile {
    var id: UUID = UUID()
    var holderName: String = ""
    var coverStyle: String = "classic"
    var coverColorHex: String = "#1F2A44"
    var monogram: String = ""
    var showDepartureStamps: Bool = false
    var createdAt: Date = Date()

    @Relationship(deleteRule: .cascade, inverse: \PassportStamp.profile)
    var stamps: [PassportStamp]? = []
    @Relationship(deleteRule: .cascade, inverse: \BoardingPass.profile)
    var passes: [BoardingPass]? = []

    init() {}
}

@Model
final class BoardingPass {
    var id: UUID = UUID()
    var passengerName: String?
    var airlineCode: String = ""
    var airlineName: String = ""
    var flightNumber: String = ""
    var originIATA: String = ""
    var destinationIATA: String = ""
    var flightDate: Date = Date()
    var seat: String?
    var cabinCode: String?
    var bookingRef: String?
    var source: String = "manual"      // scan, photo, pkpass, manual
    var rawBarcode: String?
    var createdAt: Date = Date()

    var profile: PassportProfile?
    @Relationship(inverse: \PassportStamp.boardingPass)
    var stamp: PassportStamp?
    @Relationship(deleteRule: .cascade, inverse: \TripMemory.boardingPass)
    var memory: TripMemory?

    init() {}
}

@Model
final class PassportStamp {
    var id: UUID = UUID()
    var kind: String = "arrival"       // arrival, departure
    var countryCode: String = ""
    var airportIATA: String = ""
    var cityName: String = ""
    var date: Date = Date()
    var stampStyleID: String = "default"
    var rotationDegrees: Double = 0
    var inkWear: Double = 0
    var pageIndex: Int = 0
    var slotIndex: Int = 0
    var createdAt: Date = Date()

    var profile: PassportProfile?
    var boardingPass: BoardingPass?

    init() {}
}

@Model
final class TripMemory {
    var id: UUID = UUID()
    var note: String = ""
    @Attribute(.externalStorage) var photoData: [Data] = []
    var updatedAt: Date = Date()

    var boardingPass: BoardingPass?

    init() {}
}
```

---

## 5. Technical Architecture (Zero-Backend iOS Stack)

| Area | Choice | Notes |
|---|---|---|
| **UI** | SwiftUI | `TabView` with two tabs, size-class driven layouts, matched transitions, 3D rotation for the ticket flip, and a page-curl or custom flip for the passport. |
| **Data** | SwiftData, optional CloudKit private database | Local store by default. iCloud sync can be a Pro feature and must follow the CloudKit model rules above. |
| **Scan** | VisionKit and Vision | `DataScannerViewController` for live scanning; `VNDetectBarcodesRequest` for photos; a small BCBP parser written in Swift and covered by unit tests. |
| **Wallet** | `.pkpass` import | A `.pkpass` is a zip archive; read `pass.json` and take the barcode message, then run the same BCBP parser. Use a small zip reader, since PassKit does not expose the barcode payload of a pass. |
| **Feel** | CoreHaptics | A short low-frequency thud when a stamp lands, plus light selection feedback on page turns and card flips. |
| **Assets** | Bundled static data | `airports.json` and `airlines.json` (about 1 MB together), plus 30–50 vector stamp designs in the asset catalog. Check the license of any open airport dataset before bundling. |
| **Photos** | `PhotosPicker` | No photo library permission prompt is needed; photos are downscaled and stored with external storage. |
| **Share** | `ImageRenderer` and `ShareLink` | Renders a stamp page or ticket as a high-resolution image for sharing. |
| **Purchase** | StoreKit 2 | One Pro entitlement, yearly or lifetime, with Restore Purchases. |
| **Privacy** | On-device only | Camera permission for scanning. Passenger names and booking references never leave the device except through iCloud sync the user turns on. |

---

## 6. Four-Week Shipping Roadmap (v1 MVP)

| Week | Focus | Build | Done when |
|---|---|---|---|
| **Week 1** | Data and capture engine | SwiftData models; bundled `airports.json` and `airlines.json` with search; `BCBPParser` with unit tests on sample barcodes; `DataScannerViewController` scanner; photo and `.pkpass` import; manual entry form | Scanning a real boarding pass creates a `BoardingPass` offline |
| **Week 2** | Ticket Box | Ticket card (airline color, perforation, route, seat, cabin, date), stacked list, card flip, notes and up to 3 photos on the back, link to the paired stamp, edit and delete | A collected ticket can be flipped, annotated, and found again |
| **Week 3** | Digital Passport | Cover customization, page layout and slot placement, stamp renderer with 30–50 vector stamps, rotation and ink wear, page-turn, CoreHaptics thud, two-page spread for regular width | Passport flips page by page on iPhone and opens as a spread on iPad and unfolded Duo |
| **Week 4** | Share, paywall, ship | Share cards via `ImageRenderer`, StoreKit 2 Pro unlock and paywall, optional iCloud sync if time allows, onboarding, empty states, privacy label, TestFlight, App Store submission | Build submitted with a working free tier and Pro purchase |

### v1.5 / v2 Parking Lot

- Country-days count computed from arrival and departure stamps, as a Pro add-on.
- Lock Screen and Home Screen widgets showing the latest stamp or next collected trip.
- Year-end keepsake: a shareable yearly recap and an optional printed passport or ticket book.
- More stamp packs, including vintage and illustrated country styles.
- Import past flights from calendar events or email confirmations.
- Mac version using the same SwiftUI codebase.

---

## 7. Simple v1 Monetization

| Feature | Free | Pro |
|---|---|---|
| Scan, import, and manual entry | Unlimited | Unlimited |
| Ticket Box with notes and photos | Yes | Yes |
| Standard passport cover and starter stamps | Yes | Yes |
| Custom covers, colors, and monogram | No | Yes |
| Vintage and illustrated country stamp packs | No | Yes |
| iCloud sync across devices | No | Yes |
| High-resolution share cards without watermark | Standard size | Yes |
| **Price** | $0 | About $9.99/yr or $19.99–$29.99 lifetime |

The free tier must feel complete on its own, because collecting is the habit that brings people back. Show the paywall only when someone taps a Pro feature, never during onboarding. Since this is a first app built to practice shipping, treat revenue as a secondary goal and keep the paywall to one screen.

---

## Open Decisions

1. Final name: Stampbook or Jetstamp; check App Store name availability and trademarks.
2. Whether departure stamps ship in v1 as an option or wait for v1.5.
3. Whether iCloud sync makes v1 or slips to v1.1 if Week 4 runs short.
4. Lifetime price point: $19.99 or $29.99.
