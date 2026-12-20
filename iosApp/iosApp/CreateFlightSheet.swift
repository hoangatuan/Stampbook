import SwiftUI
import Shared

/// V3 Create Flight sheet with clean editorial layout matching approved canvas design.
struct CreateFlightSheet: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    // Required fields
    @State private var originAirport: Airport?
    @State private var destinationAirport: Airport?
    @State private var flightDate = Date()
    @State private var useToday = true

    // Optional details
    @State private var showOptionalDetails = false
    @State private var airlineCode = ""
    @State private var flightNumber = ""
    @State private var seat = ""
    @State private var gate = ""
    @State private var pnr = ""

    // Picker state
    @State private var showOriginPicker = false
    @State private var showDestinationPicker = false

    @State private var isSaving = false

    // Design colors
    private let navy = Color(hex: "#162646")
    private let inkDark = Color(hex: "#1A1D24")
    private let borderColor = Color(hex: "#E4DFD3")
    private let bgColor = Color(hex: "#FAF8F4")

    // Quick-tap origin airports
    private let quickOrigins = ["SIN", "SGN", "HKG", "BKK"]
    
    // Quick-tap destination airports with city names
    private let quickDestinations: [(String, String)] = [
        ("NRT", "Tokyo"), ("CDG", "Paris"), ("DPS", "Bali"),
        ("ZRH", "Zurich"), ("ICN", "Seoul"), ("LHR", "London")
    ]

    var body: some View {
        NavigationStack {
            ZStack {
                bgColor.ignoresSafeArea()
                
                ScrollView {
                    VStack(alignment: .leading, spacing: 24) {
                        fromSection
                        toSection
                        dateSection
                        optionalDetailsCard
                        
                        if originAirport != nil && destinationAirport != nil {
                            routePreviewCard
                        }
                        
                        Spacer().frame(height: 80)
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 16)
                }
                
                // Complete button pinned at bottom
                VStack {
                    Spacer()
                    completeButton
                        .padding(.horizontal, 20)
                        .padding(.bottom, 20)
                        .background(
                            LinearGradient(
                                colors: [bgColor.opacity(0), bgColor],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                            .frame(height: 100)
                            .allowsHitTesting(false)
                        )
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("New flight")
                        .font(.system(size: 18, weight: .bold, design: .serif))
                        .foregroundStyle(inkDark)
                }
                ToolbarItem(placement: .cancellationAction) {
                    Button { dismiss() } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(inkDark)
                    }
                }
                ToolbarItem(placement: .primaryAction) {
                    Button { } label: {
                        Text("Scan Barcode")
                            .font(.system(size: 12, weight: .medium))
                            .foregroundStyle(navy)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 6)
                            .background(Color.white, in: Capsule())
                            .overlay(Capsule().stroke(borderColor, lineWidth: 1))
                    }
                }
            }
            .sheet(isPresented: $showOriginPicker) {
                AirportPickerSheet(title: "From", selection: $originAirport)
                    .environmentObject(store)
            }
            .sheet(isPresented: $showDestinationPicker) {
                AirportPickerSheet(title: "To · Destination", selection: $destinationAirport)
                    .environmentObject(store)
            }
        }
    }

    // MARK: - FROM Section

    private var fromSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("FROM")
                .font(.system(size: 11, weight: .semibold))
                .tracking(1.5)
                .foregroundStyle(inkDark.opacity(0.6))

            FlowLayout(spacing: 8) {
                ForEach(quickOrigins, id: \.self) { iata in
                    quickPill(
                        text: iata,
                        isSelected: originAirport?.iata == iata,
                        action: { selectOrigin(iata) }
                    )
                }
                searchPill { showOriginPicker = true }
            }
        }
    }

    // MARK: - TO Section

    private var toSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("TO · DESTINATION")
                .font(.system(size: 11, weight: .semibold))
                .tracking(1.5)
                .foregroundStyle(inkDark.opacity(0.6))

            FlowLayout(spacing: 8) {
                ForEach(quickDestinations, id: \.0) { iata, city in
                    quickPill(
                        text: "\(iata) · \(city)",
                        isSelected: destinationAirport?.iata == iata,
                        action: { selectDestination(iata) }
                    )
                }
                searchPill { showDestinationPicker = true }
            }
        }
    }

    // MARK: - DATE Section

    private var dateSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("DATE")
                .font(.system(size: 11, weight: .semibold))
                .tracking(1.5)
                .foregroundStyle(inkDark.opacity(0.6))

            HStack(spacing: 8) {
                quickPill(
                    text: "Today",
                    isSelected: useToday,
                    action: { useToday = true; flightDate = Date() }
                )
                
                DatePicker("", selection: $flightDate, displayedComponents: .date)
                    .datePickerStyle(.compact)
                    .labelsHidden()
                    .onChange(of: flightDate) { _, _ in useToday = false }
            }
        }
    }

    // MARK: - Optional Details Card

    private var optionalDetailsCard: some View {
        VStack(spacing: 0) {
            Button {
                withAnimation(.easeInOut(duration: 0.2)) {
                    showOptionalDetails.toggle()
                }
            } label: {
                HStack {
                    Text("Optional details (add now or later)")
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(inkDark)
                    Spacer()
                    Image(systemName: showOptionalDetails ? "chevron.up" : "chevron.down")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(inkDark.opacity(0.5))
                }
                .padding(16)
            }

            if showOptionalDetails {
                VStack(spacing: 0) {
                    Divider().background(borderColor)
                    
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                        detailField(label: "Airline", placeholder: "SQ", text: $airlineCode)
                        detailField(label: "Flight #", placeholder: "123", text: $flightNumber)
                        detailField(label: "Seat", placeholder: "12A", text: $seat)
                        detailField(label: "Gate", placeholder: "B22", text: $gate)
                    }
                    .padding(16)
                }
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(borderColor, lineWidth: 1))
    }

    // MARK: - Route Preview Card

    private var routePreviewCard: some View {
        HStack(spacing: 12) {
            Text(originAirport?.iata ?? "")
                .font(.system(size: 20, weight: .bold, design: .monospaced))
                .foregroundStyle(inkDark)
            
            HStack(spacing: 6) {
                Image(systemName: "airplane")
                    .font(.system(size: 14))
                Text(useToday ? "Today" : formattedDate)
                    .font(.system(size: 12, weight: .medium))
            }
            .foregroundStyle(inkDark.opacity(0.6))
            
            Text(destinationAirport?.iata ?? "")
                .font(.system(size: 20, weight: .bold, design: .monospaced))
                .foregroundStyle(inkDark)
            
            Spacer()
        }
        .padding(16)
        .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(borderColor, lineWidth: 1))
    }

    // MARK: - Complete Button

    private var completeButton: some View {
        Button {
            Task { await saveFlight() }
        } label: {
            HStack {
                if isSaving {
                    ProgressView()
                        .tint(.white)
                } else {
                    Text("Complete")
                        .font(.system(size: 16, weight: .bold))
                }
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(canSave ? navy : navy.opacity(0.4), in: RoundedRectangle(cornerRadius: 12))
        }
        .disabled(!canSave || isSaving)
    }

    // MARK: - Helpers

    private func quickPill(text: String, isSelected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(text)
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(isSelected ? .white : inkDark)
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .background(isSelected ? navy : Color.white, in: Capsule())
                .overlay(Capsule().stroke(isSelected ? navy : borderColor, lineWidth: 1))
        }
    }

    private func searchPill(action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 4) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 12))
                Text("Search...")
                    .font(.system(size: 14, weight: .medium))
            }
            .foregroundStyle(inkDark.opacity(0.6))
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Color.white, in: Capsule())
            .overlay(Capsule().stroke(borderColor, lineWidth: 1))
        }
    }

    private func detailField(label: String, placeholder: String, text: Binding<String>) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label)
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(inkDark.opacity(0.5))
            TextField(placeholder, text: text)
                .font(.system(size: 14))
                .foregroundStyle(inkDark)
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
                .background(Color(hex: "#F5F3EF"), in: RoundedRectangle(cornerRadius: 8))
        }
    }

    private var formattedDate: String {
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        return formatter.string(from: flightDate)
    }

    private var canSave: Bool {
        originAirport != nil && destinationAirport != nil
    }

    private func selectOrigin(_ iata: String) {
        originAirport = store.sdk.airport(iata: iata)
    }

    private func selectDestination(_ iata: String) {
        destinationAirport = store.sdk.airport(iata: iata)
    }

    private func saveFlight() async {
        guard let origin = originAirport, let dest = destinationAirport else { return }
        isSaving = true

        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withFullDate]
        let dateIso = formatter.string(from: flightDate)

        let success = await store.createFlight(
            originIata: origin.iata,
            destinationIata: dest.iata,
            flightDateIso: dateIso,
            airlineCode: airlineCode,
            flightNumber: flightNumber,
            seat: seat.isEmpty ? nil : seat,
            gate: gate.isEmpty ? nil : gate
        )

        isSaving = false

        if success {
            dismiss()
        }
    }
}

