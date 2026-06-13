# EcoTrack - Carbon Footprint Tracker (Prototype)

EcoTrack is a prototype application designed to help users track, understand, and reduce their carbon footprint. The repository contains a Python FastAPI backend and a Jetpack Compose Android frontend following modern MVVM architectural patterns.

---

## Project Architecture & Structure

```text
EcoTrack/
├── backend/                  # Python FastAPI Backend
│   ├── main.py               # API endpoints, In-Memory DB & Mock Carbon Engine
│   ├── requirements.txt      # Python dependencies (FastAPI, Uvicorn, Pydantic)
│   ├── test_backend.py       # Automated endpoint verification suite
│   └── README.md             # Backend-specific instructions
├── frontend/                 # Android Jetpack Compose Frontend
│   └── app/
│       ├── build.gradle.kts  # Kotlin Gradle dependency mappings
│       └── src/main/java/com/example/ecotrack/
│           ├── MainActivity.kt # Compose Navigation Host
│           ├── api/
│           │   └── EcoTrackApi.kt # Retrofit service & data schemas
│           ├── ui/
│           │   ├── screens/
│           │   │   ├── DashboardScreen.kt # Circular gauge & list layout
│           │   │   └── LogActivityScreen.kt # Category input form
│           │   └── theme/
│           │       ├── Color.kt, Type.kt, Theme.kt # MD3 Eco styling
│           └── viewmodel/
│               └── EcoTrackViewModel.kt # Kotlin StateFlow & Coroutines
└── README.md                 # Project root documentation (this file)
```

---

## 🐍 Backend Setup & Run Guide

The backend calculates carbon footprint emissions via a mock engine and aggregates total footprints for monthly dashboards.

### Prerequisites
- Python 3.10 or higher.

### Installation
1. Open your terminal and navigate to the `backend/` directory:
   ```bash
   cd backend
   ```
2. Install the required packages:
   ```bash
   pip install -r requirements.txt
   ```

### Running the API
Start the local development server:
```bash
python -m uvicorn main:app --reload
```
The server will boot up at `http://127.0.0.1:8000`.

### Testing Endpoints
- **Interactive Documentation**: Access the Swagger UI at [http://127.0.0.1:8000/docs](http://127.0.0.1:8000/docs) to try out requests.
- **Automated Verification**: Run the verification test suite:
  ```bash
  python test_backend.py
  ```

---

## 🤖 Android Frontend Setup & Guide

The frontend is a native Android application built with Jetpack Compose, Retrofit, and Kotlin Coroutines following MVVM clean architecture guidelines.

### Tech Stack
- **UI Framework**: Jetpack Compose (Material Design 3 with custom light & dark themes).
- **Architecture**: Model-View-ViewModel (MVVM) leveraging `StateFlow` and `viewModelScope`.
- **Networking**: Retrofit 2 & Gson for REST client operations.
- **Asynchrony**: Kotlin Coroutines.

### Local Configuration
- The Retrofit client is pre-configured to communicate with the Android Emulator loopback IP address: `http://10.0.2.2:8000/`. If you are running on a physical test device, update the base URL in [EcoTrackViewModel.kt](file:///e:/A_code/frontend/app/src/main/java/com/example/ecotrack/viewmodel/EcoTrackViewModel.kt) to match your machine's local LAN IP (e.g., `http://192.168.1.XX:8000/`).

### Compilation & Development
1. Open the `frontend` folder in **Android Studio**.
2. Sync the project files with **Gradle**.
3. Compile and run the `app` module on an Android Emulator (API 26+) or connected physical device.

---

## ⚙️ Carbon Engine & Emission Factors

The mock engine calculates emissions in kilograms of $CO_2$ ($kg\ CO_2$) using the following factors:
- **Transport**: `0.4` $kg\ CO_2$ per mile driven.
- **Diet**: `1.2` $kg\ CO_2$ per meat-heavy meal serving.
- **Energy**: `0.8` $kg\ CO_2$ per kWh consumed.
- **Fallback**: `0.1` $kg\ CO_2$ per unit.
