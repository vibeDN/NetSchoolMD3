import Foundation

struct RegionEndpoint: Codable, Identifiable, Hashable {
    let serverId: String
    let name: String
    let url: String
    let unavailable: Bool?
    let modulePortfolio: Bool?
    let moduleReferences: Bool?
    let moduleSchoolFood: Bool?

    var id: String { serverId }
    var loginWebUrl: URL? {
        let base = url.replacingOccurrences(of: "/api/mobile", with: "")
        return URL(string: "\(base)/login?mobile")
    }
}

struct EndpointsResponse: Codable {
    let items: [RegionEndpoint]
}

struct TokenResponse: Codable {
    let access_token: String?
    let refresh_token: String?
    let expires_in: Int?
    let error: String?
    let error_description: String?
}

struct StudentDto: Codable, Identifiable, Hashable {
    let studentId: Int64?
    let id: Int64?
    let fullName: String?
    let name: String?

    var effectiveId: Int64 { studentId ?? id ?? 0 }
    var displayName: String { fullName ?? name ?? "Ученик" }
}

struct EducationDto: Codable {
    let schoolName: String?
    let className: String?
    let isAddSchool: Bool?
    let schoolYearId: Int64?
}

struct MarkDto: Codable, Hashable {
    let mark: Double?
    let value: Double?
    let weight: Int?

    var displayValue: String? {
        guard let v = mark ?? value, v > 0 else { return nil }
        return v.truncatingRemainder(dividingBy: 1) == 0 ? String(Int(v)) : String(v)
    }
}

struct AssignmentDto: Codable, Identifiable, Hashable {
    let id: Int64?
    let assignmentId: Int64?
    let classmeetingId: Int64?
    let subjectId: Int64?
    let subjectName: String?
    let assignmentName: String?
    let name: String?
    let description: String?
    let dueDate: String?
    let date: String?
    let weight: Int?
    let result: Double?
    let duty: Bool?

    var effectiveId: Int64 { assignmentId ?? id ?? 0 }
    var title: String { assignmentName ?? name ?? "Задание" }
    var dateOnly: String { String((dueDate ?? date ?? "").prefix(10)) }
}

struct TeacherDto: Codable, Hashable {
    let name: String?
}

struct ClassmeetingDto: Codable, Identifiable, Hashable {
    let id: Int64?
    let classmeetingId: Int64?
    let orderInDay: Int?
    let scheduleTimeNumber: Int?
    let order: Int?
    let lessonNumber: Int?
    let subjectName: String?
    let lessonSubjectName: String?
    let roomName: String?
    let room: String?
    let startTime: String?
    let endTime: String?
    let teacherName: String?
    let teachers: [TeacherDto]?
    let topic: String?
    let lessonTheme: String?
    let isNoLessonSlot: Bool?
    let marks: [MarkDto]?
    let assignments: [AssignmentDto]?

    var effectiveId: Int64 { id ?? classmeetingId ?? Int64(orderInDay ?? 0) }
    var number: Int? { orderInDay ?? scheduleTimeNumber ?? order ?? lessonNumber }
    var title: String { subjectName ?? lessonSubjectName ?? "Урок" }
    var roomText: String { roomName ?? room ?? "" }
    var timeRange: String {
        guard let s = startTime, s.count >= 16 else { return "" }
        let start = String(s.dropFirst(11).prefix(5))
        let end = (endTime?.count ?? 0) >= 16 ? String(endTime!.dropFirst(11).prefix(5)) : ""
        return end.isEmpty ? start : "\(start)–\(end)"
    }
}

struct TermDto: Codable, Identifiable {
    let id: Int64?
    let termId: Int64?
    let name: String?
    let isCurrent: Bool?
    var effectiveId: Int64 { id ?? termId ?? 0 }
}

struct TermMarkDto: Codable {
    let mark: String?
}

struct SubjectTotalDto: Codable, Identifiable {
    let subjectId: Int64
    let subjectName: String?
    let termTotals: [TermMarkDto]?
    let termMarks: [TermMarkDto]?
    let examMark: String?
    let finalMark: String?
    let yearMark: String?
    var id: Int64 { subjectId }
}

struct SubjectPerfDto: Codable {
    let averageMark: Double?
    let marks: [PerfMarkDto]?
    let results: [PerfMarkDto]?
}

struct PerfMarkDto: Codable, Identifiable {
    let mark: Double?
    let value: Double?
    let result: Double?
    let weight: Int?
    let assignmentName: String?
    let assignmentTypeName: String?
    let date: String?
    let assignmentDate: String?
    var id: String { "\(assignmentName ?? "")_\(date ?? "")_\(mark ?? value ?? result ?? 0)" }
}

struct MailAuthorDto: Codable {
    let name: String?
}

struct MailMessageDto: Codable, Identifiable {
    let id: Int64
    let subject: String?
    let text: String?
    let sent: String?
    let read: Bool?
    let author: MailAuthorDto?
}

struct ClassHwItem: Codable {
    let hwKey: String
    let text: String
    let authorName: String?
}

struct ClassHwResponse: Codable {
    let items: [ClassHwItem]
}
