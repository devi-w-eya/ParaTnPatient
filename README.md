# ParaTnPatient
Para.tn : Patient app (Android). Lets patients find paramedical professionals and send appointment requests
# Para.tn – Patient App

Android application for the patient side of **Para.tn**, a platform connecting patients with paramedical professionals (nurses, physiotherapists, etc.) in Tunisia.

This app lets a patient search for a paramedical professional and send them an appointment request. The professional's secretariat then calls the patient to confirm the time — there is no in-app scheduling confirmation or online payment.

> This is the **patient** side of the project. The professional/secretariat side lives in a separate repository: [Para.tn-](https://github.com/tasnimounissi/Para.tn-) by [@tasnimounissi](https://github.com/tasnimounissi).

## Features
- Search and browse paramedical professionals
- Send an appointment request to a professional
- Track the status of sent requests
- Firebase Authentication for patient accounts

## Tech stack
- **Language:** Java
- **UI:** XML layouts (Android Views)
- **Backend:** Firebase (Firestore + Authentication) — no custom server
- **Design reference:** [med.tn](https://www.med.tn)

## Architecture notes
- Firestore collection and field names are centralized in `Constants.java` — any code touching Firestore goes through these constants rather than hardcoding field names, to stay in sync with the schema used by the professional app.
- Models: `AppointmentRequest`, `Professional`, `AppointmentType`, `PreferredPeriod`, `RequestStatus`
- Data layer: `AuthRepository`, `ProfessionalRepository`, `RequestRepository`, `FirestoreMapper`

## Setup
1. Clone the repo
2. Open in Android Studio
3. Add your own `google-services.json` (Firebase config) to the `app/` directory
4. Run on an emulator or device

## Status
🚧 In development — part of a school project (team of 2).
