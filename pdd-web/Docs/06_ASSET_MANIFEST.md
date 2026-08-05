# Application Asset & Visual System Manifest

This document catalogs all visual design system assets, color tokens, typography scales, icon sets, emojis, graphics, and motion animation specifications used in the RightsQuest application.

---

## 1. Color Palette System

The RightsQuest color palette uses a refined brand green system paired with a dark navy background system for glassmorphism cards and dark/light theme adaptivity.

### Brand & Primary Colors
| Token Name | Hex Code | Purpose / Usage |
| :--- | :--- | :--- |
| `PrimaryGreen` | `#22C55E` | Main CTAs, selected states, progress fill start, active icons |
| `SecondaryGreen` | `#16A34A` | Gradient end for primary buttons, progress fill end |
| `StreakOrange` | `#FF8C00` | Vibrant fire orange for daily streak counter (`🔥 7`) |

### Light Mode Theme Tokens
| Token Name | Hex Code | Purpose / Usage |
| :--- | :--- | :--- |
| `BackgroundLight` | `#FFFFFF` | Primary background in light mode |
| `SurfaceLight` | `#F5F7F5` | Secondary card surface fill in light mode |
| `TextPrimaryLight` | `#111111` | Primary headings and body text |
| `TextSecondaryLight` | `#6B7280` | Muted subtitles, hints, captions |
| `BorderLight` | `#E0E0E0` | Card borders and input outlines |

### Dark Mode Theme Tokens (Default)
| Token Name | Hex Code | Purpose / Usage |
| :--- | :--- | :--- |
| `BackgroundDark` | `#0B0F0C` | Primary deep navy-black background |
| `SurfaceDark` | `#121714` | Secondary dark card surface fill |
| `MidNavy` | `#0F1F14` | Midpoint stop for vertical background gradient |
| `TextPrimaryDark` | `#FFFFFF` | Primary white text |
| `TextSecondaryDark` | `#9CA3AF` | Muted blue/grey subtitle text |
| `BorderDark` | `#222824` | Dark mode card and divider borders |

### Semantic & Feedback Colors
| Token Name | Hex Code | Purpose / Usage |
| :--- | :--- | :--- |
| `SuccessGreen` | `#2ECC71` | Correct choice outcome, success banners, completed checkmarks |
| `ErrorRed` | `#E74C3C` | Wrong choice outcome, loss banners, destructive actions |
| `WarningAmber` | `#F39C12` | Warning choice outcome, at-risk warnings, caution banners |

### Card Opacity Tokens (Glassmorphism Surface)
* `CardSurface`: `Color(0x14FFFFFF)` (White at 8% opacity fill)
* `CardBorder`: `Color(0x1FFFFFFF)` (White at 12% opacity stroke, 1.dp width)

---

## 2. Typography Scale Specs

RightsQuest typography scales are defined in `RightsQuestTextStyles` (`Type.kt`).

| Style Token | Font Weight | Font Size | Line Height | Letter Spacing | Usage |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `display` | Bold (700) | `34.sp` | `40.sp` | Default | Splash app title |
| `welcomeHeadline`| Bold (700) | `32.sp` | `40.sp` | Default | Welcome hero text |
| `onboardingHeading`| Bold (700)| `26.sp` | `32.sp` | Default | Onboarding step headings |
| `goalsHeading` | Bold (700) | `24.sp` | `30.sp` | Default | Section titles, greetings |
| `title` | SemiBold (600)| `18.sp` | `24.sp` | Default | Card titles, screen titles |
| `titleMedium` | SemiBold (600)| `16.sp` | `22.sp` | Default | Module & scenario titles |
| `body` | Regular (400) | `16.sp` | `24.sp` | Default | Scenario narrative text |
| `bodyLight` | Light (300) | `16.sp` | `24.sp` | `2.sp` | Tagline text |
| `subheading` | Regular (400) | `14.sp` | `20.sp` | Default | Subtitles and explanations |
| `cardSubtitle` | Regular (400) | `12.sp` | `16.sp` | Default | Metadata labels |
| `button` | SemiBold (600)| `16.sp` | `20.sp` | Default | Button labels |
| `caption` | Light (300) | `13.sp` | `18.sp` | Default | Captions & footers |
| `versionLabel` | Regular (400) | `11.sp` | `14.sp` | Default | Version tag |

---

## 3. Icons & Emojis

### Vector Icons (Material Symbols Outlined)
* **Bottom Navigation:** `HomeOutlined`, `SchoolOutlined`, `BookmarkOutlined`, `BarChartOutlined`, `PersonOutlined`.
* **Actions & Controls:** `ArrowForward`, `Close` (`X`), `Search`, `Lock`, `Share`, `Notifications`, `ThumbUp`, `Lightbulb`, `CheckCircle`, `Warning`, `Cancel`, `ContentCopy`.

### Emojis Asset Mapping
| Category / Context | Emoji Asset | Usage Description |
| :--- | :--- | :--- |
| Brand Logo | ⚖ | Scale emoji used inside 110x110dp logo badge |
| Rent & Tenancy Law | 🏠 | Category icon for housing & tenancy |
| Wage & Salary Law | 💼 | Category icon for labor & pay laws |
| Consumer Protection | 🛍️ | Category icon for consumer rights |
| POSH Act | 🛡️ | Category icon for workplace safety |
| Daily Streaks | 🔥 | Flame icon for streak counter (`🔥 7`) |
| XP Points | ⚡ | Lightning bolt for experience points |
| Scenario Completion | 🎓 | Graduation cap on activity feed & completion cards |
| Bookmarks / Library | 📚 | Books stack for saved summaries |
| Legal Tip | 💡 | Lightbulb icon for daily legal facts |
| Language Options | 🇬🇧 🇮🇳 🌐 | Flags for English, Tamil, and Bilingual modes |

---

## 4. Motion & Animation Specs

### Screen Entrance & Transitions
* **Fade In / Out:** 500–600ms duration, `EaseOut` easing curve.
* **Onboarding & Category Navigation:** Horizontal slide 400ms duration (`tween(400)`).
* **Scenario Player Entrance:** Vertical slide-up modal 450ms duration (`tween(450)`).

### Micro-Animations
* **Button Press Feedback:** Scale down to `0.97` scale over 100ms tween on press release.
* **Progress Bar Fill:** Animated width transition over 600ms `EaseInOut` easing.
* **XP Earned Count-Up:** Animated integer counter interpolating from 0 to 100 over 800ms duration.
* **Loading Dots:** 3 dots executing staggered vertical translation pulse (200ms offset per dot, 600ms cycle).
* **Celebration Confetti:** Canvas physics simulation emitting 60 particles across 2500ms duration (`CelebrationLayer`).
