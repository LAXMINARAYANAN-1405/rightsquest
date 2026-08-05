# ⚖️ RightsQuest Web Application (`pdd-web`)

> An interactive legal awareness and scenario decision-tree application designed to educate users on statutory rights, legal remedies, and practical legal decision-making. Built with **Next.js 16 (App Router)**, **React 19**, **TypeScript**, and **Google Firebase Auth & Firestore**.

---

## 🌟 Key Features

- 📜 **Interactive Legal Scenario Engine**: Explore real-world decision trees across Rent Laws, Unpaid Wage Laws, Consumer Protection, and POSH Act scenarios with branching outcomes and real-time XP rewards.
- 📚 **Legal Provision & Module Explorer**: Detailed breakdown of statutory laws, provisions, rights, and actionable legal remedies.
- 👤 **Firebase Authentication**: Full identity management supporting Email/Password registration/login and Google OAuth 2.0.
- ⚡ **Cross-Device Cloud Synchronization**: Instant sync of completed scenarios, unlocked achievements, and saved summaries via Google Cloud Firestore.
- 🏆 **Gamified Progress & Streaks**: XP tracker, active streak counters, milestone badges, and comprehensive user progress metrics.
- 📱 **Fully Responsive Modern Design**: Tailored responsive layouts across Mobile, Tablet, and Desktop breakpoints using TailwindCSS v4 and Framer Motion.

---

## 🛠 Technology Stack

- **Framework**: [Next.js 16.2](https://nextjs.org/) (App Router & Turbopack)
- **UI Core**: [React 19](https://react.dev/) & [TypeScript](https://www.typescriptlang.org/)
- **Styling & Animations**: [TailwindCSS v4](https://tailwindcss.com/) & [Framer Motion](https://www.framer.com/motion/)
- **Iconography**: [Lucide React](https://lucide.dev/)
- **Backend & Database**: [Google Firebase Auth](https://firebase.google.com/docs/auth) & [Cloud Firestore](https://firebase.google.com/docs/firestore)
- **Quality & Load Testing**: Automated Baseline Load Testing engine (100 VUs) & Selenium E2E Test Suite

---

## 🚀 Getting Started & Local Setup

### Prerequisites

Ensure you have Node.js (v18.0.0 or higher) and `npm` installed.

```bash
node -v
npm -v
```

### Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/your-username/pdd-web.git
   cd pdd-web
   ```

2. **Install Dependencies**:
   ```bash
   npm install
   ```

3. **Configure Environment Variables**:
   Copy `.env.local.example` to `.env.local` and add your Google Firebase credentials:
   ```bash
   cp .env.local.example .env.local
   ```

   Fill in `.env.local`:
   ```env
   NEXT_PUBLIC_FIREBASE_API_KEY=your_firebase_api_key
   NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=your_project.firebaseapp.com
   NEXT_PUBLIC_FIREBASE_PROJECT_ID=your_project_id
   NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET=your_project.appspot.com
   NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=your_messaging_sender_id
   NEXT_PUBLIC_FIREBASE_APP_ID=your_app_id
   ```

4. **Run the Development Server**:
   ```bash
   npm run dev
   ```
   Open [http://localhost:3000](http://localhost:3000) in your browser.

---

## ⚡ Production Build & Load Testing

### Building for Production

```bash
npm run build
npm start
```

### Executing Load Testing

Run the baseline load test (100 Virtual Users, 60 seconds duration):
```bash
npm run test:load
```

---

## 📁 Repository Directory Structure

```
pdd-web/
├── .github/
│   └── workflows/
│       └── security-review.yml     # Automated CI/CD DevSecOps Audit
├── Docs/                           # Technical Specifications & Data Models
├── load-testing/                   # Baseline Load Test Scripts & Reports
│   ├── generate_load_report.py
│   └── load_test_report.xlsx
├── public/                         # Static Assets & PWA Manifest
├── scripts/                        # Utility & Load Test Scripts
├── selenium-tests/                 # E2E Automated Test Suite
├── src/
│   ├── app/                        # Next.js 16 App Router Pages
│   │   ├── (auth)/                 # Login & Registration Routes
│   │   ├── (main)/                 # Dashboard, Learn, Library, Progress, Settings
│   │   └── scenario/               # Interactive Scenario Decision Tree Engine
│   ├── components/                 # Reusable UI & Gamification Cards
│   ├── data/                       # Seed Datasets & Scenario Decision Trees
│   ├── hooks/                      # Custom React Hooks
│   ├── lib/                        # Firebase SDK & Repository Data Services
│   └── types/                      # TypeScript Interface Definitions
├── Vulnerability Test Results/     # Security Audit Reports & Excel Dashboards
├── .env.local.example              # Environment Configuration Template
├── .gitignore                      # Git Ignore Manifest
├── next.config.ts                  # Next.js Build Configuration
├── package.json                    # Project Dependencies & Scripts
├── README.md                       # Repository Documentation
└── tsconfig.json                   # TypeScript Compiler Configuration
```

---

## 📄 License

This project is licensed under the **MIT License**.
