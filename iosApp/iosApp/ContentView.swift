import SwiftUI

struct ContentView: View {
    @EnvironmentObject private var store: StampbookStore
    @State private var showAdd = false
    @State private var showOnboarding = false
    @State private var selectedTab = 0

    private var isStampPlacementMode: Bool {
        store.pendingStampPlacement != nil
    }

    var body: some View {
        VStack(spacing: 0) {
            ZStack(alignment: .bottom) {
                Group {
                    switch selectedTab {
                    case 0:
                        PassportView()
                    default:
                        TicketBoxView()
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                // 58pt FAB + 28pt clearance so + never covers page footer / biometric chip
                .padding(.bottom, isStampPlacementMode ? 0 : 86)

                if !isStampPlacementMode {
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
                    .padding(.bottom, 16)
                    .accessibilityLabel("Add boarding pass")
                }
            }

            // Custom tab bar — fully removed in stamp placement (toolbar API does not hide it)
            if !isStampPlacementMode {
                customTabBar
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

    private var customTabBar: some View {
        HStack(spacing: 0) {
            tabButton(title: "Passport", systemImage: "book.closed", tag: 0)
            tabButton(title: "Tickets", systemImage: "airplane", tag: 1)
        }
        .padding(.top, 8)
        .padding(.bottom, 6)
        .background(
            Color(hex: "#F9F5EC")
                .ignoresSafeArea(edges: .bottom)
        )
        .overlay(alignment: .top) {
            Rectangle()
                .fill(Color(hex: "#EAE2D3"))
                .frame(height: 1)
        }
    }

    private func tabButton(title: String, systemImage: String, tag: Int) -> some View {
        Button {
            selectedTab = tag
        } label: {
            VStack(spacing: 4) {
                Image(systemName: systemImage)
                    .font(.system(size: 20, weight: .medium))
                Text(title)
                    .font(.system(size: 10, weight: .medium))
            }
            .foregroundStyle(
                selectedTab == tag
                    ? Color(red: 0.12, green: 0.16, blue: 0.27)
                    : Color(hex: "#8A8274")
            )
            .frame(maxWidth: .infinity)
            .padding(.vertical, 6)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
    }
}
