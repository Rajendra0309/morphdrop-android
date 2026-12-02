<div align="center">
  <img src="app/src/main/ic_launcher-playstore.png" alt="MorphDrop Logo" width="120" style="border-radius: 20px;"/>

  <h1>MorphDrop</h1>

  <p><strong>Drop. Transform. Done.</strong></p>
  <p>A modern, 100% offline Android file converter built with privacy and simplicity at its core.</p>
  
  <p>
    <a href="https://github.com/Rajendra0309/morphdrop-android/releases" style="text-decoration:none;"><img src="https://img.shields.io/github/v/release/Rajendra0309/morphdrop-android?style=flat-square&color=6f42c1&logo=github" alt="GitHub Release"></a>
    <a href="LICENSE" style="text-decoration:none;"><img src="https://img.shields.io/github/license/Rajendra0309/morphdrop-android?style=flat-square&color=28a745&logo=apache" alt="License"></a>
  </p>
</div>

---

## Overview

**MorphDrop** is an offline-first utility app that allows you to convert documents and images directly on your device. No internet required, no data collection, and no file size limits. It leverages powerful libraries like Apache PDFBox and native document parsers to handle complex file transformations locally and securely, while ensuring a premium user experience with a modern Material 3 design language.

---

## Table of Contents

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Features](#features)
- [Supported Conversions](#supported-conversions)
- [Installation & Setup](#installation--setup)
- [Tech Stack](#tech-stack)
- [Special Thanks](#special-thanks)

---

## Screenshots

<div align="center">
  <table style="margin: 0 auto; border-collapse: collapse;">
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>Welcome Screen</b><br><br>
        <img src="Screenshots/welcome.png" alt="Welcome Screen" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Home Screen</b><br><br>
        <img src="Screenshots/home.png" alt="Home Screen" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Conversion Setup</b><br><br>
        <img src="Screenshots/conversion_setup.png" alt="Conversion Setup" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
    </tr>
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>History Screen</b><br><br>
        <img src="Screenshots/history.png" alt="History" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Search & Filter</b><br><br>
        <img src="Screenshots/search.png" alt="Search" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Settings & Themes</b><br><br>
        <img src="Screenshots/settings.png" alt="Settings" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
    </tr>
  </table>
</div>

---

## Features

### Latest Updates (v2.0.0)

> - **Complete Neo-Brutalist Redesign** — A full visual and motion rebuild: ink borders, hard shadows, pastel category fills, and a dark theme by inversion. Neo-Brutalist (default) and System themes.
> - **New App Icon & Splash Screen** — Yellow neo-brutalist document + arrow icon, monochrome and notification icons, and a single yellow splash screen for light and dark themes.
> - **Motion Throughout** — Shared-element transitions, press effect on cards and buttons, dock-rise tab switches, long-press tool-info popup, and predictive back.
> - **Redesigned Home, History & Settings** — Minimal tool cards, collapsible sections, corner-tile drop zone, border-only chips, and a polished onboarding with moving Lottie animations.
> - **Back Flow & Haptics** — Home + back exits, History/Settings + back goes Home first; haptics on/off toggle, tap sound removed.

<br>
<details>
<summary><b>Previous updates (v1.7.0)</b></summary>
<br>

> - **8 New Tools, 42 in Total** — Audio Converter, Audio Trimmer, Video to Audio, Create ZIP, Extract ZIP, Create TAR.GZ, Extract TAR.GZ, and Extract 7z.
> - **Audio Conversion & Trimming** — Convert audio formats, extract audio tracks from video (WAV/M4A output), or trim audio clips offline with millisecond precision.
> - **Archive Creation & Extraction** — Create ZIP and TAR.GZ archives with multi-file support, and extract ZIP, TAR.GZ, and 7z archives with content previews and safety limits.
> - **Share Picker & Multi-File Selection** — Shared files open directly in the Home tool picker with viewer shortcuts; add multiple files on config screens.
> - **Smoother Home Navigation** — Fluid header collapse driven by finger scroll deltas for a seamless browsing experience.

</details>

<br>
<details>
<summary><b>Previous updates (v1.6.0)</b></summary>
<br>

> - **13 New Tools, 34 in Total** — PDF to Text, PDF to Word, PDF to Excel, PDF to CSV, Excel to CSV, CSV to Excel, CSV to PDF, OCR to Searchable PDF, Sign PDF, Photo & Signature Studio, QR Code Studio, HEIC to Image, and Resize Images.
> - **Searchable PDFs, Including Devanagari** — Turn scans into PDFs with a real, selectable text layer in English and Hindi/Marathi, readable by any PDF reader.
> - **Sign PDFs on Device** — Draw a signature or pick one from photos and stamp it on one page or every page, with a live preview before applying.
> - **Photo & Signature Studio** — Exam-ready photo and signature sizing with exact KB targets (e.g. 100 KB) for application forms.
> - **QR Code Studio** — Create QR codes and scan them from the camera or an image, fully offline.
> - **Cleaner Home** — A decluttered Home with a quick-return header (hides on scroll down, returns on any scroll up), search that keeps focus, and your scroll position and filter kept when you come back from a tool.
> - **History Convert Again** — Re-run any past conversion from History with the same file and settings, including saved Compress presets.
> - **Consistent Tool Screens** — Every PDF tool now shares the same file picker, sticky action button, and spacing as the rest of the app.

</details>

<br>
<details>
<summary><b>Previous updates (v1.5.0)</b></summary>
<br>

> - **Ember Design Language** — Modern, warm aesthetic with responsive tablet/foldable layouts, comfortable screen paddings, and dynamic Android 12+ wallpaper palette theming.
> - **Rich Markdown to PDF Engine** — Full rendering overhaul supporting tables, inline/block math equations, syntax-highlighted code blocks, blockquotes, and task checklists.
> - **Quick Presets & Reading Continuation** — One-tap conversion via saved tool presets (long-press cards) and Home resume-reading card for your last opened PDF.
> - **Streamlined APK Footprint** — Reduced release download size by >70% (from 73MB to ~21MB) via 64-bit architecture optimization and R8 bytecode shrinking.
> - **History Multi-Select & Pinning** — Bulk log deletion with instant undo, combined with pinned-to-top ordering for favorite conversions.

</details>

<br>
<details>
<summary><b>Home Screen Widgets & Quick Actions</b></summary>
<br>

- **Glance AppWidget Suite** — Choose between Combined (Actions + History), Quick Tools (Launchpad), or Conversion History widgets.
- **Event-Driven Sync** — Instant widget updates whenever conversions finish, with zero periodic wakeups for maximum battery life.
- **Launcher Shortcuts** — Quick static actions available directly from your home screen launcher.

</details>

<details>
<summary><b>Document & Markdown Tools</b></summary>
<br>

- **Markdown to PDF** — Convert rich markdown files into formatted PDFs complete with tables, math equations, code blocks, blockquotes, and checklists.
- **Markdown Viewer** — Clean reader for `.md` files with formatted tables, code blocks, and system-wide "Open With" integration.
- **Markdown Editor** — Split-pane or full-screen editor with debounced live preview, formatting toolbar, and keyboard shortcuts.
- **Text to PDF** — Convert plain text files into cleanly formatted PDF documents.

</details>

<details>
<summary><b>Batch PDF & Advanced Tools</b></summary>
<br>

- **Batch Operations** — Multi-file processing for compress, watermark, page numbers, password protection, rotate, and merge.
- **Watermark Tool** — Stamp custom text or image watermarks with adjustable opacity, angle, and position.
- **Page Numbers** — Add customizable page numbers with multiple formats, positions, and cover page skip.
- **Target Size Compression** — Smart heuristic image downsampling to compress PDFs to exact target sizes (e.g., 2MB, 5MB).

</details>

<details>
<summary><b>Privacy & Security Tools</b></summary>
<br>

- **Metadata Inspector** — View hidden EXIF and GPS data in photos and documents.
- **Metadata Scrubber** — Remove all tracking data with a single tap for secure sharing.
- **Metadata Editor** — Modify dates, locations, and author info to protect your identity.
- **PDF Encryption** — Add or remove passwords and permissions on PDF documents.

</details>

<details>
<summary><b>Image & Text Utilities</b></summary>
<br>

- **On-Device OCR** — Extract selectable text from single images or batch process multiple scans offline using Google ML Kit.
- **Image Converter** — Convert between PNG, JPG, WebP, and BMP formats with quality controls.
- **Batch Processing** — Convert hundreds of images simultaneously into organized folders.
- **Interactive Cropping** — Crop and rotate images directly inside the workbench before saving.

</details>

<details>
<summary><b>Core & Architecture</b></summary>
<br>

- **100% Offline** — Zero internet permissions required for conversions. Files never leave your device.
- **In-App Updater** — Seamlessly check and download latest releases directly from GitHub.
- **Privacy-First** — No data collection and absolutely no analytics tracking.
- **Background Processing** — Long-running conversions run reliably in the background via `WorkManager`.
- **History Tracker** — Persistent record of past conversions with matched tool icons and output shortcuts.

</details>

---

## Supported Conversions

<details>
<summary><b>Document Conversions</b></summary>
<br>

| From | To |
| :--- | :--- |
| PDF | Images (PNG, JPG) |
| Images (PNG, JPG, WebP, BMP) | PDF |
| Excel (XLSX) | PDF |
| Excel (XLSX) | CSV |
| CSV | Excel (XLSX), PDF |
| Text (TXT) | PDF |
| Markdown (MD) | PDF |
| PDF | Text (TXT), Word (DOCX), Excel (XLSX), CSV |
| Image / Scanned Document | Selectable Text (OCR / Batch OCR), Searchable PDF |
| PDF | Signed PDF (drawn or photo signature) |
| Multiple PDFs | Batch Compressed, Watermarked, Numbered, Encrypted, Rotated, Merged |

</details>

<details>
<summary><b>Image Conversions</b></summary>
<br>

| From | To |
| :--- | :--- |
| PNG | JPG, WebP, BMP |
| JPG | PNG, WebP, BMP |
| WebP | PNG, JPG, BMP |
| BMP | PNG, JPG, WebP |
| HEIC | JPG, PNG |

</details>

---

## Installation & Setup

### Prerequisites
- Android Studio Ladybug (2024.2) or newer
- JDK 17+
- Android Device/Emulator (API 26+)

### Building from Source

1. **Clone the Repository**
   ```bash
   git clone https://github.com/Rajendra0309/morphdrop-android.git
   cd morphdrop-android
   ```

2. **Open in Android Studio**
   Sync the project with Gradle files.

3. **Build the Application**
   ```bash
   ./gradlew assembleDebug
   ```
4. **Install** the debug APK on your device or emulator.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **UI** | Jetpack Compose + Material 3 (Material You) |
| **Home Widgets** | Jetpack Glance AppWidget API |
| **Markdown** | Markwon + Prism4j Syntax Highlighting |
| **OCR Engine** | Google ML Kit Text Recognition |
| **Language** | Kotlin 2.0.x |
| **Architecture** | MVVM + Clean Architecture |
| **DI** | Hilt (Dagger Hilt) |
| **Database** | Room (Local History & Favorites) |
| **Background** | WorkManager (Foreground Service Support) |
| **PDF Engine** | Apache PDFBox Android |
| **Office Docs** | Native OOXML & XmlPullParser Engine |
| **Image Proc** | Coil + Android Bitmap API |

---

## Special Thanks

MorphDrop stands on the shoulders of several excellent open-source projects. Sincere thanks to:

| Project | Description |
| :--- | :--- |
| **[Apache PDFBox](https://pdfbox.apache.org/)** | Core engine for PDF manipulation and processing. |
| **[Jetpack Compose](https://developer.android.com/compose)** | Modern UI toolkit allowing a beautiful, responsive design. |

---

<div align="center">
  <p>Licensed under <a href="LICENSE">Apache License 2.0</a></p>
</div>