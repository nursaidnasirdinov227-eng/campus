# Campus IT Academy — Web (React + Vite + Tailwind + Firebase + Vercel)

Ushbu `web/` papkasida **Campus IT Academy** rasmiy veb-sayti va `/admin` boshqaruv panelining to'liq manba kodi joylashgan.

## 1. Loyihani mahalliy ishga tushirish

```bash
cd web
npm install
cp .env.example .env
# .env fayliga Firebase Web App kalitlarini kiriting
npm run dev
```

## 2. Firebase sozlash

1. [Firebase Console](https://console.firebase.google.com/) da `gen-lang-client-0758870918` loyihasini oching.
2. **Project Settings -> Your apps -> Add app (Web)** orqali Web ilova qo'shing va `apiKey`, `authDomain`, `appId` qiymatlarini oling.
3. **Authentication -> Sign-in method** bo'limida **Google** (va xohlasangiz **Email/Password**) provayderini yoqing.
4. **Authentication -> Settings -> Authorized domains** ro'yxatiga Vercel domeningizni (masalan, `campus-it-academy.vercel.app`) qo'shing.
5. (Video va katta fayllar yuklash uchun) **Storage** bo'limini faollashtiring.
6. Root papkadagi `firestore.rules` allaqachon ushbu kolleksiyalar uchun xavfsizlik qoidalarini o'z ichiga oladi.

## 3. GitHub orqali Vercel'ga joylash (Deploy)

1. Loyihani GitHub repository'ga push qiling (`Push to GitHub`).
2. [Vercel](https://vercel.com/) ga kiring -> **Add New Project** -> GitHub repository'ni tanlang.
3. **Root Directory** sifatida **`web`** ni belgilang.
4. **Framework Preset**: `Vite` (avtomatik aniqlanadi).
5. **Environment Variables** bo'limiga `web/.env.example` dagi barcha `VITE_FIREBASE_*` o'zgaruvchilarni kiriting.
6. **Deploy** tugmasini bosing — `web/vercel.json` SPA marshrutlari (`/admin` hamda `/`) to'g'ri ishlashini ta'minlaydi.
