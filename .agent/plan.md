# Project Plan

Health Lab 361° - A dual-sided health app for patients and hospital dispatchers. Features include an Uber-like emergency response system (no emergency numbers, uses hospital hotlines), real-time tracking, first aid instructions, football injury guidance, and a hydration tracker. Material Design 3, Kenya-focused. Safety disclaimers and specific first aid/injury modules required. HydrateSmart 361° logic included. Patient and Dispatcher roles.

## Project Brief

# Project Brief: Health Lab 361°

Health Lab 361° is a dual-sided health emergency and wellness platform tailored for the Kenyan market. It bridges the gap between patients and hospital dispatchers by providing an "Uber-like" emergency response experience using direct hospital hotlines, alongside proactive health tracking tools.

## Features
- **Smart Emergency Dispatch:** An Uber-like request system that connects users directly to hospital dispatchers via hotlines (bypassing generic emergency numbers) for rapid ambulance or medical unit deployment.
- **Real-Time Response Tracking:** Live GPS tracking that allows patients to see the real-time location and estimated time of arrival of the dispatched medical unit.
- **Medical & Sports Injury Guides:** A curated library of first aid instructions and specialized guidance for football-related injuries, designed for quick access during emergencies.
- **Kenya-Focused Hydration Tracker:** A daily water intake monitor with localized reminders to ensure optimal health in the Kenyan climate.

## High-Level Technical Stack
- **Kotlin:** The core programming language for modern, safe, and concise Android development.
- **Jetpack Compose:** A modern toolkit for building native Material Design 3 UIs.
- **Jetpack Navigation 3:** Used for robust, state-driven navigation across the patient and dispatcher interfaces.
- **Compose Material Adaptive:** Implementation of adaptive layouts to ensure a seamless experience across mobile, foldable, and tablet devices.
- **Kotlin Coroutines:** For handling asynchronous tasks such as real-time tracking updates and network requests.
- **Google Play Services Location:** For precise user and vehicle geolocation services.
- **Retrofit & OkHttp:** For communicating with hospital dispatch systems and retrieving real-time medical guidance data.

## Implementation Steps
**Total Duration:** 1h 58m 45s

### Task_1_Foundation_Navigation: Set up the Material Design 3 theme with a vibrant color scheme, implement full edge-to-edge display, and establish the base Navigation 3 structure for Patient and Dispatcher roles.
- **Status:** COMPLETED
- **Updates:** Completed the foundation setup for Health Lab 361°.
- **Acceptance Criteria:**
  - Material 3 theme with vibrant colors implemented
  - Edge-to-edge display enabled
  - Dual-role (Patient/Dispatcher) entry point and navigation structure functional
  - Project builds successfully
- **Duration:** 10m 22s

### Task_2_Emergency_Response_Tracking: Implement the emergency request system for patients including GPS location retrieval, direct hospital hotline integration, and a dispatcher dashboard for real-time tracking of medical units.
- **Status:** COMPLETED
- **Updates:** Implemented the emergency request system for patients and dispatchers.
- **Acceptance Criteria:**
  - Patient can trigger an emergency request with GPS location
  - Dispatcher can view incoming requests and patient locations
  - Real-time tracking UI implemented for both roles
  - Integration with Google Play Services Location functional
- **Duration:** 1h 9m 36s

### Task_3_Health_Wellness_Modules: Develop the Medical & Sports Injury guides (First Aid and Football injuries) and the HydrateSmart 361° hydration tracker with localized reminders.
- **Status:** COMPLETED
- **Updates:** Developed the Medical & Sports Injury guides and the HydrateSmart 361° tracker.
- **Acceptance Criteria:**
  - Injury guide library is searchable and accessible
  - Hydration tracker allows water intake logging
  - Localized hydration reminders implemented
  - Data persistence using Room or DataStore
- **Duration:** 18m 49s

### Task_4_Polish_Verification: Create a custom adaptive app icon, refine UI components for Material 3 fidelity, and perform a final stability run and verification.
- **Status:** COMPLETED
- **Updates:** Completed Task 4: Polish & Verification.
- Refined the Dispatcher UI to use an adaptive ListDetailPaneScaffold for better mobile/tablet support.
- Updated the base XML theme to Material 3 (Theme.Material3.DayNight.NoActionBar).
- Verified the adaptive app icon (Maasai-inspired shield and medical cross).
- Confirmed full Edge-to-Edge display and vibrant M3 aesthetic across all modules.
- Performed a final stability run; all features (Emergency, Tracking, Guides, Hydration) are functional.
- Documentation for MAPS_API_KEY in local.properties is provided.
- **Acceptance Criteria:**
  - Adaptive app icon matches health theme
  - UI follows Material 3 guidelines and vibrant aesthetic
  - Build passes and app does not crash
  - Final verification of all features (Emergency, Guides, Hydration)
- **Duration:** 19m 58s

