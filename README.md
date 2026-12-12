# RemoteWork (Android)

An offline-first Kotlin and Jetpack Compose Android application built from the curated **Remote Work Sources (19 repositories)** collection.

## Features

- **Discover**: Overview of 900+ remote-friendly tech companies, 1,387 remote job postings, 342 job boards, and 401 digital nomad & remote-work resources, plus featured companies, regional job breakdowns, and tech stack shortcuts.
- **Companies Directory**: Search and filter 900 companies by region, remote policy (`Fully Remote`, `Remote First`, `Hybrid`, `Remote Friendly`), company size, technology stack, **Remote-Led** leadership proximity (`remote-1`), and **Globally-Competitive Compensation** (`established-remote`), with detailed company profiles.
- **Remote Jobs**: Browse, search, filter by region, save, and open 1,387 remote job postings (`remote-jobs-1`).
- **Boards & Playbook**: Switch between 342 categorized job boards/aggregators/freelance platforms and 401 articles, remote tools, digital nomad guides, interview prep resources, and visa sponsorship hubs.
- **Saved & Source Catalog**: Bookmark companies, jobs, boards, and guides locally with DataStore, switch Light/Dark/System themes, and inspect all 19 upstream repositories and license attributions (`sources/SOURCES.md`).

## Tech Stack

- **Language**: Kotlin (JDK 21)
- **UI**: Jetpack Compose + Material 3 (Adaptive `NavigationBar` / `NavigationRail`, `Red Hat Display` & `Atkinson Hyperlegible` typography)
- **Navigation**: Type-safe Navigation Compose (`@Serializable` routes)
- **Persistence**: Jetpack DataStore Preferences + bundled JSON assets (`app/src/main/assets/`)
- **Build**: Gradle 9.3.1, AGP 9.1.1
