import SwiftUI
import WidgetKit

private let isoDayFmt: DateFormatter = {
    let f = DateFormatter()
    f.dateFormat = "yyyy-MM-dd"
    f.locale = Locale(identifier: "en_US_POSIX")
    return f
}()

struct DayView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var dayOffset = 0
    @State private var lessons: [ClassmeetingDto] = []
    @State private var classHw: [String: String] = [:]
    @State private var loading = false
    @State private var editTarget: (key: String, title: String, text: String)?

    private var currentDate: Date {
        Calendar.current.date(byAdding: .day, value: dayOffset, to: Date()) ?? Date()
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                HStack {
                    Button { dayOffset -= 1 } label: { Image(systemName: "chevron.left") }
                    Spacer()
                    Text(currentDate.formatted(.dateTime.weekday(.wide).day().month(.wide)).capitalized)
                        .font(.headline)
                    Spacer()
                    Button { dayOffset += 1 } label: { Image(systemName: "chevron.right") }
                }
                .padding()

                if loading {
                    ProgressView().frame(maxHeight: .infinity)
                } else if lessons.isEmpty {
                    VStack(spacing: 8) {
                        Image(systemName: "calendar.badge.exclamationmark")
                            .font(.largeTitle)
                            .foregroundStyle(.secondary)
                        Text("Уроков нет")
                            .font(.headline)
                            .foregroundStyle(.secondary)
                    }
                    .frame(maxHeight: .infinity)
                } else {
                    List(lessons) { lesson in
                        let dateStr = isoDayFmt.string(from: currentDate)
                        let hwKey = "\(dateStr)_\(lesson.number ?? 0)_\(lesson.title)"
                        let apiHw = (lesson.assignments ?? []).map { $0.title }.joined(separator: "; ")
                        let hw = classHw[hwKey] ?? apiHw

                        VStack(alignment: .leading, spacing: 6) {
                            HStack {
                                Text("\(lesson.number.map { "\($0). " } ?? "")\(lesson.title)")
                                    .font(.headline)
                                Spacer()
                                ForEach(Array((lesson.marks ?? []).enumerated()), id: \.offset) { _, m in
                                    if let v = m.displayValue {
                                        Text(m.weight != nil ? "\(v) (\(m.weight!))" : v)
                                            .font(.caption.bold())
                                            .padding(.horizontal, 8).padding(.vertical, 3)
                                            .background(Color.accentColor.opacity(0.18), in: RoundedRectangle(cornerRadius: 8))
                                    }
                                }
                            }
                            let meta = [lesson.timeRange, lesson.roomText.isEmpty ? "" : "каб. \(lesson.roomText)"]
                                .filter { !$0.isEmpty }.joined(separator: " • ")
                            if !meta.isEmpty {
                                Text(meta).font(.caption).foregroundStyle(.secondary)
                            }
                            if !hw.isEmpty {
                                Text("Д/З: \(hw)").font(.subheadline).foregroundStyle(.primary)
                            }
                        }
                        .contentShape(Rectangle())
                        .onTapGesture {
                            editTarget = (hwKey, lesson.title, hw)
                        }
                    }
                    .listStyle(.insetGrouped)
                    .refreshable { await load() }
                }
            }
            .navigationTitle("День")
            .task(id: dayOffset) { await load() }
            .sheet(isPresented: Binding(get: { editTarget != nil }, set: { if !$0 { editTarget = nil } })) {
                if let t = editTarget {
                    HwEditSheet(title: t.title, initialText: t.text) { newText in
                        Task {
                            await NetSchoolAPI.shared.putClassHomework(
                                server: auth.syncServerUrl,
                                classKey: auth.classSyncKey,
                                hwKey: t.key,
                                text: newText,
                                author: auth.studentName
                            )
                            await load()
                        }
                    }
                }
            }
        }
    }

    private func load() async {
        guard auth.studentId > 0 else { return }
        loading = true
        let dateStr = isoDayFmt.string(from: currentDate)
        async let hwTask = NetSchoolAPI.shared.getClassHomework(server: auth.syncServerUrl, classKey: auth.classSyncKey)
        async let lessonsTask = try? NetSchoolAPI.shared.getClassmeetings(studentId: auth.studentId, start: dateStr, end: dateStr)
        classHw = await hwTask
        let raw = (await lessonsTask) ?? []
        lessons = raw.filter { $0.isNoLessonSlot != true }.sorted { ($0.number ?? 99) < ($1.number ?? 99) }
        if dayOffset == 0 {
            auth.saveTodayLessonsForWidget(lessons)
            WidgetCenter.shared.reloadAllTimelines()
        }
        loading = false
    }
}

struct HwEditSheet: View {
    @Environment(\.dismiss) var dismiss
    let title: String
    @State var text: String
    let onSave: (String) -> Void

    init(title: String, initialText: String, onSave: @escaping (String) -> Void) {
        self.title = title
        self._text = State(initialValue: initialText)
        self.onSave = onSave
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Д/З для всего класса: \(title)") {
                    TextEditor(text: $text).frame(minHeight: 110)
                }
            }
            .navigationTitle("Изменить Д/З")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("Отмена") { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Сохранить") { onSave(text); dismiss() }
                }
            }
        }
    }
}

struct WeekView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var weekOffset = 0
    @State private var grouped: [(String, [ClassmeetingDto])] = []
    @State private var loading = false

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                HStack {
                    Button { weekOffset -= 1 } label: { Image(systemName: "chevron.left") }
                    Spacer()
                    Text(weekOffset == 0 ? "Текущая неделя" : "Неделя \(weekOffset > 0 ? "+\(weekOffset)" : "\(weekOffset)")")
                        .font(.headline)
                    Spacer()
                    Button { weekOffset += 1 } label: { Image(systemName: "chevron.right") }
                }
                .padding()

                if loading {
                    ProgressView().frame(maxHeight: .infinity)
                } else {
                    List {
                        ForEach(grouped, id: \.0) { day, items in
                            Section(day) {
                                ForEach(items) { l in
                                    HStack {
                                        Text("\(l.number.map { "\($0). " } ?? "")\(l.title)")
                                        Spacer()
                                        if !l.roomText.isEmpty {
                                            Text(l.roomText).font(.caption).foregroundStyle(.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .listStyle(.insetGrouped)
                    .refreshable { await load() }
                }
            }
            .navigationTitle("Расписание")
            .task(id: weekOffset) { await load() }
        }
    }

    private func load() async {
        guard auth.studentId > 0 else { return }
        loading = true
        let cal = Calendar.current
        let today = cal.date(byAdding: .weekOfYear, value: weekOffset, to: Date()) ?? Date()
        let weekday = (cal.component(.weekday, from: today) + 5) % 7
        let monday = cal.date(byAdding: .day, value: -weekday, to: today) ?? today
        let sunday = cal.date(byAdding: .day, value: 6, to: monday) ?? today
        let raw = (try? await NetSchoolAPI.shared.getClassmeetings(
            studentId: auth.studentId,
            start: isoDayFmt.string(from: monday),
            end: isoDayFmt.string(from: sunday)
        )) ?? []
        let dict = Dictionary(grouping: raw.filter { $0.isNoLessonSlot != true }) {
            String(($0.startTime ?? "").prefix(10))
        }
        grouped = dict.keys.sorted().map { k in
            (k, (dict[k] ?? []).sorted { ($0.number ?? 99) < ($1.number ?? 99) })
        }
        loading = false
    }
}
