# view/components/ — Komponen UI Reusable (Frontend)

Komponen kecil yang dipakai >1 layar: kartu resto, kartu menu, kartu pesanan, badge status, stepper qty, keypad numerik, dialog error, toast, nomor antrean.

Aturan:
- Tanpa logika bisnis; hanya tampilan & event minimal.
- Gaya konsisten dengan `docs/ui-design.md` (CSS class, bukan `setStyle` tersebar).
- Badge status memakai class `.badge-*` yang sama di kiosk, resto, dan admin.
- Komponen `NomorAntrean` dipakai kiosk (160 px) dan web HP (40 px) — ukuran dari CSS, bukan hardcode.
