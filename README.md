# Terminal Text Buffer

A terminal text buffer implementation in Kotlin — the core data structure that terminal emulators use to store and manipulate displayed text.

Built as part of the JetBrains internship application for the project *"Integration of an external terminal emulator into the IntelliJ Terminal"*.

## Overview

When a shell sends output, the terminal emulator updates a text buffer, and the UI renders it. This project implements that buffer: a grid of character cells, each with a character, colors, and style flags, plus a cursor that tracks where the next character will be written.

The buffer has two logical parts:
- **Screen** — the visible area (e.g., 80×24), where text is written and edited
- **Scrollback** — lines that scrolled off the top, preserved for history

## Features

### Core
- Configurable width, height, and scrollback limit
- Text attributes: 16 ANSI colors (foreground/background) + bold, italic, underline
- Cursor movement with boundary clamping
- **Write mode** — overwrite existing content at cursor position
- **Insert mode** — push existing content right, with automatic line wrapping
- Fill line with a character
- Insert empty lines at bottom (scroll)
- Clear screen / clear all (screen + scrollback)
- Content access — read characters, attributes, lines, or full screen as strings

### Bonus
- **Wide characters** — CJK ideographs and emoji correctly occupy 2 cells, with placeholder handling and cleanup when overwriting half of a wide character
- **Resize with reflow** — wrapped lines are joined and re-wrapped to the new width; non-wrapped lines are preserved as-is

## Project Structure

```
src/main/kotlin/terminalbuffer/
├── TerminalBuffer.kt      Main class — full buffer API
├── TerminalLine.kt         Single line: array of cells + wrap flag
├── CharacterCell.kt        One cell: character, width, attributes
├── TextAttributes.kt       Foreground, background, styles
├── TerminalColor.kt        Sealed class: Default or one of 16 ANSI colors
├── TextStyle.kt            Enum: BOLD, ITALIC, UNDERLINE
├── CursorPosition.kt       Data class: column, row
├── UnicodeWidth.kt         Wide character detection (CJK, emoji, combining marks)
└── Main.kt                 Interactive demo

src/test/kotlin/terminalbuffer/
├── TerminalBufferBasicTest.kt
├── TerminalBufferCursorTest.kt
├── TerminalBufferAttributesTest.kt
├── TerminalBufferWriteTest.kt
├── TerminalBufferInsertTest.kt
├── TerminalBufferScrollTest.kt
├── TerminalBufferClearTest.kt
├── TerminalBufferContentTest.kt
├── TerminalBufferWideCharTest.kt
├── TerminalBufferResizeTest.kt
├── TerminalLineTest.kt
└── UnicodeWidthTest.kt
```

## Build & Run

**Requirements:** Java 17+

```bash
# Build
./gradlew build

# Run tests (134 tests)
./gradlew test

# Run demo
./gradlew run
```

## Quick Example

```kotlin
val buf = TerminalBuffer(80, 24)

// Write text
buf.writeText("Hello, Terminal!")

// Style it
buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
buf.setStyles(setOf(TextStyle.BOLD))
buf.setCursorPosition(0, 1)
buf.writeText("Red and bold")

// Insert mode — pushes existing text right
buf.setCursorPosition(0, 0)
buf.insertText(">>> ")
// Line 0 is now: ">>> Hello, Terminal!"

// Wide characters work correctly
buf.setCursorPosition(0, 2)
buf.writeText("CJK: 世界")  // Each CJK char occupies 2 cells

// Read content
println(buf.getScreenContent())
```

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| `String` for character storage | Supports grapheme clusters (emoji, combining marks), unlike `Char` which is only 16-bit |
| Single `ArrayDeque` for scrollback + screen | O(1) scroll operations, simple absolute-row indexing |
| Immutable `TextAttributes` data class | Safe sharing between cells, correct `equals()`/`hashCode()` for free |
| Wide char: primary + placeholder cells | Matches real terminal emulators (Windows Terminal, WezTerm) |
| `isWrapped` flag drives resize reflow | Only soft-wrapped lines get re-wrapped; hard line breaks stay separate |

## Testing

134 unit tests covering:
- Construction, cursor movement, boundary clamping
- Write and insert modes with edge cases
- Attribute management and per-cell attribute tracking
- Scrolling, scrollback limits, clear operations
- Content access from screen and scrollback
- Wide characters: CJK, emoji, overwriting half of a wide char, fill
- Resize with reflow, cursor adjustment, wide chars at boundaries

## Tech Stack

- **Language:** Kotlin 2.0
- **Build:** Gradle 8.10
- **Testing:** kotlin.test + JUnit 5
- **External libraries:** None (except testing framework)