// MARK: - Flow Layout for Pills

struct FlowLayout: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let result = layout(subviews: subviews, proposal: proposal)
        return result.size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let result = layout(subviews: subviews, proposal: proposal)
        for (index, frame) in result.frames.enumerated() {
            subviews[index].place(at: CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY), proposal: .unspecified)
        }
    }

    private func layout(subviews: Subviews, proposal: ProposedViewSize) -> (size: CGSize, frames: [CGRect]) {
        var frames: [CGRect] = []
        var x: CGFloat = 0
        var y: CGFloat = 0
        var rowHeight: CGFloat = 0
        let maxWidth = proposal.width ?? .infinity

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x + size.width > maxWidth && x > 0 {
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }
            frames.append(CGRect(origin: CGPoint(x: x, y: y), size: size))
            rowHeight = max(rowHeight, size.height)
            x += size.width + spacing
        }

        return (CGSize(width: maxWidth, height: y + rowHeight), frames)
    }
}

// MARK: - Airport Picker Sheet

struct AirportPickerSheet: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    let title: String
    @Binding var selection: Airport?

    @State private var searchQuery = ""

    private let navy = Color(hex: "#162646")
    private let inkDark = Color(hex: "#1A1D24")

    private var airports: [Airport] {
        if searchQuery.isEmpty {
            return store.allAirports()
        }
        return store.searchAirports(searchQuery)
    }

    var body: some View {
        NavigationStack {
            List(airports, id: \.iata) { airport in
                Button {
                    selection = airport
                    dismiss()
                } label: {
                    HStack {
                        Text(airport.iata)
                            .font(.system(size: 16, weight: .bold, design: .monospaced))
                            .foregroundStyle(navy)
                            .frame(width: 50, alignment: .leading)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(airport.city)
                                .foregroundStyle(inkDark)
                            Text(airport.name)
                                .font(.caption)
                                .foregroundStyle(inkDark.opacity(0.6))
                        }
                        Spacer()
                        if selection?.iata == airport.iata {
                            Image(systemName: "checkmark")
                                .foregroundStyle(navy)
                        }
                    }
                }
            }
            .searchable(text: $searchQuery, prompt: "Search airports or cities")
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}
