# Planner App Android

> Милый персональный планировщик для Android с задачами, заметками и уютным дизайном в розово-лавандовых тонах.

---

## Содержание

- [О проекте](#о-проекте)
- [Возможности](#возможности)
- [Навигация](#навигация)
- [Быстрый старт](#быстрый-старт)
- [Требования](#требования)
- [Структура проекта](#структура-проекта)
- [Архитектура](#архитектура)
- [Технологии](#технологии)
- [Дизайн](#дизайн)
- [Лицензия](#лицензия)

---

## О проекте

Персональный планировщик на Kotlin с тремя экранами: главный с часами и задачами на сегодня, полный список задач и заметки. MVVM-архитектура с LiveData, данные хранятся в памяти без базы данных.

---

## Возможности

**Главный экран:** карточки с текущим временем и датой в реальном времени, список задач на сегодня с отметкой выполнения и зачёркиванием, декоративный персонаж.

**Задачи:** полный список с датой выполнения, добавление через FAB-кнопку, редактирование и удаление через режим редактирования, DatePicker для выбора даты, чекбокс с лавандовой заливкой при выполнении.

**Заметки:** список с названием, превью текста и датой создания, добавление через FAB-кнопку, редактирование по клику, удаление по долгому нажатию с диалогом подтверждения, новые заметки добавляются в начало списка.

---

## Навигация

Три экрана через BottomNavigationView + Jetpack Navigation Component. Стартовый экран — **Home**.

```
┌──────────────────────────────────┐
│  [Tasks]    [Home ★]    [Notes]  │
└──────────────────────────────────┘
     ↓            ↓            ↓
 TasksFragment  HomeFragment  NotesFragment
```

---

## Быстрый старт

```bash
# 1. Клонируйте репозиторий
git clone https://github.com/Topchikdan/WaifuDiary-Android.git
cd WaifuDiary-Android
```

2. Откройте проект в **Android Studio Hedgehog** или новее.
3. Дождитесь синхронизации Gradle.
4. Нажмите **Run ▶** или выполните:

```bash
./gradlew assembleDebug
```

5. Запустите на эмуляторе (API 21+) или физическом устройстве.

---

## Требования

| Компонент | Версия |
|---|---|
| Android Studio | Hedgehog (2023.1.1) или новее |
| Min SDK | API 21 (Android 5.0) |
| Target SDK | API 31 (Android 12) |
| JDK | 11+ |
| Kotlin | 1.9+ |

---

## Структура проекта

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/dialogpractice/
│   ├── MainActivity.kt          # точка входа, BottomNav + NavController
│   ├── HomeFragment.kt          # главный экран: время, дата, задачи
│   ├── TasksFragment.kt         # экран задач: список, CRUD, DatePicker
│   ├── NotesFragment.kt         # экран заметок: список, CRUD
│   ├── TasksViewModel.kt        # ViewModel задач (LiveData)
│   ├── NotesViewModel.kt        # ViewModel заметок (LiveData)
│   ├── TasksAdapter.kt          # RecyclerView адаптер задач
│   └── NotesAdapter.kt          # RecyclerView адаптер заметок
└── res/
    ├── layout/
    │   ├── activity_main.xml        # хост: NavHostFragment + BottomNav
    │   ├── fragment_home.xml
    │   ├── fragment_tasks.xml
    │   ├── fragment_notes.xml
    │   ├── item_task.xml            # элемент списка задач
    │   ├── item_note.xml            # элемент списка заметок
    │   ├── dialog_add_task.xml      # диалог добавления/редактирования задачи
    │   └── dialog_add_note.xml      # диалог добавления/редактирования заметки
    ├── navigation/
    │   └── nav_graph.xml            # граф навигации
    ├── menu/
    │   └── bottom_menu.xml          # пункты нижней навигации
    └── font/
        ├── comfortaa_regular.ttf
        └── comfortaa_bold.ttf
```

---

## Архитектура

Паттерн **MVVM**:

```
View (Fragment + Adapter)
    ↕  observe / call
ViewModel (LiveData)
    — TasksViewModel
    — NotesViewModel
```

- `LiveData` реактивно обновляет UI при изменении данных
- `activityViewModels()` — ViewModel разделяется между `HomeFragment` и `TasksFragment`
- Данные хранятся в памяти (без базы данных)

---

## Технологии

| Компонент | Описание |
|---|---|
| Kotlin | Основной язык |
| Jetpack Navigation | NavController + NavGraph |
| ViewModel + LiveData | MVVM, реактивное состояние |
| RecyclerView | Списки задач и заметок |
| Material Components | MaterialCardView, FloatingActionButton, BottomNavigationView |
| AlertDialog | Кастомные диалоги добавления/редактирования |
| DatePickerDialog | Выбор даты для задачи |
| Gradle (Kotlin DSL) | Система сборки |

---

## Дизайн

Единая палитра в розово-лавандовом стиле с шрифтом **Comfortaa**:

| Элемент | Цвет |
|---|---|
| Фон главного экрана | `#CBCEFF` (лавандовый) |
| Карточки / диалоги | `#F5EDFF` (светло-сиреневый) |
| Основной текст | `#CD79BF` (розово-лиловый) |
| Чекбокс (активный) | `#D896E8` (светло-фиолетовый) |
| Кнопка Save | `#E896D8` (розовый) |
| Кнопка Close | `#EF92E0` (розовый, круглая) |
| Разделители | `#CBCEFF` (лавандовый) |

Все карточки оформлены с пунктирной рамкой и скруглёнными углами (radius: 28–32dp).

---

## Лицензия

Не указана.

---

<div align="center">
  <a href="https://github.com/Topchikdan/WaifuDiary-Android/stargazers">Поставьте звезду, если проект полезен!</a>
</div>
