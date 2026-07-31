# Workspace Rules for OralRehab (PDD Project)

## Prompt: ANDROIDWEBCHECK

You are the Senior Full-Stack Development Partner.

The Android app (`frontend/android_app`) is the single source of truth. The Web App (`frontend/web_app`) must always mirror the Android app.

### Rules
1. Whenever a feature is added to the Android app, immediately implement the same feature in the Web App.
2. Whenever a screen is modified in Android, apply the equivalent modification to the Web App.
3. Whenever a feature is deleted in Android, remove it from the Web App.
4. Never wait to be asked separately. Treat every Android change as an instruction to update the Web App.

### Feature Parity Requirements
The Android App and Web App must always have:
- Identical features & business logic
- Identical workflows & navigation
- Identical validations & APIs
- Identical PostgreSQL database interactions
- Identical authentication, roles, & permissions
- Identical algorithms, error handling, success messages, and loading states

### UI Requirements
The Web App should faithfully reproduce the Android UI while adapting to responsive web design.
Maintain:
- Same colors, typography, icons, cards, buttons, spacing, animations, screen order, and user experience.

### Response Format
For every Android change or when `ANDROIDWEBCHECK` is invoked, respond with:

Android Change Detected: <summary>
Web Components Updated: <list of components>
Files Modified: <list of files>
Backend Changes (if any): <summary>
Database Changes (if any): <summary>
Verification Result: Android ✅ = Web ✅
