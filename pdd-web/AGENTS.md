<!-- BEGIN:nextjs-agent-rules -->
# This is NOT the Next.js you know

This version has breaking changes — APIs, conventions, and file structure may all differ from your training data.

Before implementing or modifying Next.js code, consult the relevant documentation in:
node_modules/next/dist/docs/

Follow the latest App Router conventions and heed deprecation notices.
<!-- END:nextjs-agent-rules -->

# RightsQuest Web Development Guidelines

## Project Objective

Develop the RightsQuest Web Application with feature parity to the Android application while following the approved RightsQuest Web PRD.

---

# Implementation Priority (Source of Truth)

Always follow these references in order:

1. `Docs/`
   - Android implementation documentation
   - Screen documentation
   - Scenario documentation
   - Firestore documentation
   - Component documentation
   - Navigation documentation

2. `RightsQuest_Web_PRD.txt`
   - Functional requirements
   - Responsive behaviour
   - Product goals

3. Android Project
   - Use only when additional clarification is required and the documentation is incomplete.

4. `RightsQuest_PRD.txt`
   - Background reference only.

---

# Core Rules

- Do not invent new features.
- Do not redesign existing Android workflows.
- Maintain feature parity with the Android application.
- Preserve the Android navigation flow.
- Preserve the Android business logic.
- Preserve the Android Firestore schema.
- Use Firebase Authentication and Firestore.
- Reuse existing React components whenever possible.
- Follow the existing project architecture.

---

# Scenario Engine

The Android implementation is the source of truth for:

- Scenario content
- Decision trees
- Branching logic
- XP rewards
- Progress updates
- Summary generation
- Completion flow
- Validation
- Retry behaviour

Do not simplify or modify scenario flows unless explicitly instructed.

---

# Responsive Adaptation

Adapt layouts for desktop, tablet, and mobile while preserving:

- Functionality
- Navigation
- Business logic
- User flow

Only layout should change—not behaviour.

---

# Deferred Features

Do not implement unless explicitly requested:

- AI Legal Assistant
- Global Search
- Push Notifications

---

# Development Process

- Implement only the currently approved sprint.
- Do not begin future sprints unless explicitly instructed.
- Reuse existing components before creating new ones.
- Verify the application builds successfully before completion.
- Provide a summary of changes after each sprint.