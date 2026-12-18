# Device acceptance checklist (not yet executed)
- [ ] Gradle sync / assembleDebug succeeds
- [ ] App launches and all five tabs open
- [ ] Sample deadline, marks, viva correct; missing fee is declined
- [ ] English OCR from gallery and full-size camera capture
- [ ] Cancel photo selection and camera without crash
- [ ] Editable text, copy, saved document reopened after restart
- [ ] Translation EN/UR in both directions, offline after model download
- [ ] Gemini model/key valid; cloud chat and Urdu OCR work
- [ ] Invalid key / airplane mode gives local chat answer, Urdu OCR explains failure
- [ ] Chat history for last saved document restored when reopened
- [ ] Clear stored data; verify history removed
- [ ] TalkBack, large font, keyboard, rotation on physical device
- [ ] Camera URI and voice callback integration with teammate modules

## V3 credential tests (physical device)
- [ ] Save eligible Gemini key, model and cloud preference; force stop and relaunch; confirm Gemini works without re-entry.
- [ ] Disable cloud, restart; confirm offline mode persists.
- [ ] Change key/model, save, restart; confirm settings restored.
- [ ] Remove saved key, restart; confirm key field empty and offline mode.
- [ ] Invalid credentials and airplane mode still fall back for chat.
- [ ] Uninstall/reinstall or clear app data; confirm no key restored.

## Revision 4
- [ ] Test Gemini connection returns success for a working key.
- [ ] Wrong key or model reports an error without printing the credential.
- [ ] Save and restart, confirm key is restored; remove and restart, confirm offline mode.
- [ ] Run test-gemini.ps1 locally if cloud troubleshooting is needed.
