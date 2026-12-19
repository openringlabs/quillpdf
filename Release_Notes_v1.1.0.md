# Release Notes — QuillPDF v1.1.0

**Release Version:** `v1.1.0`  
**Version Code:** `10`  
**Package:** `com.opensinglabs.quillpdf`  
**Date:** December 18, 2026  

---

### What's New in v1.1.0

- **Rebranded to QuillPDF (`com.opensinglabs.quillpdf`)**: Updated app branding, library header, and built-in user guide (`quillpdf_guide.pdf`).
- **Word-Level Text Selection & Copy**: Long-press or use the Select tool to highlight and copy text with teardrop start/end handles, now working smoothly even when the reading pane is zoomed.
- **Automatic On-Device OCR**: Automatically runs ML Kit OCR on image-based PDFs with word-level bounding boxes and a compact bottom progress indicator.
- **Direct PDF Share & Zero-Copy Exports**: Added one-tap PDF sharing and direct saving/exporting without unnecessary local file duplication.
- **Library Streamlining**: Capped the recent documents list to 10 items and removed the Resume Reading card and subtitle clutter.
- **Bug Fixes**: Fixed password prompt state bleeding into subsequent non-protected PDFs and resolved zoomed pan/scroll conflicts with selection handles.

---

### Verification
- Verified with `./gradlew testDebugUnitTest` (69 unit & Robolectric UI tests passing) and `./gradlew assembleDebug`.
