import SwiftUI

struct ContentView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var showAdd = false
    @State private var showOnboarding = false
    @State private var selectedTab = 0

    var body: some View {
        TabView(selection: $selectedTab) {
            PassportView()
                .tabItem { Label("Passport", systemImage: "book.closed") }
                .tag(0)
            TicketBoxView()
                .tabItem { Label("Tickets", systemImage: "airplane") }
                .tag(1)
        }
        // Hide tab bar during stamp placement to free vertical space
        .toolbar(store.pendingStampPlacement == nil ? .visible : .hidden, for: .tabBar)
        .overlay(alignment: .bottom) {
            if store.pendingStampPlacement == nil {
                Button {
                    showAdd = true
                } label: {
                    Image(systemName: "plus")
                        .font(.title.weight(.semibold))
                        .foregroundStyle(Color(red: 0.12, green: 0.16, blue: 0.27))
                        .frame(width: 58, height: 58)
                        .background(Color(red: 0.79, green: 0.64, blue: 0.15), in: Circle())
                        .shadow(radius: 4, y: 2)
                }
                .padding(.bottom, 28)
                .accessibilityLabel("Add boarding pass")
            }
        }
        .sheet(isPresented: $showAdd) {
            CreateFlightSheet()
        }
        .fullScreenCover(isPresented: $showOnboarding) {
            OnboardingView()
                .environmentObject(store)
        }
        .onAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                showOnboarding = store.needsOnboarding
            }
        }
        .onChange(of: store.needsOnboarding) { _, newValue in
            showOnboarding = newValue
        }
        .onChange(of: store.pendingStampPlacement) { _, newValue in
            if newValue != nil {
                selectedTab = 0
            }
        }
        .alert("Stampbook", isPresented: Binding(
            get: { store.message != nil },
            set: { if !$0 { store.message = nil } }
        )) {
            Button("OK", role: .cancel) { store.message = nil }
        } message: {
            Text(store.message ?? "")
        }
    }
}
