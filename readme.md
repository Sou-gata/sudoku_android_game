# Sudoku - Android App

<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/app/src/main/res/drawable/app_icon.png" align="left"
width="200" hspace="10" vspace="10">

Welcome to Sudoku, the ultimate brain-teasing puzzle game designed to challenge and entertain Sudoku lovers of all skill levels! Whether you're a beginner learning the ropes or a seasoned Sudoku expert looking for a challenge, this app is perfect for you.

## What is Sudoku?

Sudoku is a classic logic-based number puzzle where players must fill a 9x9 grid with numbers from 1 to 9, ensuring that no number repeats in any row, column, or 3x3 subgrid. It’s a game of strategy, patience, and logical thinking that provides endless hours of fun!

## How to play

<ol>
    <li>Each row contains the numbers 1 to 9, without repetition.</li>
    <li>Each column contains the numbers 1 to 9, without repetition.</li>
    <li>Each 3x3 subgrid contains the numbers 1 to 9, without repetition.</li>
</ol>

#### Step-by-Step Guide

<ul>
    <li><b>Start with Given Numbers</b><br/>Each puzzle begins with some numbers already placed on the grid. These are your clues!</li>
    <li><b>Use Logic to Fill Empty Cells</b><br/>
    <ul>
        <li>Find a number that can only fit in one spot based on the given clues.</li>
        <li>Check the row, column, and 3x3 subgrid to ensure no duplicates.</li>
    </ul></li>
    <li><b>Use the "Note Mode"</b><br/>If you’re unsure about a number, write down small notes in empty cells to track possibilities.</li>
    <li><b>Look for Patterns & Eliminate Possibilities</b><br/>
    <ul>
        <li>If a number is missing in a row, column, or box, try to determine where it must go.</li>
        <li>Use techniques like Single Candidates, Naked Pairs, and X-Wing (advanced strategies).</li>
    </ul>
    </li>
    <li><b>Keep Going Until the Grid is Complete!</b><br/>If you get stuck, use hints or advance note</li>
</ul>

## What's New (v1.2.0)

-   <b>Undo Support</b> – Revert moves step-by-step during gameplay with a dedicated Undo button backed by a `GameViewModel` move history stack.
-   <b>Custom Canvas Board</b> – Replaced the nested view grid with a custom `SudokuBoardView` for crisp, lag-free rendering and instant cell selection.
-   <b>Guaranteed Unique Puzzles</b> – Added a solution-counting solver and 17-clue minimum cap so every generated puzzle has a single unique solution.
-   <b>Zero-Latency Audio</b> – Migrated sound effects from `MediaPlayer` to preloaded `SoundPool` for instant tap feedback.
-   <b>Modernized UI</b> – Refreshed light and dark color palettes, rounded tonal cards/buttons, and flat Material 3 surfaces.
-   <b>Performance & Reliability</b> – Added SQLite query indexes, background startup loading, process-death game restoration, `WindowInsetsControllerCompat` system bars, back navigation confirmation/pause prompts, and `Cursor`/`Vibrator` safety fixes.

## Features

-   <b>Multiple Difficulty Levels</b> – Choose from Easy, Medium, Hard, Expert and Nightmare to match your skill level.
-   <b>Daily Challenges & Events</b> – Solve daily calendar puzzles and limited-time event levels to earn medals.
-   <b>Auto-Save & Resume</b> – Never lose your progress, even if you exit the game or the app restarts.
-   <b>Undo & Hint System</b> – Step back through your moves anytime or use hints and advance notes when stuck.
-   <b>Error Highlighting</b> – Get visual feedback when placing incorrect numbers.
-   <b>Notes Mode</b> – Make notes just like in a real Sudoku book!
-   <b>Dark Mode & Modern UI</b> – Enjoy a clutter-free experience with a smooth, modern design.
-   <b>No Internet Required</b> – Play classic and daily puzzles anytime, anywhere – even offline!

## Support

For support, email sougatatalukdar77@gmail.com.

## 🔗 Links

[![instagram](https://img.shields.io/badge/instagram-E1306C?style=for-the-badge&logo=instagram&logoColor=white)](https://www.instagram.com/sougata_76/)
[![facebook](https://img.shields.io/badge/facebook-0165E1?style=for-the-badge&logo=facebook&logoColor=white)](https://www.facebook.com/sougata76)
[![facebook](https://img.shields.io/badge/linkedin-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/sougata76/)

## Screenshots

<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/1.jpg" align="left"
width="200" hspace="10" vspace="10">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/2.jpg" align="left"
width="200" hspace="10" vspace="10">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/3.jpg" align="left"
width="200" hspace="10" vspace="10">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/4.jpg" align="left"
width="200" hspace="10" vspace="10">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/5.jpg" align="left"
width="200" hspace="10" vspace="10">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/6.jpg" align="left"
width="200" hspace="10" vspace="10">
<br/>
<br>
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/7.jpg" align="left"
width="100" hspace="5" vspace="5">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/8.jpg" align="left"
width="100" hspace="5" vspace="5">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/9.jpg" align="left"
width="100" hspace="5" vspace="5">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/10.jpg" align="left"
width="100" hspace="5" vspace="5">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/11.jpg" align="left"
width="100" hspace="5" vspace="5">
<img src="https://raw.githubusercontent.com/Sou-gata/sudoku_android_game/refs/heads/main/screenshots/12.jpg" align="left"
width="100" hspace="5" vspace="5">
