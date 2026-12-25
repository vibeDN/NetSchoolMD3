import SwiftUI

struct MainTabView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var showSettings = false

    var body: some View {
        TabView {
            DayView()
                .tabItem { Label("День", systemImage: "calendar") }
            WeekView()
                .tabItem { Label("Расписание", systemImage: "calendar.day.timeline.left") }
            WorkView()
                .tabItem { Label("Д/З", systemImage: "checklist") }
            ResultsView()
                .tabItem { Label("Итоги", systemImage: "star.fill") }
            MailView()
                .tabItem { Label("Сообщения", systemImage: "envelope.fill") }
        }
        .sheet(isPresented: $showSettings) {
            SettingsSheet()
        }
        .overlay(alignment: .topTrailing) {
            Button {
                showSettings = true
            } label: {
                Image(systemName: "gearshape.fill")
                    .padding(10)
                    .background(.ultraThinMaterial, in: Circle())
            }
            .padding(.trailing, 16)
            .padding(.top, 4)
        }
    }
}

struct SettingsSheet: View {
    @EnvironmentObject var auth: AuthStore
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section("Аккаунт") {
                    LabeledContent("Ученик", value: auth.studentName)
                    LabeledContent("Регион", value: auth.serverName)
                }
                Section("Синхронизация Д/З класса") {
                    TextField("Сервер", text: $auth.syncServerUrl)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                    TextField("Ключ класса", text: $auth.classSyncKey)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                }
                Section {
                    Button("Выйти из аккаунта", role: .destructive) {
                        auth.logout()
                        dismiss()
                    }
                }
            }
            .navigationTitle("Настройки")
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Готово") { dismiss() }
                }
            }
        }
    }
}
