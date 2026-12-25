import SwiftUI

struct WorkView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var items: [AssignmentDto] = []
    @State private var onlyHw = false
    @State private var statusFilter = "all"
    @State private var loading = false

    private var filtered: [AssignmentDto] {
        items.filter { a in
            let hasMark = (a.result ?? 0) > 0
            switch statusFilter {
            case "none": return !hasMark && a.duty != true
            case "graded": return hasMark
            case "duty": return a.duty == true
            default: return true
            }
        }
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Picker("Статус", selection: $statusFilter) {
                    Text("Все").tag("all")
                    Text("Без оценки").tag("none")
                    Text("Оценка").tag("graded")
                    Text("Просрочено").tag("duty")
                }
                .pickerStyle(.segmented)
                .padding(.horizontal)
                .padding(.bottom, 8)

                if loading {
                    ProgressView().frame(maxHeight: .infinity)
                } else {
                    List(filtered) { a in
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text(a.subjectName ?? "").font(.caption.bold()).foregroundStyle(Color.accentColor)
                                if a.duty == true {
                                    Text("Просрочено").font(.caption2.bold())
                                        .padding(.horizontal, 6).padding(.vertical, 2)
                                        .background(Color.red.opacity(0.2), in: RoundedRectangle(cornerRadius: 6))
                                }
                                Spacer()
                                if let r = a.result, r > 0 {
                                    Text(r.truncatingRemainder(dividingBy: 1) == 0 ? "\(Int(r))" : "\(r)")
                                        .font(.caption.bold())
                                        .padding(.horizontal, 8).padding(.vertical, 2)
                                        .background(Color.accentColor.opacity(0.2), in: RoundedRectangle(cornerRadius: 6))
                                }
                            }
                            Text(a.title).font(.body.weight(.medium))
                            Text("Срок: \(a.dateOnly) • Вес: \(a.weight ?? 10)")
                                .font(.caption).foregroundStyle(.secondary)
                        }
                    }
                    .listStyle(.insetGrouped)
                    .refreshable { await load() }
                }
            }
            .navigationTitle("Д/З")
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Toggle("Только ДЗ", isOn: $onlyHw)
                        .onChange(of: onlyHw) { _ in Task { await load() } }
                }
            }
            .task { await load() }
        }
    }

    private func load() async {
        guard auth.studentId > 0 else { return }
        loading = true
        items = ((try? await NetSchoolAPI.shared.getAssignments(studentId: auth.studentId, onlyHw: onlyHw)) ?? [])
            .sorted { $0.dateOnly > $1.dateOnly }
        loading = false
    }
}

struct ResultsView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var totals: [SubjectTotalDto] = []
    @State private var terms: [TermDto] = []
    @State private var selectedSubject: SubjectTotalDto?
    @State private var loading = false

    var body: some View {
        NavigationStack {
            Group {
                if loading {
                    ProgressView()
                } else {
                    List(totals) { t in
                        HStack {
                            Text(t.subjectName ?? "Предмет").font(.subheadline.weight(.medium))
                            Spacer()
                            let tm = t.termTotals ?? t.termMarks ?? []
                            ForEach(0..<4, id: \.self) { idx in
                                Text(idx < tm.count ? (tm[idx].mark ?? "—") : "—")
                                    .frame(width: 24)
                                    .font(.caption.monospacedDigit())
                            }
                            Text(t.finalMark ?? t.yearMark ?? "—")
                                .frame(width: 28)
                                .font(.subheadline.bold())
                        }
                        .contentShape(Rectangle())
                        .onTapGesture { selectedSubject = t }
                    }
                    .listStyle(.insetGrouped)
                    .refreshable { await load() }
                }
            }
            .navigationTitle("Итоги")
            .sheet(item: $selectedSubject) { subj in
                GradeSimulatorSheet(subject: subj, terms: terms)
            }
            .task { await load() }
        }
    }

    private func load() async {
        guard auth.studentId > 0 else { return }
        loading = true
        if let edus = try? await NetSchoolAPI.shared.getEducation(studentId: auth.studentId),
           let sy = (edus.first(where: { $0.isAddSchool != true }) ?? edus.first)?.schoolYearId {
            async let tReq = try? NetSchoolAPI.shared.getTerms(studentId: auth.studentId, schoolYearId: sy)
            async let totReq = try? NetSchoolAPI.shared.getTotals(studentId: auth.studentId, schoolYearId: sy)
            terms = (await tReq) ?? []
            totals = ((await totReq) ?? []).sorted { ($0.subjectName ?? "") < ($1.subjectName ?? "") }
        }
        loading = false
    }
}

