# ReliefReach – Community Emergency Support App

ReliefReach is a mobile + wearable application that enables communities to coordinate help during emergencies such as wildfires, snowstorms, floods, or other local crises.  
It connects Help Seekers with Volunteers using a map-based interface, real-time notifications, and Wear OS integration for quick, actionable alerts.

---

## Features

### Roles
#### 1. Help Seeker (Android Phone)
- Post a help request:
    - Select a category (Food, Clothes, Supplies, Check-in, etc.)
    - Add a description and location (manual or GPS)
- Track request status
- Receive push notifications when:
    - A volunteer accepts the task
    - A task is marked as accepted/rejected/started or completed

#### 2. Volunteer (Android Phone)
- View help requests on Google Maps
- Filter tasks by category or distance
- Accept tasks and view request details
- Navigate to task location via Google Directions API
- Update task status (Accepted/Rejected/Started/Completed)

---

## Android Phone App – Core Features
- Live Map View
    - Task markers with category
    - Color-coded for easy recognition
- Post Help Request (for seekers)
- Volunteer Home:
    - View all tasks
    - Update status
    - Start navigation
- Google Directions API Integration:
    - Turn-by-turn navigation
    - Distance & ETA display
- Push Notifications:
    - New tasks
    - Task updates
    - Completion confirmations

---

## Wear OS App – Core Features
- Task Alerts: Notify volunteers when a task is added
- Navigation Snapshot:
    - Show next turn or ETA (synced from phone)
- Quick Task Actions:
    - Start task
    - Complete task
- Mock SOS Trigger:
    - Long press to simulate SOS (Toast for emulator)

---

## Tech Stack
- Android App: Java, Android SDK
- Wear OS App: Android Wear SDK
- Maps & Navigation: Google Maps SDK, Google Directions API
- Data Storage: SharedPreferences, Gson for serialization
- Messaging: Data Layer API
- Push Notifications: Android NotificationCompat

---
