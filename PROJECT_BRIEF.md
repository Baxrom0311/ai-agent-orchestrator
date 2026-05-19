# Kitobxon — Book Reading & Audio Listening Platform

## Goal

Kitob o'qish va audiokitob eshitish uchun to'liq platforma: backend API + web admin panel + Android mobil ilova. Foydalanuvchilar kitoblarni o'qishi, audiolarni tinglashi, progress saqlashi va kutubxonasini boshqarishi mumkin.

## Existing: Backend API (DONE ✅)

Backend allaqachon tayyor va `backend/` papkasida joylashgan. 198 test o'tadi. Uni O'ZGARTIRMA — faqat yangi qismlarni qo'sh.

## Phase 2: Web Admin Panel (frontend/)

Admin panel — kitoblar, foydalanuvchilar va kontentni boshqarish uchun web interfeys.

### Tech Stack
- **Framework**: React 18 + TypeScript
- **Build**: Vite
- **UI**: Tailwind CSS + shadcn/ui
- **State**: React Query (TanStack Query) for API calls
- **Router**: React Router v6
- **Auth**: JWT token localStorage da saqlanadi

### Pages & Features

1. **Login sahifasi** (`/login`)
   - Email + parol
   - JWT token olish va saqlash

2. **Dashboard** (`/`)
   - Umumiy statistika: kitoblar soni, foydalanuvchilar, audio fayllar
   - Oxirgi qo'shilgan kitoblar

3. **Kitoblar boshqaruvi** (`/books`)
   - Kitoblar jadvali (pagination, search, filter)
   - Kitob qo'shish modal/sahifa
   - Kitobni tahrirlash
   - Kitobni o'chirish
   - Muqova rasm yuklash
   - Kitob fayl (PDF/EPUB) yuklash
   - Audio fayl yuklash

4. **Kategoriyalar** (`/categories`)
   - Kategoriyalar ro'yxati
   - CRUD

5. **Foydalanuvchilar** (`/users`) — read-only
   - Foydalanuvchilar ro'yxati
   - Statistika

### Project Structure
```
frontend/
  src/
    main.tsx
    App.tsx
    api/                 # API client (axios/fetch wrapper)
      client.ts
      auth.ts
      books.ts
      categories.ts
    components/          # Reusable UI components
      Layout.tsx
      Sidebar.tsx
      DataTable.tsx
      FileUpload.tsx
      Modal.tsx
    pages/
      Login.tsx
      Dashboard.tsx
      Books.tsx
      BookForm.tsx
      Categories.tsx
      Users.tsx
    hooks/               # Custom hooks
      useAuth.ts
      useBooks.ts
    types/               # TypeScript types
      index.ts
    utils/
      token.ts
  index.html
  package.json
  vite.config.ts
  tailwind.config.js
  tsconfig.json
```

### Acceptance Criteria (Frontend)
- [ ] `npm run build` xatosiz tugashi kerak
- [ ] Login qilib, dashboard ko'rish mumkin
- [ ] Kitob qo'shish, tahrirlash, o'chirish ishlaydi
- [ ] Fayl yuklash (muqova, kitob, audio) ishlaydi
- [ ] Kategoriyalar CRUD ishlaydi
- [ ] Responsive dizayn (mobile-friendly)
- [ ] Backend API bilan to'liq integratsiya

---

## Phase 3: Android App (android/)

Foydalanuvchilar uchun mobil ilova — kitob o'qish va audio eshitish.

### Tech Stack
- **Language**: Kotlin
- **Architecture**: MVVM + Clean Architecture
- **UI**: Jetpack Compose
- **Networking**: Retrofit + OkHttp
- **DI**: Hilt (Dagger)
- **Local DB**: Room (offline cache)
- **Audio**: ExoPlayer (Media3)
- **PDF**: AndroidPdfViewer yoki Compose PDF renderer
- **Image**: Coil
- **Navigation**: Compose Navigation

### Screens & Features

1. **Auth**
   - Login screen
   - Register screen
   - Token boshqaruvi (auto-refresh)

2. **Home / Discover**
   - Kitoblar ro'yxati (grid/list)
   - Kategoriya bo'yicha filtrlash
   - Qidiruv

3. **Book Detail**
   - Kitob ma'lumotlari (muallif, tavsif, muqova)
   - "O'qish" tugmasi → PDF reader
   - "Eshitish" tugmasi → Audio player
   - Kutubxonaga qo'shish

4. **PDF Reader**
   - Sahifalar ko'rish
   - Progress saqlash (qaysi sahifada)
   - Bookmark

5. **Audio Player**
   - Play/Pause/Seek
   - Background playback (Service)
   - Progress saqlash (qaysi sekund)
   - Notification media controls

6. **My Library**
   - Kutubxonadagi kitoblar
   - Status filter (o'qilmoqda, o'qilgan, yangi)
   - Sevimlilar

7. **Profile**
   - Profil ma'lumotlari
   - Logout

### Project Structure
```
android/
  app/
    src/main/
      java/com/kitobxon/app/
        di/                    # Hilt modules
        data/
          api/                 # Retrofit API interfaces
          local/               # Room database
          repository/          # Repository implementations
        domain/
          model/               # Domain models
          repository/          # Repository interfaces
          usecase/             # Use cases
        ui/
          auth/                # Login/Register screens
          home/                # Home screen
          book/                # Book detail
          reader/              # PDF reader
          player/              # Audio player
          library/             # My library
          profile/             # Profile
          components/          # Shared composables
          theme/               # Material theme
          navigation/          # Nav graph
        util/                  # Extensions, helpers
      res/
        values/
    build.gradle.kts
  build.gradle.kts
  settings.gradle.kts
  gradle.properties
```

### Acceptance Criteria (Android)
- [ ] `./gradlew assembleDebug` xatosiz tugashi kerak
- [ ] Login/Register ishlaydi
- [ ] Kitoblar ro'yxati ko'rinadi
- [ ] Kitob detail sahifasi ishlaydi
- [ ] PDF reader ishlaydi (progress saqlanadi)
- [ ] Audio player ishlaydi (background, progress saqlanadi)
- [ ] Kutubxona boshqaruvi ishlaydi
- [ ] Offline cache (Room) ishlaydi
- [ ] Material 3 dizayn

---

## Constraints (Global)

- Backend allaqachon tayyor — UNI O'ZGARTIRMA
- Frontend `http://localhost:8000` ga ulanadi (CORS allaqachon sozlangan)
- Android app `http://10.0.2.2:8000` (emulator) yoki real server URL ga ulanadi
- Barcha API chaqiruvlar JWT token bilan
- Responsive va accessibility-friendly
- Har bir qism mustaqil build bo'lishi kerak

## Non-Goals

- iOS ilova
- To'lov tizimi
- Real-time chat/WebSocket
- Push notifications (keyingi versiya)
- Social login
