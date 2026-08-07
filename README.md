# KrishnaDocs

A fully offline Android app for storing PDF and text files locally,
writing your own notes and saving them as PDFs, and searching everything by
title. No internet permission, no account, nothing leaves the device.

*Hare Krishna* — developed by **Śrī Rāntū** ([GitHub](https://github.com/RantuSamadder)).

## How it works

- On launch you'll see a brief **"Hare Krishna"** splash screen, then the
  document list.
- Tap **+** for two options:
  - **Import PDF or text file** — pick one or more `.pdf` / `.txt` files
    with Android's built-in file picker.
  - **Write new document** — type a Heading and a Body, then Save. The app
    renders it into a PDF (using Android's built-in `PdfDocument` API — no
    extra libraries) and saves it just like an imported file.
- Every file is **copied**/generated into the app's own private storage
  (`/data/data/com.example.localdocs/files/documents/`), so it keeps working
  even if you delete the original from Downloads, move it, etc.
- Each item is recorded in a local Room (SQLite) database: title, type,
  size, date added.
- The search box at the top filters the list by title as you type.
- Tapping a text file opens a simple in-app reader. Tapping a PDF (imported
  or written) hands it off to any PDF viewer app you already have installed.
- **Editing:** documents you wrote in-app show a pencil icon — tap it to
  reopen the Heading/Body editor, make changes, and save; the same PDF
  entry is updated in place instead of creating a duplicate. Imported
  files don't have an editable source, so they don't show the pencil icon.
- **Text formatting:** select text in the Body field and use the toolbar
  (Bold / Italic / Underline / Bullet list) to format it. It uses simple
  markup under the hood (`**bold**`, `*italic*`, `_underline_`, `- ` for
  bullets) and renders it properly in the exported PDF. Tap the eye icon
  to preview how it'll look before saving.
- **Groups:** long-press any document to enter selection mode, tick more
  documents, then tap the folder icon in the top bar and name a group.
  Grouped documents appear under their group's heading in the list;
  everything else stays under an unlabeled section at the top. (Search
  results are shown as one flat list regardless of grouping.)
- The trash icon removes both the database entry and the file on disk.
- The **ⓘ info icon** in the top bar opens an About screen with developer
  credit and the GitHub link.

No storage permission is requested — importing uses Android's Storage
Access Framework, which doesn't need one.

> **Note:** this update changed the database schema (new columns for
> editable source text and groups). The app wipes and recreates its local
> database on first launch after updating, so any documents saved with the
> previous version of the app will need to be re-imported/re-written.

## How to build it (step by step)

1. **Install Android Studio** (free): https://developer.android.com/studio
2. Open Android Studio → **Open** → select the `LocalDocsApp` folder (the one
   containing this README).
3. Let it "Sync" — the first sync downloads Gradle and all dependencies, so
   it needs an internet connection *once*. This can take a few minutes.
   - If Android Studio asks about the Gradle wrapper / offers to fix it,
     accept — the wrapper jar binary isn't included in this project, so
     Android Studio will regenerate it automatically.
4. Connect an Android phone via USB (with USB debugging enabled in
   Developer Options) — or create a virtual device via **Device Manager**.
5. Click the green **Run ▶** button. The app installs and launches.

After that first build, the app itself never needs the internet again.

## Project layout

```
app/src/main/java/com/example/localdocs/
  MainActivity.kt          list screen, search, selection/groups, navigation
  SplashScreen.kt           the "Hare Krishna" splash screen
  ComposeDocumentScreen.kt  Heading + Body editor (formatting toolbar, preview, edit-in-place)
  AboutScreen.kt             developer credit + GitHub link
  FileViewModel.kt          connects UI to the repository/database
  data/
    FileEntity.kt          one row = one stored document (+ editable source text, group)
    GroupEntity.kt          one row = one named group
    FileDao.kt              search-by-title query, update, group assignment
    GroupDao.kt              group queries
    AppDatabase.kt            Room database setup
    FileRepository.kt         imports files, renders styled text to PDF, creates groups
    MarkdownLite.kt           shared **bold**/*italic*/_underline_/bullet parser
```

## Easy things to customize

- **App name**: `app/src/main/res/values/strings.xml`
- **Colors**: `app/src/main/java/com/example/localdocs/ui/theme/Theme.kt`
- **Supported file types**: edit the `when` block in
  `FileRepository.kt` → `importFile()` to allow more extensions (e.g. `.docx`).
- **In-app PDF rendering**: right now PDFs open in an external app. If you
  later want to render PDFs *inside* the app, Android's built-in
  `PdfRenderer` class can do that without any extra libraries — ask and I
  can add it.