struct GradeSimulatorSheet: View {
    @EnvironmentObject var auth: AuthStore
    @Environment(\.dismiss) var dismiss
    let subject: SubjectTotalDto
    let terms: [TermDto]

    struct SimEntry: Identifiable {
        let id = UUID()
        let mark: Int
        let weight: Int
        let title: String
        let fake: Bool
    }

    @State private var entries: [SimEntry] = []
    @State private var fakeMode = false
    @State private var selectedWeight = 10

    private var avg: Double? {
        let tw = entries.reduce(0) { $0 + $1.weight }
        guard tw > 0 else { return nil }
        return Double(entries.reduce(0) { $0 + $1.mark * $1.weight }) / Double(tw)
    }

    var body: some View {
        NavigationStack {
            List {
                Section {
                    HStack {
                        Text("Средний балл")
                        Spacer()
                        Text(avg.map { String(format: "%.2f (итог %d)", $0, Int($0.rounded())) } ?? "—")
                            .font(.headline)
                    }
                    if !fakeMode {
                        Button("Узнать возможную") { fakeMode = true }
                    } else {
                        Picker("Вес", selection: $selectedWeight) {
                            ForEach([10, 20, 30, 50], id: \.self) { w in Text("вес \(w)").tag(w) }
                        }.pickerStyle(.segmented)
                        HStack {
                            ForEach([5, 4, 3, 2], id: \.self) { g in
                                Button("+\(g)") {
                                    entries.insert(SimEntry(mark: g, weight: selectedWeight, title: "Фейк-оценка", fake: true), at: 0)
                                }
                                .buttonStyle(.borderedProminent)
                            }
                        }
                    }
                }
                Section("Оценки") {
                    ForEach(entries) { e in
                        HStack {
                            Text("\(e.mark)").font(.headline)
                                .foregroundStyle(e.fake ? Color.purple : Color.accentColor)
                            VStack(alignment: .leading) {
                                Text(e.title)
                                Text("вес \(e.weight)").font(.caption).foregroundStyle(.secondary)
                            }
                        }
                    }
                    .onDelete { idx in
                        if fakeMode { entries.remove(atOffsets: idx) }
                    }
                }
            }
            .navigationTitle(subject.subjectName ?? "Оценки")
            .toolbar {
                ToolbarItem(placement: .confirmationAction) { Button("Закрыть") { dismiss() } }
            }
            .task { await loadMarks() }
        }
    }

    private func loadMarks() async {
        guard let termId = (terms.first(where: { $0.isCurrent == true }) ?? terms.last)?.effectiveId,
              let perf = try? await NetSchoolAPI.shared.getSubjectPerf(studentId: auth.studentId, subjectId: subject.subjectId, termId: termId) else { return }
        let raw = (perf.marks ?? []) + (perf.results ?? [])
        entries = raw.compactMap { m in
            guard let v = m.mark ?? m.value ?? m.result else { return nil }
            return SimEntry(mark: Int(v), weight: m.weight ?? 10, title: m.assignmentName ?? m.assignmentTypeName ?? "Оценка", fake: false)
        }
    }
}

struct MailView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var box = "INBOX"
    @State private var messages: [MailMessageDto] = []
    @State private var loading = false

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Picker("Папка", selection: $box) {
                    Text("Входящие").tag("INBOX")
                    Text("Отправленные").tag("SENT")
                    Text("Удалённые").tag("DELETED")
                }
                .pickerStyle(.segmented)
                .padding(.horizontal)
                .padding(.bottom, 8)
                .onChange(of: box) { _ in Task { await load() } }

                if loading {
                    ProgressView().frame(maxHeight: .infinity)
                } else {
                    List(messages) { m in
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text(m.author?.name ?? "Отправитель").font(.caption.bold()).foregroundStyle(Color.accentColor)
                                Spacer()
                                Text(String((m.sent ?? "").prefix(10))).font(.caption).foregroundStyle(.secondary)
                            }
                            Text(m.subject ?? "(Без темы)").font(.subheadline.weight(m.read == true ? .regular : .bold))
                        }
                    }
                    .listStyle(.insetGrouped)
                    .refreshable { await load() }
                }
            }
            .navigationTitle("Сообщения")
            .task { await load() }
        }
    }

    private func load() async {
        guard auth.studentId > 0 else { return }
        loading = true
        messages = (try? await NetSchoolAPI.shared.getMail(studentId: auth.studentId, box: box)) ?? []
        loading = false
    }
}
