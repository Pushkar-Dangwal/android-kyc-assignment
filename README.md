# Digital Bank KYC

A Kotlin Android application for relationship managers to browse customer accounts, review KYC profiles, resolve bank branch details from IFSC codes, and complete pending KYC with an in-app CameraX selfie capture flow.

## Tech Stack

Kotlin, Jetpack Compose, Koin, Retrofit, Moshi, Coil, CameraX, and local app storage caching.

## Features Implemented

- Accounts screen with Verified and Pending KYC tabs.
- Customer account cards with avatar, name, masked account number, home-currency balance, account type, and KYC status badge.
- Search by customer name or account number.
- Account type filters for All, Savings, Current, and NRI.
- Account details screen with customer KYC profile, account number, balance, address, contact, and nationality.
- DummyJSON integration for customer profile and bank account data.
- Seeded local account balance and assigned IFSC code for each customer.
- Razorpay IFSC API integration to resolve live bank and branch details.
- Loading, error, empty, and cached-data states for account and IFSC flows.
- In-app selfie capture using CameraX camera preview.
- Runtime camera permission handling for granted, denied, and blocked states.
- Pending KYC completion flow that marks the customer as Verified.
- Verified status and captured selfie persistence across app restarts.
- Local API response caching with expiration to reduce network usage.
- Dependency injection using Koin.
- Light and dark mode toggle.

## Screenshots

| Figure 1 | Figure 2 |
| --- | --- |
| ![Accounts Screen](screenshots/Accounts.png)<br><sub>Accounts screen with Pending and Verified KYC tabs, search, filters, and account cards.</sub> | ![Account Details Screen](screenshots/Details.png)<br><sub>Account details screen with KYC profile, IFSC branch resolution, and selfie KYC action.</sub> |

| Figure 3 | Figure 4 |
| --- | --- |
| ![Accounts Screen Dark Mode](screenshots/Accounts_Dark.png)<br><sub>Accounts screen in dark mode.</sub> | ![Account Details Screen Dark Mode](screenshots/Details_Dark.png)<br><sub>Account details screen in dark mode.</sub> |

## Recording

<video controls width="400">
  <source src="recordings/demo.mp4" type="video/mp4">
  Your browser does not support the video tag.
</video>
