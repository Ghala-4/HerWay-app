# 🚗 HerWay App - Graduation Project

> A safe, reliable, and cost-saving mobile transportation service specifically designed for female students and employees through a smart subscription system (monthly/yearly).

---

# 👥 Project Team - Graduation Project
---

## 💡 About The Project
**HerWay** is a mobile application designed to provide safe and reliable transportation for female students and employees. Instead of the hassle of booking and paying for each ride separately, the app operates on a cost-saving subscription basis (monthly or yearly), ensuring consistent and convenient daily commutes.

### 🎯 Goals & Objectives
* **Safety First:** Provide women with a secure and trusted mode of transportation.
* **Affordable Pricing:** Make daily travel easier with flexible monthly or yearly plans.
* **Punctuality:** Ensure rides are always on time.
* **User Trust:** Create a simple, intuitive, and easy-to-use application.

---

## 📊 Comparison with Competitors
Compared to major market players (Uber, Careem, and Bolt), **HerWay** stands out by offering:
* **Subscription Models:** Monthly and yearly options instead of per-ride payments only.
* **High Safety Features:** Tailored specifically for female commuters and families seeking peace of mind.
* **24/7 Online Customer Support**.

---

## 📐 System Architecture & Diagrams

### 1. Use Case Diagram
The system defines interactions between three core actors: **User**, **Driver**, and **Admin**. Key functions include:
* Sign in
* Book / Cancel subscription
* Track booking & View information
* Rate driver

### 2. Entity-Relationship Diagram (ERD)
The database structure consists of main entities:
* **User:** `UserID`, `Name`, `Email`, `Password`
* **Driver:** `DriverID`, `Name`, `CarNumber`
* **Admin:** `AdminID`, `Name`, `Email`, `Password`
* **Subscription / Booking:** `BookingID`, `UserID`, `DriverID`, `Booking Date`, `Status`
* **Rate:** `DriverID`, `Star rating`, `Comment rating`

---

## 🚀 Future Actions & Improvements
Based on user feedback and post-launch surveys, upcoming development priorities include:
1. **Enhanced Safety:** Real-time driver tracking and a prominent emergency button.
2. **Geographical Expansion:** Expanding services to reach new cities and wider user segments.
3. **Accelerated Response:** Ensuring quick ride acceptance where the driver's maximum distance does not exceed 10 minutes.

---
*Developed with dedication as a Graduation Project.*
