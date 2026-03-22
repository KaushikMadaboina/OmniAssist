import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        OmniViewControllerProvider().create()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
    }
}
