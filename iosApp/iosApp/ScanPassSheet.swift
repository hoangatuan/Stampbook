import SwiftUI
import VisionKit
import Shared

struct ScanPassSheet: View {
    @EnvironmentObject private var store: StampbookStore
    @Environment(\.dismiss) private var dismiss
    @State private var pasted = ""
    @State private var showScanner = false

    var body: some View {
        NavigationStack {
            List {
                Section("Simulator samples") {
                    ForEach(store.samples, id: \.id) { sample in
                        Button {
                            Task {
                                await store.importSample(sample.id)
                                dismiss()
                            }
                        } label: {
                            VStack(alignment: .leading) {
                                Text(sample.route).font(.headline)
                                Text(sample.label).font(.caption).foregroundStyle(.secondary)
                            }
                        }
                    }
                }

                Section("Scan") {
                    if scannerAvailable {
                        Button("Scan boarding pass") { showScanner = true }
                    } else {
                        Text("Live scanning needs a device with VisionKit. Use a sample pass on the simulator.")
                            .font(.footnote)
                            .foregroundStyle(.secondary)
                    }
                }

                Section("Paste a barcode") {
                    TextField("BCBP string", text: $pasted, axis: .vertical)
                        .lineLimit(3...6)
                    Button("Import pasted barcode") {
                        Task {
                            await store.importRaw(pasted)
                            dismiss()
                        }
                    }
                    .disabled(pasted.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
            .navigationTitle("Collect a pass")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close") { dismiss() }
                }
            }
            .sheet(isPresented: $showScanner) {
                DataScannerRepresentable { payload in
                    showScanner = false
                    Task {
                        await store.importRaw(payload)
                        dismiss()
                    }
                }
            }
        }
    }

    private var scannerAvailable: Bool {
        DataScannerViewController.isSupported && DataScannerViewController.isAvailable
    }
}

/// VisionKit hook. The availability check above keeps this off unsupported simulators.
private struct DataScannerRepresentable: UIViewControllerRepresentable {
    var onScan: (String) -> Void

    func makeUIViewController(context: Context) -> DataScannerViewController {
        let scanner = DataScannerViewController(
            recognizedDataTypes: [.barcode(symbologies: [.pdf417, .aztec, .qr])],
            qualityLevel: .balanced,
            recognizesMultipleItems: false,
            isHighlightingEnabled: true
        )
        scanner.delegate = context.coordinator
        try? scanner.startScanning()
        return scanner
    }

    func updateUIViewController(_ uiViewController: DataScannerViewController, context: Context) {}

    func makeCoordinator() -> Coordinator { Coordinator(onScan: onScan) }

    final class Coordinator: NSObject, DataScannerViewControllerDelegate {
        let onScan: (String) -> Void
        init(onScan: @escaping (String) -> Void) { self.onScan = onScan }

        func dataScanner(_ dataScanner: DataScannerViewController, didTapOn item: RecognizedItem) {
            if case .barcode(let barcode) = item, let payload = barcode.payloadStringValue {
                onScan(payload)
            }
        }
    }
}
