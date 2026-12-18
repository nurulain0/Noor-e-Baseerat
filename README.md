<div align="center">

# 👁️ Noor-e-Baseerat (Project IRIS)
**Active Spatial & Visual Assistive Suite for Native Android**

![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026--35)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin%201.9%2B-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Vision](https://img.shields.io/badge/CV-OpenCV%204.9%20%7C%20CameraX-5C3EE8?style=flat-square&logo=opencv&logoColor=white)
![AI](https://img.shields.io/badge/AI-ML%20Kit%20%7C%20Gemini-8E75B2?style=flat-square&logo=googlegemini&logoColor=white)

*Bridging low-vision accessibility, color-vision deficiency (CVD) support, bilingual document intelligence, and tactile spatial safety on mobile.*

</div>

---

## ✨ Overview

Existing visual assistive apps focus almost exclusively on linear text-to-speech for total blindness. **Noor-e-Baseerat (Project IRIS)** is engineered as an **Active Spatial Agent** for the broader low-vision spectrum—supporting users with **Ocular Albinism** (photophobia and nystagmus), **Color Vision Deficiencies** (Protanopia, Deuteranopia, Tritanopia), and bilingual English/Urdu document workflows in South Asian contexts.

---

## 🧩 Core Capabilities & Architecture

```text
Noor-e-Baseerat/
├── app/                 # Shared Android host, Compose navigation, Vision & Audio-Haptic integrations
│   └── .../vision/      # CameraX capture, OpenCV edge/alignment, Daltonization & anti-glare filters
├── zainab/              # Read-only AI library: ML Kit OCR, Gemini Urdu OCR, translation & Jarvis Q&A
├── tests/               # Offline Kotlin verification suite & device testing checklists
├── INTEGRATION.md       # Module contracts, Compose hooks & merge order
└── QUICK_START.md       # Local environment & baseline test walkthrough
