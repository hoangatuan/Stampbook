import SwiftUI
import Shared

/// V3 Create Flight sheet with 3-field form + collapsible optional details.
struct CreateFlightSheet: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    // Required fields
    @State private var originAirport: Airport?
    @State private var destinationAirport: Airport?
    @State private var flightDate = Date()

    // Optional details (collapsed by default)
    @State private var showOptionalDetails = false
    @State private var airlineCode = ""
    @State private var flightNumber = ""
    @State private var seat = ""
    @State private var gate = ""

    // Airport picker state
    @State private var showOriginPicker = false
    @State private var showDestinationPicker = false

    @State private var isSaving = false

    private let navy = Color(red: 0.12, green: 0.16, blue: 0.27)
    private let gold = Color(red: 0.79, green: 0.64, blue: 0.15)

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    routeSection
                    dateSection
                    optionalDetailsSection
                    saveButton
                }
                .padding()
            }
            .background(Color(red: 0.96, green: 0.94, blue: 0.90))
            .navigationTitle("Create Flight")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
            .sheet(isPresented: $showOriginPicker) {
                AirportPickerSheet(title: "From", selection: $originAirport)
                    .environmentObject(store)
            }
            .sheet(isPresented: $showDestinationPicker) {
                AirportPickerSheet(title: "To", selection: $destinationAirport)
                    .environmentObject(store)
            }
        }
    }

    // MARK: - Route Section

    private var routeSection: some View {
        VStack(spacing: 12) {
            airportButton(
                label: "From",
                airport: originAirport,
                action: { showOriginPicker = true }
            )
            airportButton(
                label: "To",
                airport: destinationAirport,
                action: { showDestinationPicker = true }
            )
        }
    }

    private func airportButton(label: String, airport: Airport?, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack {
                Text(label)
                    .foregroundStyle(navy.opacity(0.6))
                    .frame(width: 50, alignment: .leading)
                if let airport = airport {
                    Text("\(airport.iata) · \(airport.city)")
                        .foregroundStyle(navy)
                        .fontWeight(.medium)
                } else {
                    Text("Select airport")
                        .foregroundStyle(navy.opacity(0.4))
                }
                Spacer()
                Image(systemName: "chevron.right")
                    .font(.caption)
                    .foregroundStyle(navy.opacity(0.4))
            }
            .padding()
            .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
        }
    }

    // MARK: - Date Section

    private var dateSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Date")
                .font(.subheadline)
                .foregroundStyle(navy.opacity(0.6))
            DatePicker(
                "",
                selection: $flightDate,
                displayedComponents: .date
            )
            .datePickerStyle(.compact)
            .labelsHidden()
            .padding()
            .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
        }
    }

    // MARK: - Optional Details

    private var optionalDetailsSection: some View {
        VStack(spacing: 12) {
            Button {
                withAnimation(.easeInOut(duration: 0.2)) {
                    showOptionalDetails.toggle()
                }
            } label: {
                HStack {
                    Text("Optional flight details")
                        .foregroundStyle(navy)
                    Spacer()
                    Image(systemName: showOptionalDetails ? "chevron.up" : "chevron.down")
                        .font(.caption)
                        .foregroundStyle(navy.opacity(0.6))
                }
                .padding()
                .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
            }

            if showOptionalDetails {
                VStack(spacing: 12) {
                    detailField(label: "Airline", placeholder: "e.g. SQ", text: $airlineCode)
                    detailField(label: "Flight #", placeholder: "e.g. 123", text: $flightNumber)
                    detailField(label: "Seat", placeholder: "e.g. 12A", text: $seat)
                    detailField(label: "Gate", placeholder: "e.g. B22", text: $gate)

                    quickSampleButton
                }
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
    }

    private func detailField(label: String, placeholder: String, text: Binding<String>) -> some View {
        HStack {
            Text(label)
                .foregroundStyle(navy.opacity(0.6))
                .frame(width: 70, alignment: .leading)
            TextField(placeholder, text: text)
                .foregroundStyle(navy)
        }
        .padding()
        .background(Color.white, in: RoundedRectangle(cornerRadius: 12))
    }

    private var quickSampleButton: some View {
        Button {
            fillQuickSample()
        } label: {
            HStack {
                Image(systemName: "sparkles")
                Text("Quick sample flight")
            }
            .font(.subheadline)
            .foregroundStyle(navy.opacity(0.7))
            .padding(.vertical, 10)
            .frame(maxWidth: .infinity)
            .background(navy.opacity(0.08), in: RoundedRectangle(cornerRadius: 10))
        }
    }

    private func fillQuickSample() {
        // Pick a random interesting route
        let routes: [(String, String, String, String)] = [
            ("SIN", "NRT", "SQ", "12"),
            ("SFO", "NRT", "JL", "1"),
            ("LHR", "SIN", "SQ", "317"),
            ("SIN", "ZRH", "LX", "179"),
            ("HND", "SIN", "NH", "841"),
        ]
        let route = routes.randomElement()!
        originAirport = store.sdk.airport(iata: route.0)
        destinationAirport = store.sdk.airport(iata: route.1)
        airlineCode = route.2
        flightNumber = route.3
        seat = "12A"
        gate = "B\(Int.random(in: 10...40))"
    }

    // MARK: - Save Button

    private var saveButton: some View {
        Button {
            Task { await saveFlight() }
        } label: {
            HStack {
                if isSaving {
                    ProgressView()
                        .tint(.white)
                } else {
                    Image(systemName: "stamp")
                    Text("Save & Stamp")
                }
            }
            .font(.headline)
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding()
            .background(canSave ? gold : gold.opacity(0.4), in: RoundedRectangle(cornerRadius: 14))
        }
        .disabled(!canSave || isSaving)
        .padding(.top, 8)
    }

    private var canSave: Bool {
        originAirport != nil && destinationAirport != nil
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

// MARK: - Airport Picker Sheet

struct AirportPickerSheet: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss

    let title: String
    @Binding var selection: Airport?

    @State private var searchQuery = ""

    private let navy = Color(red: 0.12, green: 0.16, blue: 0.27)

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
                            .font(.headline.monospaced())
                            .foregroundStyle(navy)
                            .frame(width: 50, alignment: .leading)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(airport.city)
                                .foregroundStyle(navy)
                            Text(airport.name)
                                .font(.caption)
                                .foregroundStyle(navy.opacity(0.6))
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
