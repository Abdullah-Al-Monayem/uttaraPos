# Uttara POS — Work Tracker

Tracking log for feature requests, bug fixes, and prompt-driven changes in `uttara-pos`.

---

## Prompt Log

| # | Date | Area / Route | Request Summary | Status | Key Files |
|---|------|--------------|-----------------|--------|-----------|
| 1 | 2026-12-08 | `/applications/create` (and shared `/applications/{id}/edit`) | Auto-populate Terminal **MCC** from Business **Merchant Category Code** on terminal creation, and automatically populate MCC when adding multiple terminals (`+ Add Another Terminal`). Create work tracking `.md` file. | Completed | `src/main/resources/static/js/application-form.js`, `src/main/resources/templates/application/create.html`, `src/main/resources/templates/application/edit.html`, `WORK_TRACKER.md` |
| 2 | 2026-12-14 | `/applications/create`, `/applications/{id}/edit`, `/applications/{id}` | (1) Bulk-create multiple terminals under the same pre-populated MCC by entering quantity and clicking **Create**. (2) Allow POS Admin to edit ITCL Configuration Form per application while keeping Merchant Info (Sl. No 1–10) and Terminal Info (Sl. No 7–9) read-only. | Completed | `application-form.js`, `create.html`, `edit.html`, `view.html`, `ApplicationController.java`, `ItclExportService.java`, `ItclExportServiceImpl.java`, `ItclFormOverride.java`, `ItclFormOverrideRepository.java`, `V11__add_itcl_form_overrides.sql` |

---

## Detailed Work Notes

### Prompt #1 — Sync Business Merchant Category Code to Terminal MCCs (`2026-12-08`)
- **Requirements**:
  1. Keep the selected **Merchant Category Code** in the terminal **MCC** field on `/applications/create`.
  2. When adding multiple terminals (`+ Add Another Terminal`), automatically show the selected **Merchant Category Code** in each new terminal's **MCC** field.
  3. Create a markdown file to track ongoing work for future prompts.
- **Implementation**:
  - Added `normalizeMccCode()`, `formatMccDisplay()`, `getSelectedBusinessMcc()`, and `syncBusinessMccToTerminals()` in `src/main/resources/static/js/application-form.js`.
  - Tracked `_mccManuallyEdited` per terminal and `lastSyncedBusinessMcc` globally so:
    - Selecting or changing **Merchant Category Code** syncs to empty or previously auto-synced terminals without overwriting terminals whose MCC was explicitly customized by the user.
    - Clicking **+ Add Another Terminal** (`addNewTerminal()`) pre-fills the new terminal's `mcc` with the selected Business MCC (`code - categoryName` in UI, 4-digit code on submit).
    - `renderTerminals()` sets `#mccInput_${index}` via DOM `.value` to avoid HTML attribute escaping issues (e.g., category names containing apostrophes).
  - Updated `#businessMccInput` `onfocus` / `onclick` in `create.html` and `edit.html` to call `filterBusinessMcc('')` so all MCC options remain browsable after selection.

---

### Prompt #2 — Bulk Terminal Creation by MCC & POS Admin ITCL Form Editing (`2026-12-14`)
- **Requirements**:
  1. Enter terminal quantity against a pre-populated MCC and click **Create** to generate multiple terminals linked to that same MCC without re-entering the MCC.
  2. On `/applications/{id}`, allow POS Admin to edit the ITCL Configuration Form for any application, with **Merchant Info (Sl. No 1–10)** and **Terminal Info (Sl. No 7–9)** read-only.
- **Implementation**:
  - **Bulk Terminal Creation**: Added `#bulkTerminalMccInput` (auto-synced from Business MCC), `#bulkTerminalQtyInput`, and **Create** (`createTerminalsByMcc()`) in `create.html`, `edit.html`, and `application-form.js`.
  - **ITCL Form Editing**: Added `V11__add_itcl_form_overrides.sql` (`bqr_itcl_form_overrides`), `ItclFormOverride`, `ItclFormOverrideRepository`, `saveItclConfigurationFormEdits()` + override overlay in `ItclExportServiceImpl`, `GET/POST /applications/{id}/itcl-form` endpoints in `ApplicationController`, and `#editItclFormModal` in `view.html` (Merchant Info Sl. No 1–10 & Terminal Info Sl. No 7–9 locked read-only).

---

## Template for Future Prompts

```markdown
### Prompt #N — <Short Title> (<YYYY-MM-DD>)
- **Requirements**:
  1. ...
- **Implementation**:
  - ...
- **Files Modified**:
  - ...
- **Verification**:
  - ...
```
