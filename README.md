# Conquista Foco

An Android focus and digital-awareness app whose home screen combines a focus timer with a small panoramic garden diorama. Capi moves autonomously; the user observes the garden and swipes horizontally.

## V1 contract

The functional V1 is frozen and local-first: portrait orientation, no account or login, no virtual currency, no streaks, no joystick, no user-controlled Capi, and no ads during a focus session. The authoritative decisions are in docs/15_ESPECIFICACAO_CONGELADA_V1.md.

## Stack and verification

Kotlin, Jetpack Compose, Room, DataStore and Android Gradle Plugin. The project targets compileSdk/targetSdk 36 and minSdk 26.

On 2026-12-07, the official Gradle wrapper ran with JDK 21.0.11 and the local Android SDK:

    .\gradlew.bat --no-daemon test

Result: BUILD SUCCESSFUL, 57 actionable tasks executed. No local.properties or machine-specific configuration was added to the repository. Emulator/device acceptance remains a separate step.

## AI-assisted development — Vibe Coding

This repository is an individualized agent-assisted case for a specification-frozen product. The useful workflow is to read the frozen decisions first, implement one state/interaction at a time, run the Gradle test suite, and reject “helpful” scope growth that contradicts V1. The Android build pass is recorded as evidence; it does not claim Play Store publication, device testing or release credentials.
