import SwiftUI
import WebKit

struct RegionSelectView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var regions: [RegionEndpoint] = []
    @State private var query = ""
    @State private var loading = true
    @State private var errorText: String?
    @State private var selected: RegionEndpoint?

    var filtered: [RegionEndpoint] {
        if query.isEmpty { return regions }
        return regions.filter { $0.name.localizedCaseInsensitiveContains(query) }
    }

    var body: some View {
        NavigationStack {
            Group {
                if loading {
                    ProgressView("Загрузка регионов...")
                } else if let err = errorText {
                    VStack(spacing: 12) {
                        Text(err).foregroundStyle(.secondary)
                        Button("Повторить") { Task { await load() } }.buttonStyle(.borderedProminent)
                    }
                } else {
                    List(filtered) { ep in
                        Button {
                            selected = ep
                        } label: {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(ep.name).font(.headline)
                                Text(ep.url.replacingOccurrences(of: "/api/mobile", with: ""))
                                    .font(.caption).foregroundStyle(.secondary)
                            }
                        }
                    }
                    .searchable(text: $query, prompt: "Поиск региона")
                }
            }
            .navigationTitle("Выбор региона")
            .sheet(item: $selected) { ep in
                SgoWebAuthSheet(endpoint: ep)
            }
            .task { await load() }
        }
    }

    private func load() async {
        loading = true
        errorText = nil
        do {
            regions = try await NetSchoolAPI.shared.getEndpoints()
        } catch {
            errorText = error.localizedDescription
        }
        loading = false
    }
}

struct SgoWebAuthSheet: View {
    @EnvironmentObject var auth: AuthStore
    @Environment(\.dismiss) var dismiss
    let endpoint: RegionEndpoint

    @State private var status = ""
    @State private var isExchanging = false

    var body: some View {
        NavigationStack {
            ZStack {
                if let url = endpoint.loginWebUrl {
                    SgoWKWebView(url: url) { pincode in
                        Task { await handlePincode(pincode) }
                    }
                }
                if isExchanging {
                    ProgressView("Вход в аккаунт...")
                        .padding(20)
                        .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 16))
                }
            }
            .navigationTitle(endpoint.name)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Закрыть") { dismiss() }
                }
            }
            .safeAreaInset(edge: .bottom) {
                if !status.isEmpty {
                    Text(status).font(.caption).foregroundStyle(.red).padding(8)
                }
            }
        }
    }

    private func handlePincode(_ pin: String) async {
        guard !isExchanging else { return }
        isExchanging = true
        status = ""
        do {
            let tok = try await NetSchoolAPI.shared.exchangePincode(pin)
            guard let at = tok.access_token else {
                status = tok.error_description ?? tok.error ?? "Ошибка авторизации"
                isExchanging = false
                return
            }
            auth.serverId = endpoint.serverId
            auth.serverName = endpoint.name
            auth.serverUrl = endpoint.url
            auth.accessToken = at
            auth.refreshToken = tok.refresh_token ?? ""

            let students = try await NetSchoolAPI.shared.getStudents()
            if let st = students.first {
                auth.studentId = st.effectiveId
                auth.studentName = st.displayName
                if let edus = try? await NetSchoolAPI.shared.getEducation(studentId: st.effectiveId),
                   let ed = edus.first(where: { $0.isAddSchool != true }) ?? edus.first {
                    let key = [String(endpoint.serverId.prefix(8)), ed.schoolName ?? "", ed.className ?? ""]
                        .filter { !$0.isEmpty }
                        .joined(separator: "_")
                        .replacingOccurrences(of: " ", with: "_")
                        .lowercased()
                    if !key.isEmpty { auth.classSyncKey = key }
                }
            }
            dismiss()
        } catch {
            status = error.localizedDescription
        }
        isExchanging = false
    }
}

struct SgoWKWebView: UIViewRepresentable {
    let url: URL
    let onPincode: (String) -> Void

    func makeCoordinator() -> Coordinator { Coordinator(onPincode: onPincode) }

    func makeUIView(context: Context) -> WKWebView {
        let cfg = WKWebViewConfiguration()
        let wv = WKWebView(frame: .zero, configuration: cfg)
        wv.navigationDelegate = context.coordinator
        wv.load(URLRequest(url: url))
        return wv
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKNavigationDelegate {
        let onPincode: (String) -> Void
        init(onPincode: @escaping (String) -> Void) { self.onPincode = onPincode }

        func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            if let u = navigationAction.request.url, u.scheme?.lowercased() == "irtech" {
                let comps = URLComponents(url: u, resolvingAgainstBaseURL: false)
                if let pin = comps?.queryItems?.first(where: { $0.name == "pincode" || $0.name == "code" })?.value {
                    onPincode(pin)
                }
                decisionHandler(.cancel)
                return
            }
            decisionHandler(.allow)
        }
    }
}
