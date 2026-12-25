import SwiftUI

@main
struct NetSchoolMD3App: App {
    @StateObject private var auth = AuthStore.shared

    var body: some Scene {
        WindowGroup {
            if auth.isAuthorized {
                MainTabView()
                    .environmentObject(auth)
            } else {
                RegionSelectView()
                    .environmentObject(auth)
            }
        }
    }
}
