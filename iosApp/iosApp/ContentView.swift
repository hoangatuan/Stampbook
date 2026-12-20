import SwiftUI

struct ContentView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var showAdd = false
    @State private var showOnboarding = false

    var body: some View {
        TabView {
            PassportView()
                .tabItem { Label("Passport", systemImage: "book.closed") }
            TicketBoxView()
                .tabItem { Label("Tickets", systemImage: "airplane") }
        }
        .overlay(alignment: .bottom) {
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
        .sheet(isPresented: $showAdd) {
            ScanPassSheet()
        }
        .fullScreenCover(isPresented: $showOnboarding) {
            OnboardingView()
                .environmentObject(store)
        }
        .onAppear {
            // Show onboarding if needed after a brief delay to allow state to load
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                showOnboarding = store.needsOnboarding
            }
        }
        .onChange(of: store.needsOnboarding) { _, newValue in
            showOnboarding = newValue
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
