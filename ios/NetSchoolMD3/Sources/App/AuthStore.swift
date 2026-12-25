import Foundation
import Combine

@MainActor
final class AuthStore: ObservableObject {
    static let shared = AuthStore()
    static let appGroup = "group.ru.netschool.md3.ios"

    private let defaults: UserDefaults

    @Published var accessToken: String { didSet { defaults.set(accessToken, forKey: "accessToken") } }
    @Published var refreshToken: String { didSet { defaults.set(refreshToken, forKey: "refreshToken") } }
    @Published var serverId: String { didSet { defaults.set(serverId, forKey: "serverId") } }
    @Published var serverName: String { didSet { defaults.set(serverName, forKey: "serverName") } }
    @Published var serverUrl: String { didSet { defaults.set(serverUrl, forKey: "serverUrl") } }
    @Published var studentId: Int64 { didSet { defaults.set(studentId, forKey: "studentId") } }
    @Published var studentName: String { didSet { defaults.set(studentName, forKey: "studentName") } }
    @Published var syncServerUrl: String { didSet { defaults.set(syncServerUrl, forKey: "syncServerUrl") } }
    @Published var classSyncKey: String { didSet { defaults.set(classSyncKey, forKey: "classSyncKey") } }

    var isAuthorized: Bool { !accessToken.isEmpty && !serverUrl.isEmpty }

    private init() {
        let ud = UserDefaults(suiteName: Self.appGroup) ?? .standard
        self.defaults = ud
        self.accessToken = ud.string(forKey: "accessToken") ?? ""
        self.refreshToken = ud.string(forKey: "refreshToken") ?? ""
        self.serverId = ud.string(forKey: "serverId") ?? ""
        self.serverName = ud.string(forKey: "serverName") ?? ""
        self.serverUrl = ud.string(forKey: "serverUrl") ?? ""
        self.studentId = Int64(ud.integer(forKey: "studentId"))
        self.studentName = ud.string(forKey: "studentName") ?? ""
        self.syncServerUrl = ud.string(forKey: "syncServerUrl") ?? "https://netschool-class-hw.fokus2082.workers.dev"
        self.classSyncKey = ud.string(forKey: "classSyncKey") ?? ""
    }

    func saveTodayLessonsForWidget(_ lessons: [ClassmeetingDto]) {
        guard let data = try? JSONEncoder().encode(lessons) else { return }
        defaults.set(data, forKey: "widgetTodayLessons")
        defaults.set(Date().timeIntervalSince1970, forKey: "widgetTodayUpdatedAt")
    }

    func logout() {
        accessToken = ""
        refreshToken = ""
        serverId = ""
        serverName = ""
        serverUrl = ""
        studentId = 0
        studentName = ""
        classSyncKey = ""
    }
}
