import Foundation

final class NetSchoolAPI {
    static let shared = NetSchoolAPI()
    private let baseGlobal = "https://mobile.ir-tech.ru/api/v1"
    private let tokenEndpoint = "https://identity.ir-tech.ru/connect/token"
    private let clientId = "parent-mobile"
    private let clientSecret = "04064338-13df-4747-8dea-69849f9ecdf0"

    private let decoder: JSONDecoder = {
        let d = JSONDecoder()
        return d
    }()

    func getEndpoints() async throws -> [RegionEndpoint] {
        let url = URL(string: "\(baseGlobal)/mobile/parent/end-points?lng=ru&appVersion=2.0.6")!
        let (data, _) = try await URLSession.shared.data(from: url)
        return try decoder.decode(EndpointsResponse.self, from: data).items.filter { $0.unavailable != true }
    }

    func exchangePincode(_ pincode: String) async throws -> TokenResponse {
        var req = URLRequest(url: URL(string: tokenEndpoint)!)
        req.httpMethod = "POST"
        req.setValue("application/x-www-form-urlencoded", forHTTPHeaderField: "Content-Type")
        var comps = URLComponents()
        comps.queryItems = [
            URLQueryItem(name: "grant_type", value: "urn:ietf:params:oauth:grant-type:device_code"),
            URLQueryItem(name: "device_code", value: pincode),
            URLQueryItem(name: "client_id", value: clientId),
            URLQueryItem(name: "client_secret", value: clientSecret),
            URLQueryItem(name: "appVersion", value: "2.0.6")
        ]
        req.httpBody = comps.percentEncodedQuery?.data(using: .utf8)
        let (data, _) = try await URLSession.shared.data(for: req)
        return try decoder.decode(TokenResponse.self, from: data)
    }

    @MainActor
    func refreshTokens() async -> Bool {
        let rt = AuthStore.shared.refreshToken
        guard !rt.isEmpty else { return false }
        var req = URLRequest(url: URL(string: tokenEndpoint)!)
        req.httpMethod = "POST"
        req.setValue("application/x-www-form-urlencoded", forHTTPHeaderField: "Content-Type")
        var comps = URLComponents()
        comps.queryItems = [
            URLQueryItem(name: "grant_type", value: "refresh_token"),
            URLQueryItem(name: "refresh_token", value: rt),
            URLQueryItem(name: "client_id", value: clientId),
            URLQueryItem(name: "client_secret", value: clientSecret)
        ]
        req.httpBody = comps.percentEncodedQuery?.data(using: .utf8)
        guard let (data, resp) = try? await URLSession.shared.data(for: req),
              (resp as? HTTPURLResponse)?.statusCode == 200,
              let tok = try? decoder.decode(TokenResponse.self, from: data),
              let at = tok.access_token else { return false }
        AuthStore.shared.accessToken = at
        if let newRt = tok.refresh_token { AuthStore.shared.refreshToken = newRt }
        return true
    }

    private func cacheFile(for urlString: String) -> URL {
        let dir = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
            .appendingPathComponent("sgo_cache", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        let safe = Data(urlString.utf8).base64EncodedString().replacingOccurrences(of: "/", with: "_")
        return dir.appendingPathComponent("\(safe.prefix(80)).json")
    }

    func request<T: Decodable>(_ path: String, method: String = "GET", body: Data? = nil, retry: Bool = true) async throws -> T {
        let base = await AuthStore.shared.serverUrl
        let sep = path.contains("?") ? "&" : "?"
        let full = "\(base)/\(path)\(sep)lng=ru&appVersion=2.0.6"
        var req = URLRequest(url: URL(string: full)!)
        req.httpMethod = method
        let token = await AuthStore.shared.accessToken
        req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        if body != nil {
            req.setValue("application/json", forHTTPHeaderField: "Content-Type")
            req.httpBody = body
        }
        do {
            let (data, resp) = try await URLSession.shared.data(for: req)
            let code = (resp as? HTTPURLResponse)?.statusCode ?? 0
            if code == 401 && retry {
                if await refreshTokens() {
                    return try await request(path, method: method, body: body, retry: false)
                }
            }
            guard (200...299).contains(code) else {
                throw NSError(domain: "NetSchool", code: code, userInfo: [NSLocalizedDescriptionKey: "HTTP \(code)"])
            }
            if method == "GET" { try? data.write(to: cacheFile(for: full)) }
            return try decoder.decode(T.self, from: data)
        } catch {
            if method == "GET", let cached = try? Data(contentsOf: cacheFile(for: full)),
               let decoded = try? decoder.decode(T.self, from: cached) {
                return decoded
            }
            throw error
        }
    }

    func getStudents() async throws -> [StudentDto] {
        try await request("users?v=2")
    }

    func getEducation(studentId: Int64) async throws -> [EducationDto] {
        try await request("education?studentId=\(studentId)")
    }

    func getClassmeetings(studentId: Int64, start: String, end: String) async throws -> [ClassmeetingDto] {
        try await request("classmeetings?studentIds=\(studentId)&startDate=\(start)&endDate=\(end)")
    }

    func getAssignments(studentId: Int64, onlyHw: Bool = false) async throws -> [AssignmentDto] {
        let extra = onlyHw ? "&onlyHomeWorks=true" : ""
        return try await request("assignments/for-current-term?studentId=\(studentId)\(extra)")
    }

    func getTerms(studentId: Int64, schoolYearId: Int64) async throws -> [TermDto] {
        try await request("terms?studentId=\(studentId)&schoolYearId=\(schoolYearId)")
    }

    func getTotals(studentId: Int64, schoolYearId: Int64) async throws -> [SubjectTotalDto] {
        try await request("totals?studentId=\(studentId)&schoolYearId=\(schoolYearId)")
    }

    func getSubjectPerf(studentId: Int64, subjectId: Int64, termId: Int64) async throws -> SubjectPerfDto {
        try await request("analytics/subject-performance?studentId=\(studentId)&subjectId=\(subjectId)&termId=\(termId)")
    }

    func getMail(studentId: Int64, box: String) async throws -> [MailMessageDto] {
        try await request("mail/messages?userId=\(studentId)&boxType=\(box)&page=1&pageSize=27&expand=text&expand=subject&expand=author&OrderInfo.Field=Sent&OrderInfo.Ascending=false")
    }

    func getClassHomework(server: String, classKey: String) async -> [String: String] {
        guard !server.isEmpty, !classKey.isEmpty,
              let encoded = classKey.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let url = URL(string: "\(server)/homework?classKey=\(encoded)"),
              let (data, _) = try? await URLSession.shared.data(from: url),
              let resp = try? decoder.decode(ClassHwResponse.self, from: data) else { return [:] }
        var map: [String: String] = [:]
        for item in resp.items { map[item.hwKey] = item.text }
        return map
    }

    func putClassHomework(server: String, classKey: String, hwKey: String, text: String, author: String) async {
        guard !server.isEmpty, !classKey.isEmpty,
              let url = URL(string: "\(server)/homework") else { return }
        var req = URLRequest(url: url)
        req.httpMethod = "PUT"
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        let payload: [String: String] = ["classKey": classKey, "hwKey": hwKey, "text": text, "authorName": author]
        req.httpBody = try? JSONSerialization.data(withJSONObject: payload)
        _ = try? await URLSession.shared.data(for: req)
    }
}
