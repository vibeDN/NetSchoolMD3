import WidgetKit
import SwiftUI

struct WidgetLessonItem: Codable, Identifiable {
    let number: Int
    let title: String
    let time: String
    let room: String
    var id: String { "\(number)_\(title)_\(time)" }
}

struct ScheduleEntry: TimelineEntry {
    let date: Date
    let lessons: [WidgetLessonItem]
}

struct ScheduleProvider: TimelineProvider {
    private let appGroup = "group.ru.netschool.md3.ios"

    func placeholder(in context: Context) -> ScheduleEntry {
        ScheduleEntry(date: Date(), lessons: [
            WidgetLessonItem(number: 1, title: "Алгебра", time: "08:00–08:40", room: "407"),
            WidgetLessonItem(number: 2, title: "Английский язык", time: "08:45–09:25", room: "409")
        ])
    }

    func getSnapshot(in context: Context, completion: @escaping (ScheduleEntry) -> Void) {
        completion(ScheduleEntry(date: Date(), lessons: loadLessons()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<ScheduleEntry>) -> Void) {
        let entry = ScheduleEntry(date: Date(), lessons: loadLessons())
        let next = Calendar.current.date(byAdding: .minute, value: 30, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(next)))
    }

    private func loadLessons() -> [WidgetLessonItem] {
        guard let ud = UserDefaults(suiteName: appGroup),
              let data = ud.data(forKey: "widgetTodayLessons"),
              let raw = try? JSONDecoder().decode([RawLesson].self, from: data) else { return [] }
        return raw.map {
            let s = ($0.startTime?.count ?? 0) >= 16 ? String($0.startTime!.dropFirst(11).prefix(5)) : ""
            let e = ($0.endTime?.count ?? 0) >= 16 ? String($0.endTime!.dropFirst(11).prefix(5)) : ""
            return WidgetLessonItem(
                number: $0.orderInDay ?? $0.lessonNumber ?? 0,
                title: $0.subjectName ?? $0.lessonSubjectName ?? "Урок",
                time: s.isEmpty ? "" : (e.isEmpty ? s : "\(s)–\(e)"),
                room: $0.roomName ?? $0.room ?? ""
            )
        }
    }

    private struct RawLesson: Codable {
        let orderInDay: Int?
        let lessonNumber: Int?
        let subjectName: String?
        let lessonSubjectName: String?
        let roomName: String?
        let room: String?
        let startTime: String?
        let endTime: String?
    }
}

struct NetSchoolWidgetView: View {
    var entry: ScheduleEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(entry.date.formatted(.dateTime.weekday(.abbreviated).day().month(.abbreviated)).capitalized)
                .font(.caption.bold())
                .foregroundStyle(.secondary)
            if entry.lessons.isEmpty {
                Text("Откройте приложение для загрузки уроков")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
            } else {
                ForEach(entry.lessons.prefix(5)) { l in
                    HStack(spacing: 6) {
                        Text(l.time)
                            .font(.caption2.monospacedDigit())
                            .foregroundStyle(.secondary)
                            .frame(width: 72, alignment: .leading)
                        Text(l.number > 0 ? "\(l.number). \(l.title)" : l.title)
                            .font(.caption.weight(.semibold))
                            .lineLimit(1)
                        Spacer()
                        if !l.room.isEmpty {
                            Text(l.room)
                                .font(.caption2.bold())
                                .padding(.horizontal, 6).padding(.vertical, 2)
                                .background(Color.accentColor.opacity(0.18), in: RoundedRectangle(cornerRadius: 6))
                        }
                    }
                }
            }
            Spacer(minLength: 0)
        }
        .modifier(WidgetBgCompat())
    }
}

private struct WidgetBgCompat: ViewModifier {
    func body(content: Content) -> some View {
        if #available(iOS 17.0, *) {
            content.containerBackground(.fill.tertiary, for: .widget)
        } else {
            content.padding(12)
        }
    }
}

@main
struct NetSchoolWidget: Widget {
    let kind: String = "NetSchoolWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: ScheduleProvider()) { entry in
            NetSchoolWidgetView(entry: entry)
        }
        .configurationDisplayName("Расписание на день")
        .description("Показывает уроки на сегодня, время и кабинеты.")
        .supportedFamilies([.systemMedium, .systemLarge])
    }
}
