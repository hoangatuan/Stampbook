import SwiftUI
import UIKit

/// Renders 9:16 share cards and exports them to Instagram Stories, Photos, or the system share sheet.
enum InstagramStoriesSharer {
    static let cardLogicalSize = CGSize(width: 360, height: 640)
    static let exportScale: CGFloat = 3.0
    static let exportPixelSize = CGSize(width: 1080, height: 1920)
    static let instagramStoriesURL = URL(string: "instagram-stories://share?source_application=com.stampbook.ios")!
    static let instagramStoriesQueryURL = URL(string: "instagram-stories://share")!

    static var canOpenInstagramStories: Bool {
        UIApplication.shared.canOpenURL(instagramStoriesQueryURL)
    }

    @MainActor
    static func renderPNG<Content: View>(
        of content: Content,
        scale: CGFloat = exportScale
    ) -> (image: UIImage, pngData: Data)? {
        let renderer = ImageRenderer(
            content: content
                .frame(width: cardLogicalSize.width, height: cardLogicalSize.height)
                .environment(\.colorScheme, .light)
        )
        renderer.scale = scale
        renderer.proposedSize = ProposedViewSize(cardLogicalSize)
        guard let image = renderer.uiImage,
              let data = image.pngData()
        else { return nil }
        return (image, data)
    }

    @MainActor
    static func shareToInstagramStories(pngData: Data) -> InstagramShareResult {
        guard canOpenInstagramStories else {
            return .fallbackToSystemShare
        }

        let pasteboardItems: [[String: Any]] = [[
            "com.instagram.sharedSticker.backgroundImage": pngData
        ]]
        UIPasteboard.general.setItems(
            pasteboardItems,
            options: [.expirationDate: Date().addingTimeInterval(300)]
        )
        UIApplication.shared.open(instagramStoriesURL)
        return .openedInstagram
    }

    @MainActor
    static func saveToPhotos(_ image: UIImage) async -> Bool {
        await withCheckedContinuation { continuation in
            let saver = PhotoSaveDelegate { success in
                continuation.resume(returning: success)
            }
            PhotoSaveDelegate.retain(saver)
            UIImageWriteToSavedPhotosAlbum(image, saver, #selector(PhotoSaveDelegate.image(_:didFinishSavingWithError:contextInfo:)), nil)
        }
    }
}

enum InstagramShareResult {
    case openedInstagram
    case fallbackToSystemShare
}

/// Bridges UIActivityViewController into SwiftUI.
struct SystemShareSheet: UIViewControllerRepresentable {
    let items: [Any]
    var onComplete: (() -> Void)? = nil

    func makeUIViewController(context: Context) -> UIActivityViewController {
        let controller = UIActivityViewController(activityItems: items, applicationActivities: nil)
        controller.completionWithItemsHandler = { _, _, _, _ in
            onComplete?()
        }
        return controller
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}

// MARK: - Photo save callback

private final class PhotoSaveDelegate: NSObject {
    private static var retained: [ObjectIdentifier: PhotoSaveDelegate] = [:]
    private let completion: (Bool) -> Void

    init(completion: @escaping (Bool) -> Void) {
        self.completion = completion
    }

    static func retain(_ delegate: PhotoSaveDelegate) {
        retained[ObjectIdentifier(delegate)] = delegate
    }

    private static func release(_ delegate: PhotoSaveDelegate) {
        retained.removeValue(forKey: ObjectIdentifier(delegate))
    }

    @objc func image(_ image: UIImage, didFinishSavingWithError error: Error?, contextInfo: UnsafeRawPointer?) {
        completion(error == nil)
        Self.release(self)
    }
}
