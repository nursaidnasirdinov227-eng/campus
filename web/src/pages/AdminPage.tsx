import { FormEvent, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  User,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut,
} from 'firebase/auth';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  onSnapshot,
  serverTimestamp,
  setDoc,
  updateDoc,
} from 'firebase/firestore';
import {
  ArrowLeft,
  CheckCircle2,
  Eye,
  EyeOff,
  Images,
  LayoutDashboard,
  Lock,
  LogOut,
  Mail,
  Plus,
  School,
  Settings,
  Sparkles,
  Trash2,
  Upload,
} from 'lucide-react';
import {
  auth,
  compressImageToBase64,
  db,
  googleProvider,
  isFirebaseConfigured,
  uploadMediaFileToStorage,
} from '../firebase';
import {
  BOOTSTRAPPED_ADMIN_EMAIL,
  DEFAULT_ADVANTAGES,
  DEFAULT_COURSES,
  DEFAULT_SITE_SETTINGS,
  resolveMediaSrc,
} from '../defaults';
import { Advantage, ContactMessage, Course, GalleryItem, SiteSettings } from '../types';

type AdminTab = 'overview' | 'courses' | 'gallery' | 'advantages' | 'settings' | 'messages';

const TAB_ITEMS: { id: AdminTab; label: string; icon: typeof LayoutDashboard }[] = [
  { id: 'overview', label: 'Umumiy', icon: LayoutDashboard },
  { id: 'courses', label: 'Kurslar', icon: School },
  { id: 'gallery', label: 'Galereya', icon: Images },
  { id: 'advantages', label: 'Afzalliklar', icon: Sparkles },
  { id: 'settings', label: 'Sayt matnlari', icon: Settings },
  { id: 'messages', label: 'Murojaatlar', icon: Mail },
];

export function AdminPage() {
  const [user, setUser] = useState<User | null>(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [isAdmin, setIsAdmin] = useState(false);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loginError, setLoginError] = useState('');

  const [tab, setTab] = useState<AdminTab>('overview');
  const [toast, setToast] = useState<string | null>(null);
  const [uploadingMedia, setUploadingMedia] = useState(false);

  const [settings, setSettings] = useState<SiteSettings>(DEFAULT_SITE_SETTINGS);
  const [courses, setCourses] = useState<Course[]>([]);
  const [gallery, setGallery] = useState<GalleryItem[]>([]);
  const [advantages, setAdvantages] = useState<Advantage[]>([]);
  const [messages, setMessages] = useState<ContactMessage[]>([]);

  // Editor modal states
  const [courseForm, setCourseForm] = useState<Partial<Course> | null>(null);
  const [galleryForm, setGalleryForm] = useState<Partial<GalleryItem> | null>(null);
  const [advantageForm, setAdvantageForm] = useState<Partial<Advantage> | null>(null);

  // Settings helper inputs
  const [statLabel, setStatLabel] = useState('');
  const [statValue, setStatValue] = useState('');
  const [academyPhotoUrl, setAcademyPhotoUrl] = useState('');

  function showToast(msg: string) {
    setToast(msg);
    window.setTimeout(() => setToast(null), 3500);
  }

  useEffect(() => {
    if (!isFirebaseConfigured) {
      setAuthLoading(false);
      return;
    }
    const unsub = onAuthStateChanged(auth, async (u) => {
      setUser(u);
      if (!u) {
        setIsAdmin(false);
        setAuthLoading(false);
        return;
      }
      if (u.email?.toLowerCase() === BOOTSTRAPPED_ADMIN_EMAIL && u.emailVerified) {
        setIsAdmin(true);
        setAuthLoading(false);
        return;
      }
      try {
        const snap = await getDoc(doc(db, 'admin_users', u.uid));
        setIsAdmin(snap.exists());
      } catch {
        setIsAdmin(false);
      } finally {
        setAuthLoading(false);
      }
    });
    return () => unsub();
  }, []);

  useEffect(() => {
    if (!isAdmin || !isFirebaseConfigured) return;

    const u1 = onSnapshot(doc(db, 'site_settings', 'main'), (s) => {
      if (s.exists()) {
        setSettings({ ...DEFAULT_SITE_SETTINGS, ...(s.data() as Partial<SiteSettings>) });
      }
    });
    const u2 = onSnapshot(collection(db, 'courses'), (s) => {
      setCourses(
        s.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<Course, 'id'>) }))
          .sort((a, b) => a.displayOrder - b.displayOrder)
      );
    });
    const u3 = onSnapshot(collection(db, 'gallery'), (s) => {
      setGallery(s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<GalleryItem, 'id'>) })));
    });
    const u4 = onSnapshot(collection(db, 'advantages'), (s) => {
      setAdvantages(
        s.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<Advantage, 'id'>) }))
          .sort((a, b) => a.displayOrder - b.displayOrder)
      );
    });
    const u5 = onSnapshot(collection(db, 'contact_messages'), (s) => {
      setMessages(
        s.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<ContactMessage, 'id'>) }))
      );
    });

    return () => {
      u1();
      u2();
      u3();
      u4();
      u5();
    };
  }, [isAdmin]);

  async function handleEmailLogin(e: FormEvent) {
    e.preventDefault();
    setLoginError('');
    try {
      await signInWithEmailAndPassword(auth, email.trim(), password);
    } catch (err) {
      setLoginError(err instanceof Error ? err.message : 'Kirishda xatolik');
    }
  }

  async function handleGoogleLogin() {
    setLoginError('');
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      setLoginError(err instanceof Error ? err.message : 'Google orqali kirishda xatolik');
    }
  }

  async function handleSeedInitial() {
    try {
      const settingsSnap = await getDoc(doc(db, 'site_settings', 'main'));
      if (!settingsSnap.exists()) {
        await setDoc(doc(db, 'site_settings', 'main'), {
          ...DEFAULT_SITE_SETTINGS,
          updatedAt: serverTimestamp(),
        });
      }
      const existingCourses = await getDocs(collection(db, 'courses'));
      if (existingCourses.empty) {
        for (const c of DEFAULT_COURSES) {
          const { id, ...rest } = c;
          await setDoc(doc(db, 'courses', id), {
            ...rest,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
      }
      const existingAdvs = await getDocs(collection(db, 'advantages'));
      if (existingAdvs.empty) {
        for (const a of DEFAULT_ADVANTAGES) {
          const { id, ...rest } = a;
          await setDoc(doc(db, 'advantages', id), {
            ...rest,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
      }
      showToast("Boshlang'ich ma'lumotlar bazaga yuklandi");
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Xatolik');
    }
  }

  async function handleSaveCourse(e: FormEvent) {
    e.preventDefault();
    if (!courseForm?.title || !courseForm?.shortDescription) return;
    try {
      const payload = {
        title: courseForm.title.trim(),
        shortDescription: courseForm.shortDescription.trim(),
        fullDescription: (courseForm.fullDescription || '').trim(),
        imageUrl: (courseForm.imageUrl || '').trim(),
        imageBase64: courseForm.imageBase64 || '',
        priceText: (courseForm.priceText || '').trim(),
        durationText: (courseForm.durationText || '').trim(),
        scheduleText: (courseForm.scheduleText || '').trim(),
        ageGroupText: (courseForm.ageGroupText || '').trim(),
        iconKey: courseForm.iconKey || 'code',
        displayOrder: Number(courseForm.displayOrder || 0),
        published: courseForm.published ?? true,
        updatedAt: serverTimestamp(),
      };
      if (courseForm.id) {
        await updateDoc(doc(db, 'courses', courseForm.id), payload);
        showToast('Kurs yangilandi');
      } else {
        await addDoc(collection(db, 'courses'), {
          ...payload,
          createdAt: serverTimestamp(),
        });
        showToast("Yangi kurs qo'shildi");
      }
      setCourseForm(null);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Xatolik');
    }
  }

  async function handleSaveGallery(e: FormEvent) {
    e.preventDefault();
    if (!galleryForm?.title || !galleryForm?.category) return;
    try {
      const payload = {
        title: galleryForm.title.trim(),
        description: (galleryForm.description || '').trim(),
        category: galleryForm.category.trim(),
        mediaType: galleryForm.mediaType || 'photo',
        mediaUrl: (galleryForm.mediaUrl || '').trim(),
        mediaBase64: galleryForm.mediaBase64 || '',
        publishedDateText:
          (galleryForm.publishedDateText || '').trim() || new Date().toLocaleDateString('uz-UZ'),
        published: galleryForm.published ?? true,
        updatedAt: serverTimestamp(),
      };
      if (galleryForm.id) {
        await updateDoc(doc(db, 'gallery', galleryForm.id), payload);
        showToast('Lavha yangilandi');
      } else {
        await addDoc(collection(db, 'gallery'), {
          ...payload,
          createdAt: serverTimestamp(),
        });
        showToast("Yangi lavha qo'shildi");
      }
      setGalleryForm(null);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Xatolik');
    }
  }

  async function handleSaveAdvantage(e: FormEvent) {
    e.preventDefault();
    if (!advantageForm?.title || !advantageForm?.description) return;
    try {
      const payload = {
        title: advantageForm.title.trim(),
        description: advantageForm.description.trim(),
        iconKey: advantageForm.iconKey || 'school',
        displayOrder: Number(advantageForm.displayOrder || 0),
        published: advantageForm.published ?? true,
        updatedAt: serverTimestamp(),
      };
      if (advantageForm.id) {
        await updateDoc(doc(db, 'advantages', advantageForm.id), payload);
        showToast('Afzallik yangilandi');
      } else {
        await addDoc(collection(db, 'advantages'), {
          ...payload,
          createdAt: serverTimestamp(),
        });
        showToast("Yangi afzallik qo'shildi");
      }
      setAdvantageForm(null);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Xatolik');
    }
  }

  async function handleSaveSettings(e: FormEvent) {
    e.preventDefault();
    try {
      const settingsRef = doc(db, 'site_settings', 'main');
      const snap = await getDoc(settingsRef);
      if (snap.exists()) {
        await updateDoc(settingsRef, { ...settings, updatedAt: serverTimestamp() });
      } else {
        await setDoc(settingsRef, { ...settings, updatedAt: serverTimestamp() });
      }
      showToast('Sayt sozlamalari saqlandi');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Xatolik');
    }
  }

  async function handleDeleteDoc(col: 'courses' | 'gallery' | 'advantages' | 'contact_messages', id: string, label: string) {
    if (!window.confirm(`"${label}" ni o'chirishni tasdiqlaysizmi?`)) return;
    try {
      await deleteDoc(doc(db, col, id));
      showToast("O'chirildi");
    } catch (err) {
      showToast(err instanceof Error ? err.message : "O'chirishda xatolik");
    }
  }

  if (!isFirebaseConfigured) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-lightBg p-6">
        <div className="max-w-md rounded-3xl border border-slate-200 bg-white p-8 text-center shadow-sm">
          <Lock className="mx-auto h-10 w-10 text-royal" />
          <h1 className="mt-4 font-display text-xl font-bold text-navy">
            Firebase konfiguratsiyasi kerak
          </h1>
          <p className="mt-2 text-sm text-slate-600">
            Admin panel ishlashi uchun Vercel / .env sozlamalariga{' '}
            <code>VITE_FIREBASE_API_KEY</code> va <code>VITE_FIREBASE_APP_ID</code> ni kiriting.
          </p>
          <Link to="/" className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-royal">
            <ArrowLeft className="h-4 w-4" /> Saytga qaytish
          </Link>
        </div>
      </div>
    );
  }

  if (authLoading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-lightBg">
        <div className="text-sm font-medium text-slate-600">Yuklanmoqda...</div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-lightBg p-4">
        <div className="w-full max-w-md rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
          <div className="text-center">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-royal">
              <Lock className="h-3.5 w-3.5" /> /admin
            </span>
            <h1 className="mt-3 font-display text-2xl font-bold text-navy">
              Campus IT Academy Admin
            </h1>
            <p className="mt-1 text-sm text-slate-500">
              Boshqaruv paneliga kirish uchun administrator hisobingiz bilan kiring.
            </p>
          </div>

          {loginError && (
            <div className="mt-4 rounded-xl bg-red-50 p-3 text-xs text-red-700">{loginError}</div>
          )}

          <button
            type="button"
            onClick={handleGoogleLogin}
            className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-navy px-4 py-3 text-sm font-semibold text-white hover:bg-slate-800"
          >
            Google orqali kirish
          </button>

          <div className="my-5 flex items-center gap-3 text-xs text-slate-400">
            <div className="h-px flex-1 bg-slate-200" />
            yoki email bilan
            <div className="h-px flex-1 bg-slate-200" />
          </div>

          <form onSubmit={handleEmailLogin} className="space-y-3">
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Email"
              className="w-full rounded-xl border border-slate-200 px-4 py-2.5 text-sm outline-none focus:border-royal"
            />
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Parol"
              className="w-full rounded-xl border border-slate-200 px-4 py-2.5 text-sm outline-none focus:border-royal"
            />
            <button
              type="submit"
              className="w-full rounded-xl bg-royal py-2.5 text-sm font-semibold text-white hover:bg-blue-700"
            >
              Kirish
            </button>
          </form>

          <Link
            to="/"
            className="mt-5 flex items-center justify-center gap-1.5 text-xs font-medium text-slate-500 hover:text-royal"
          >
            <ArrowLeft className="h-3.5 w-3.5" /> Bosh sahifaga qaytish
          </Link>
        </div>
      </div>
    );
  }

  if (!isAdmin) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-lightBg p-4">
        <div className="max-w-md rounded-3xl border border-slate-200 bg-white p-8 text-center shadow-sm">
          <Lock className="mx-auto h-10 w-10 text-red-500" />
          <h2 className="mt-3 font-display text-xl font-bold text-navy">Ruxsat berilmagan</h2>
          <p className="mt-2 text-sm text-slate-600">
            {user.email} hisobida administrator huquqi mavjud emas.
          </p>
          <div className="mt-5 flex justify-center gap-3">
            <Link to="/" className="rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-navy">
              Saytga qaytish
            </Link>
            <button
              type="button"
              onClick={() => signOut(auth)}
              className="rounded-xl bg-navy px-5 py-2.5 text-sm font-semibold text-white"
            >
              Chiqish
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="flex min-h-screen bg-lightBg text-ink">
      {/* Sidebar */}
      <aside className="hidden w-64 flex-col bg-navy p-5 text-white lg:flex">
        <div className="font-display text-lg font-extrabold">CAMPUS ADMIN</div>
        <div className="mt-1 truncate text-xs text-slate-400">{user.email}</div>

        <nav className="mt-8 flex-1 space-y-1.5">
          {TAB_ITEMS.map((item) => {
            const Icon = item.icon;
            const active = tab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setTab(item.id)}
                className={`flex w-full items-center gap-3 rounded-xl px-4 py-2.5 text-sm font-medium transition ${
                  active ? 'bg-royal text-white' : 'text-slate-300 hover:bg-white/10'
                }`}
              >
                <Icon className="h-4 w-4" />
                {item.label}
              </button>
            );
          })}
        </nav>

        <div className="space-y-2 border-t border-white/10 pt-4">
          <Link
            to="/"
            className="flex w-full items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/10"
          >
            <ArrowLeft className="h-4 w-4" /> Saytni ko‘rish
          </Link>
          <button
            type="button"
            onClick={() => signOut(auth)}
            className="flex w-full items-center gap-2 rounded-xl px-3 py-2 text-xs text-red-300 hover:bg-white/10"
          >
            <LogOut className="h-4 w-4" /> Chiqish
          </button>
        </div>
      </aside>

      {/* Main */}
      <main className="flex-1 p-4 sm:p-8">
        <div className="mb-6 flex flex-wrap items-center justify-between gap-3 lg:hidden">
          <div className="flex flex-wrap gap-2">
            {TAB_ITEMS.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => setTab(item.id)}
                className={`rounded-full px-3.5 py-1.5 text-xs font-semibold ${
                  tab === item.id ? 'bg-navy text-white' : 'bg-white text-slate-600'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>
          <div className="flex items-center gap-2">
            <Link
              to="/"
              className="rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-navy"
            >
              Sayt
            </Link>
            <button
              type="button"
              onClick={() => signOut(auth)}
              className="rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-red-600"
            >
              Chiqish
            </button>
          </div>
        </div>

        {toast && (
          <div className="mb-4 flex items-center gap-2 rounded-xl bg-emerald-600 px-4 py-3 text-sm font-medium text-white shadow">
            <CheckCircle2 className="h-4 w-4" />
            {toast}
          </div>
        )}

        {tab === 'overview' && (
          <div className="space-y-6">
            <h1 className="font-display text-2xl font-bold text-navy">Boshqaruv paneli</h1>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <div className="rounded-2xl border border-slate-200 bg-white p-5">
                <div className="text-xs text-slate-500">Jami kurslar</div>
                <div className="mt-1 font-display text-3xl font-bold text-navy">{courses.length}</div>
              </div>
              <div className="rounded-2xl border border-slate-200 bg-white p-5">
                <div className="text-xs text-slate-500">Jami galereya</div>
                <div className="mt-1 font-display text-3xl font-bold text-navy">{gallery.length}</div>
              </div>
              <div className="rounded-2xl border border-slate-200 bg-white p-5">
                <div className="text-xs text-slate-500">Chop etilganlar</div>
                <div className="mt-1 font-display text-3xl font-bold text-royal">
                  {courses.filter((c) => c.published).length +
                    gallery.filter((g) => g.published).length +
                    advantages.filter((a) => a.published).length}
                </div>
              </div>
              <div className="rounded-2xl border border-slate-200 bg-white p-5">
                <div className="text-xs text-slate-500">O‘qilmagan murojaatlar</div>
                <div className="mt-1 font-display text-3xl font-bold text-cyanAccent">
                  {messages.filter((m) => !m.read).length}
                </div>
              </div>
            </div>

            <div className="flex flex-wrap gap-3 rounded-2xl border border-slate-200 bg-white p-5">
              <button
                type="button"
                onClick={() => {
                  setTab('courses');
                  setCourseForm({
                    title: '',
                    shortDescription: '',
                    fullDescription: '',
                    iconKey: 'code',
                    displayOrder: courses.length + 1,
                    published: true,
                  });
                }}
                className="inline-flex items-center gap-2 rounded-xl bg-royal px-4 py-2.5 text-sm font-semibold text-white"
              >
                <Plus className="h-4 w-4" /> Yangi kurs
              </button>
              <button
                type="button"
                onClick={() => {
                  setTab('gallery');
                  setGalleryForm({
                    title: '',
                    description: '',
                    category: 'Dasturlash',
                    mediaType: 'photo',
                    publishedDateText: new Date().toLocaleDateString('uz-UZ'),
                    published: true,
                  });
                }}
                className="inline-flex items-center gap-2 rounded-xl bg-navy px-4 py-2.5 text-sm font-semibold text-white"
              >
                <Upload className="h-4 w-4" /> Lavha yuklash
              </button>
              <button
                type="button"
                onClick={handleSeedInitial}
                className="rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-navy hover:border-royal"
              >
                Boshlang‘ich ma’lumotlarni bazaga yuklash
              </button>
            </div>
          </div>
        )}

        {tab === 'courses' && (
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-xl font-bold text-navy">Kurslar</h2>
              <button
                type="button"
                onClick={() =>
                  setCourseForm({
                    title: '',
                    shortDescription: '',
                    fullDescription: '',
                    iconKey: 'code',
                    displayOrder: courses.length + 1,
                    published: true,
                  })
                }
                className="inline-flex items-center gap-1.5 rounded-xl bg-royal px-4 py-2 text-sm font-semibold text-white"
              >
                <Plus className="h-4 w-4" /> Kurs qo‘shish
              </button>
            </div>
            <div className="space-y-3">
              {courses.map((c) => (
                <div
                  key={c.id}
                  className="flex items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-4"
                >
                  <div>
                    <div className="font-semibold text-navy">{c.title}</div>
                    <div className="text-xs text-slate-500">{c.shortDescription}</div>
                  </div>
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={async () => {
                        await updateDoc(doc(db, 'courses', c.id), {
                          published: !c.published,
                          updatedAt: serverTimestamp(),
                        });
                        showToast(c.published ? 'Kurs yashirildi' : 'Kurs chop etildi');
                      }}
                      className="rounded-lg p-2 hover:bg-lightBg"
                      title="Chop etish holati"
                    >
                      {c.published ? (
                        <Eye className="h-4 w-4 text-emerald-600" />
                      ) : (
                        <EyeOff className="h-4 w-4 text-slate-400" />
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => setCourseForm(c)}
                      className="rounded-lg px-3 py-1.5 text-xs font-semibold text-royal hover:bg-blue-50"
                    >
                      Tahrirlash
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteDoc('courses', c.id, c.title)}
                      className="rounded-lg p-2 text-red-600 hover:bg-red-50"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {tab === 'gallery' && (
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-xl font-bold text-navy">Galereya</h2>
              <button
                type="button"
                onClick={() =>
                  setGalleryForm({
                    title: '',
                    description: '',
                    category: 'Dasturlash',
                    mediaType: 'photo',
                    publishedDateText: new Date().toLocaleDateString('uz-UZ'),
                    published: true,
                  })
                }
                className="inline-flex items-center gap-1.5 rounded-xl bg-royal px-4 py-2 text-sm font-semibold text-white"
              >
                <Plus className="h-4 w-4" /> Lavha yuklash
              </button>
            </div>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {gallery.map((g) => (
                <div key={g.id} className="rounded-2xl border border-slate-200 bg-white p-4">
                  <div className="font-semibold text-navy">{g.title}</div>
                  <div className="mt-1 text-xs text-slate-500">
                    {g.mediaType.toUpperCase()} • {g.category} • {g.publishedDateText}
                  </div>
                  <div className="mt-3 flex justify-end gap-2">
                    <button
                      type="button"
                      onClick={async () => {
                        await updateDoc(doc(db, 'gallery', g.id), {
                          published: !g.published,
                          updatedAt: serverTimestamp(),
                        });
                        showToast(g.published ? 'Lavha yashirildi' : 'Lavha chop etildi');
                      }}
                      className="rounded-lg p-1.5 hover:bg-lightBg"
                    >
                      {g.published ? (
                        <Eye className="h-4 w-4 text-emerald-600" />
                      ) : (
                        <EyeOff className="h-4 w-4 text-slate-400" />
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => setGalleryForm(g)}
                      className="rounded-lg px-2.5 py-1 text-xs font-semibold text-royal hover:bg-blue-50"
                    >
                      Tahrirlash
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteDoc('gallery', g.id, g.title)}
                      className="rounded-lg p-1.5 text-red-600 hover:bg-red-50"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {tab === 'advantages' && (
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-xl font-bold text-navy">Nima uchun biz? (Afzalliklar)</h2>
              <button
                type="button"
                onClick={() =>
                  setAdvantageForm({
                    title: '',
                    description: '',
                    iconKey: 'school',
                    displayOrder: advantages.length + 1,
                    published: true,
                  })
                }
                className="inline-flex items-center gap-1.5 rounded-xl bg-royal px-4 py-2 text-sm font-semibold text-white"
              >
                <Plus className="h-4 w-4" /> Afzallik qo‘shish
              </button>
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              {advantages.map((a) => (
                <div key={a.id} className="rounded-2xl border border-slate-200 bg-white p-4">
                  <div className="font-semibold text-navy">{a.title}</div>
                  <p className="mt-1 text-xs text-slate-600">{a.description}</p>
                  <div className="mt-3 flex justify-end gap-2">
                    <button
                      type="button"
                      onClick={async () => {
                        await updateDoc(doc(db, 'advantages', a.id), {
                          published: !a.published,
                          updatedAt: serverTimestamp(),
                        });
                        showToast(a.published ? 'Afzallik yashirildi' : 'Afzallik chop etildi');
                      }}
                      className="rounded-lg p-1.5 hover:bg-lightBg"
                    >
                      {a.published ? (
                        <Eye className="h-4 w-4 text-emerald-600" />
                      ) : (
                        <EyeOff className="h-4 w-4 text-slate-400" />
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => setAdvantageForm(a)}
                      className="rounded-lg px-2.5 py-1 text-xs font-semibold text-royal hover:bg-blue-50"
                    >
                      Tahrirlash
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteDoc('advantages', a.id, a.title)}
                      className="rounded-lg p-1.5 text-red-600 hover:bg-red-50"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {tab === 'settings' && (
          <form onSubmit={handleSaveSettings} className="max-w-3xl space-y-5 rounded-2xl border border-slate-200 bg-white p-6">
            <h2 className="font-display text-xl font-bold text-navy">Sayt matnlari va sozlamalar</h2>

            <div className="grid gap-4 sm:grid-cols-2">
              <input
                value={settings.heroTitle}
                onChange={(e) => setSettings({ ...settings, heroTitle: e.target.value })}
                placeholder="Bosh sahifa sarlavhasi"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <textarea
                value={settings.heroDescription}
                onChange={(e) => setSettings({ ...settings, heroDescription: e.target.value })}
                placeholder="Bosh sahifa tavsifi"
                rows={2}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <input
                value={settings.mainSlogan}
                onChange={(e) => setSettings({ ...settings, mainSlogan: e.target.value })}
                placeholder="Asosiy shior"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.secondarySlogan}
                onChange={(e) => setSettings({ ...settings, secondarySlogan: e.target.value })}
                placeholder="Qo'shimcha shior"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.aboutTitle}
                onChange={(e) => setSettings({ ...settings, aboutTitle: e.target.value })}
                placeholder="Biz haqimizda sarlavhasi"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <textarea
                value={settings.aboutDescription}
                onChange={(e) => setSettings({ ...settings, aboutDescription: e.target.value })}
                placeholder="Biz haqimizda tavsifi"
                rows={3}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <textarea
                value={settings.mission}
                onChange={(e) => setSettings({ ...settings, mission: e.target.value })}
                placeholder="Missiyamiz"
                rows={2}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <textarea
                value={settings.vision}
                onChange={(e) => setSettings({ ...settings, vision: e.target.value })}
                placeholder="Maqsad va qarash"
                rows={2}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <textarea
                value={settings.learningEnvironment}
                onChange={(e) => setSettings({ ...settings, learningEnvironment: e.target.value })}
                placeholder="O'quv muhiti"
                rows={2}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <input
                value={settings.phonePrimary}
                onChange={(e) => setSettings({ ...settings, phonePrimary: e.target.value })}
                placeholder="Telefon 1"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.phoneSecondary}
                onChange={(e) => setSettings({ ...settings, phoneSecondary: e.target.value })}
                placeholder="Telefon 2"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.telegramAdmin}
                onChange={(e) => setSettings({ ...settings, telegramAdmin: e.target.value })}
                placeholder="Telegram admin"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.telegramChannel}
                onChange={(e) => setSettings({ ...settings, telegramChannel: e.target.value })}
                placeholder="Telegram kanal"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.mapsUrl}
                onChange={(e) => setSettings({ ...settings, mapsUrl: e.target.value })}
                placeholder="Google Maps URL"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={settings.address}
                onChange={(e) => setSettings({ ...settings, address: e.target.value })}
                placeholder="Manzil"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <textarea
                value={settings.footerDescription}
                onChange={(e) => setSettings({ ...settings, footerDescription: e.target.value })}
                placeholder="Footer tavsifi"
                rows={2}
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
              <input
                value={settings.copyrightText}
                onChange={(e) => setSettings({ ...settings, copyrightText: e.target.value })}
                placeholder="Mualliflik huquqi matni"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm sm:col-span-2"
              />
            </div>

            {/* Academy Photos */}
            <div className="space-y-3 border-t border-slate-100 pt-4">
              <div className="text-sm font-semibold text-navy">Akademiya rasmlari (Bosh sahifa & Biz haqimizda)</div>
              {settings.academyPhotos.length > 0 && (
                <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                  {settings.academyPhotos.map((photo, idx) => (
                    <div key={idx} className="relative overflow-hidden rounded-xl border border-slate-200">
                      <img
                        src={
                          photo.startsWith('http') || photo.startsWith('/') || photo.startsWith('data:')
                            ? photo
                            : resolveMediaSrc('', photo)
                        }
                        alt={`Akademiya rasmi ${idx + 1}`}
                        className="aspect-[4/3] w-full object-cover"
                      />
                      <button
                        type="button"
                        onClick={() =>
                          setSettings({
                            ...settings,
                            academyPhotos: settings.academyPhotos.filter((_, i) => i !== idx),
                          })
                        }
                        className="absolute right-1.5 top-1.5 rounded-lg bg-red-600 p-1 text-white shadow"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
              <div className="flex flex-wrap gap-2">
                <input
                  value={academyPhotoUrl}
                  onChange={(e) => setAcademyPhotoUrl(e.target.value)}
                  placeholder="Rasm URL manzili"
                  className="flex-1 rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
                <button
                  type="button"
                  onClick={() => {
                    if (!academyPhotoUrl.trim()) return;
                    setSettings({
                      ...settings,
                      academyPhotos: [...settings.academyPhotos, academyPhotoUrl.trim()],
                    });
                    setAcademyPhotoUrl('');
                  }}
                  className="rounded-xl bg-navy px-4 py-2 text-xs font-semibold text-white"
                >
                  URL qo‘shish
                </button>
              </div>
              <input
                type="file"
                accept="image/*"
                onChange={async (e) => {
                  const file = e.target.files?.[0];
                  if (!file) return;
                  setUploadingMedia(true);
                  try {
                    const b64 = await compressImageToBase64(file);
                    setSettings({
                      ...settings,
                      academyPhotos: [...settings.academyPhotos, `data:image/jpeg;base64,${b64}`],
                    });
                  } catch {
                    try {
                      const url = await uploadMediaFileToStorage(file, 'gallery');
                      setSettings({
                        ...settings,
                        academyPhotos: [...settings.academyPhotos, url],
                      });
                    } catch (err) {
                      showToast(err instanceof Error ? err.message : 'Rasm yuklashda xatolik');
                    }
                  } finally {
                    setUploadingMedia(false);
                  }
                }}
                className="w-full text-xs"
              />
            </div>

            {/* Stats */}
            <div className="space-y-2 border-t border-slate-100 pt-4">
              <div className="text-sm font-semibold text-navy">Statistika</div>
              {settings.stats.map((s, idx) => (
                <div key={idx} className="flex items-center justify-between text-sm">
                  <span>{s.label}: {s.value}+</span>
                  <button
                    type="button"
                    onClick={() => setSettings({ ...settings, stats: settings.stats.filter((_, i) => i !== idx) })}
                    className="text-xs text-red-600"
                  >
                    O‘chirish
                  </button>
                </div>
              ))}
              <div className="flex gap-2">
                <input
                  value={statLabel}
                  onChange={(e) => setStatLabel(e.target.value)}
                  placeholder="Ko'rsatkich nomi"
                  className="flex-1 rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
                <input
                  type="number"
                  value={statValue}
                  onChange={(e) => setStatValue(e.target.value)}
                  placeholder="Son"
                  className="w-24 rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
                <button
                  type="button"
                  onClick={() => {
                    if (!statLabel.trim()) return;
                    setSettings({
                      ...settings,
                      stats: [...settings.stats, { label: statLabel.trim(), value: Number(statValue || 0) }],
                    });
                    setStatLabel('');
                    setStatValue('');
                  }}
                  className="rounded-xl bg-navy px-4 py-2 text-xs font-semibold text-white"
                >
                  Qo‘shish
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={uploadingMedia}
              className="rounded-xl bg-royal px-6 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-60"
            >
              Saqlash
            </button>
          </form>
        )}

        {tab === 'messages' && (
          <div className="space-y-3">
            <h2 className="font-display text-xl font-bold text-navy">Murojaatlar</h2>
            {messages.length === 0 ? (
              <div className="rounded-2xl border border-slate-200 bg-white p-6 text-sm text-slate-500">
                Hozircha murojaatlar yo‘q.
              </div>
            ) : (
              messages.map((m) => (
                <div key={m.id} className="rounded-2xl border border-slate-200 bg-white p-5">
                  <div className="flex items-center justify-between">
                    <div className="font-semibold text-navy">{m.fullName}</div>
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-xs ${
                        m.read ? 'bg-slate-100 text-slate-600' : 'bg-blue-50 text-royal'
                      }`}
                    >
                      {m.read ? "O'qilgan" : 'Yangi'}
                    </span>
                  </div>
                  <div className="mt-1 text-sm font-medium text-royal">{m.phone}</div>
                  {m.courseName && <div className="mt-1 text-xs text-slate-500">Kurs: {m.courseName}</div>}
                  {m.message && <p className="mt-2 text-sm text-slate-700">{m.message}</p>}
                  <div className="mt-3 flex gap-3">
                    <button
                      type="button"
                      onClick={() =>
                        updateDoc(doc(db, 'contact_messages', m.id), {
                          read: !m.read,
                          updatedAt: serverTimestamp(),
                        })
                      }
                      className="text-xs font-semibold text-royal"
                    >
                      {m.read ? "O'qilmagan" : "O'qilgan deb belgilash"}
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteDoc('contact_messages', m.id, m.fullName)}
                      className="text-xs font-semibold text-red-600"
                    >
                      O‘chirish
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        )}
      </main>

      {/* Course Editor Modal */}
      {courseForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy/60 p-4">
          <form
            onSubmit={handleSaveCourse}
            className="max-h-[90vh] w-full max-w-lg space-y-3 overflow-y-auto rounded-3xl bg-white p-6"
          >
            <h3 className="font-display text-lg font-bold text-navy">
              {courseForm.id ? 'Kursni tahrirlash' : 'Yangi kurs'}
            </h3>
            <input
              required
              value={courseForm.title || ''}
              onChange={(e) => setCourseForm({ ...courseForm, title: e.target.value })}
              placeholder="Kurs nomi *"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <textarea
              required
              rows={2}
              value={courseForm.shortDescription || ''}
              onChange={(e) => setCourseForm({ ...courseForm, shortDescription: e.target.value })}
              placeholder="Qisqa tavsif *"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <textarea
              rows={3}
              value={courseForm.fullDescription || ''}
              onChange={(e) => setCourseForm({ ...courseForm, fullDescription: e.target.value })}
              placeholder="Batafsil tavsif"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <div className="grid grid-cols-2 gap-2">
              <input
                value={courseForm.durationText || ''}
                onChange={(e) => setCourseForm({ ...courseForm, durationText: e.target.value })}
                placeholder="Davomiyligi"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={courseForm.priceText || ''}
                onChange={(e) => setCourseForm({ ...courseForm, priceText: e.target.value })}
                placeholder="Narxi"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={courseForm.scheduleText || ''}
                onChange={(e) => setCourseForm({ ...courseForm, scheduleText: e.target.value })}
                placeholder="Dars jadvali"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={courseForm.ageGroupText || ''}
                onChange={(e) => setCourseForm({ ...courseForm, ageGroupText: e.target.value })}
                placeholder="Yosh guruhi"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <div className="grid grid-cols-2 gap-2">
              <select
                value={courseForm.iconKey || 'code'}
                onChange={(e) => setCourseForm({ ...courseForm, iconKey: e.target.value })}
                className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm"
              >
                <option value="code">Ikonka: Dasturlash</option>
                <option value="robotics">Ikonka: Robototexnika</option>
                <option value="design">Ikonka: Grafik dizayn</option>
                <option value="ai">Ikonka: Sun'iy intellekt</option>
              </select>
              <input
                type="number"
                value={courseForm.displayOrder ?? 0}
                onChange={(e) => setCourseForm({ ...courseForm, displayOrder: Number(e.target.value) })}
                placeholder="Tartib raqami"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <input
              value={courseForm.imageUrl || ''}
              onChange={(e) => setCourseForm({ ...courseForm, imageUrl: e.target.value })}
              placeholder="Kurs rasmi URL (ixtiyoriy)"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <input
              type="file"
              accept="image/*"
              onChange={async (e) => {
                const file = e.target.files?.[0];
                if (!file) return;
                setUploadingMedia(true);
                try {
                  const b64 = await compressImageToBase64(file);
                  setCourseForm({ ...courseForm, imageBase64: b64 });
                } catch {
                  try {
                    const url = await uploadMediaFileToStorage(file, 'courses');
                    setCourseForm({ ...courseForm, imageUrl: url });
                  } catch (err) {
                    showToast(err instanceof Error ? err.message : 'Rasm yuklashda xatolik');
                  }
                } finally {
                  setUploadingMedia(false);
                }
              }}
              className="w-full text-xs"
            />
            <label className="flex items-center gap-2 text-sm text-navy">
              <input
                type="checkbox"
                checked={courseForm.published ?? true}
                onChange={(e) => setCourseForm({ ...courseForm, published: e.target.checked })}
              />
              Saytda chop etish
            </label>
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setCourseForm(null)}
                className="rounded-xl border border-slate-200 px-4 py-2 text-sm"
              >
                Bekor qilish
              </button>
              <button
                type="submit"
                disabled={uploadingMedia}
                className="rounded-xl bg-royal px-5 py-2 text-sm font-semibold text-white disabled:opacity-60"
              >
                Saqlash
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Gallery Editor Modal */}
      {galleryForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy/60 p-4">
          <form
            onSubmit={handleSaveGallery}
            className="max-h-[90vh] w-full max-w-lg space-y-3 overflow-y-auto rounded-3xl bg-white p-6"
          >
            <h3 className="font-display text-lg font-bold text-navy">
              {galleryForm.id ? 'Lavhani tahrirlash' : 'Yangi galereya lavhasi'}
            </h3>
            <div className="flex gap-2">
              {(['photo', 'video'] as const).map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => setGalleryForm({ ...galleryForm, mediaType: t })}
                  className={`rounded-xl px-4 py-1.5 text-xs font-semibold ${
                    galleryForm.mediaType === t ? 'bg-navy text-white' : 'bg-lightBg text-slate-600'
                  }`}
                >
                  {t === 'photo' ? 'Rasm' : 'Video'}
                </button>
              ))}
            </div>
            <input
              required
              value={galleryForm.title || ''}
              onChange={(e) => setGalleryForm({ ...galleryForm, title: e.target.value })}
              placeholder="Sarlavha *"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <div className="grid grid-cols-2 gap-2">
              <input
                required
                value={galleryForm.category || ''}
                onChange={(e) => setGalleryForm({ ...galleryForm, category: e.target.value })}
                placeholder="Kategoriya *"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
              <input
                value={galleryForm.publishedDateText || ''}
                onChange={(e) => setGalleryForm({ ...galleryForm, publishedDateText: e.target.value })}
                placeholder="Sana (masalan: 15.05.2026)"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <textarea
              rows={2}
              value={galleryForm.description || ''}
              onChange={(e) => setGalleryForm({ ...galleryForm, description: e.target.value })}
              placeholder="Tavsif"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <input
              value={galleryForm.mediaUrl || ''}
              onChange={(e) => setGalleryForm({ ...galleryForm, mediaUrl: e.target.value })}
              placeholder="Rasm yoki video URL (YouTube / MP4)"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <input
              type="file"
              accept={galleryForm.mediaType === 'video' ? 'video/*' : 'image/*'}
              onChange={async (e) => {
                const file = e.target.files?.[0];
                if (!file) return;
                setUploadingMedia(true);
                try {
                  if (galleryForm.mediaType === 'photo') {
                    const b64 = await compressImageToBase64(file);
                    setGalleryForm({ ...galleryForm, mediaBase64: b64 });
                  } else {
                    const url = await uploadMediaFileToStorage(file, 'gallery');
                    setGalleryForm({ ...galleryForm, mediaUrl: url });
                  }
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Media yuklashda xatolik');
                } finally {
                  setUploadingMedia(false);
                }
              }}
              className="w-full text-xs"
            />
            <label className="flex items-center gap-2 text-sm text-navy">
              <input
                type="checkbox"
                checked={galleryForm.published ?? true}
                onChange={(e) => setGalleryForm({ ...galleryForm, published: e.target.checked })}
              />
              Saytda chop etish
            </label>
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setGalleryForm(null)}
                className="rounded-xl border border-slate-200 px-4 py-2 text-sm"
              >
                Bekor qilish
              </button>
              <button
                type="submit"
                disabled={uploadingMedia}
                className="rounded-xl bg-royal px-5 py-2 text-sm font-semibold text-white disabled:opacity-60"
              >
                {uploadingMedia ? 'Yuklanmoqda...' : 'Saqlash'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Advantage Editor Modal */}
      {advantageForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy/60 p-4">
          <form
            onSubmit={handleSaveAdvantage}
            className="max-h-[90vh] w-full max-w-lg space-y-3 overflow-y-auto rounded-3xl bg-white p-6"
          >
            <h3 className="font-display text-lg font-bold text-navy">
              {advantageForm.id ? 'Afzallikni tahrirlash' : 'Yangi afzallik'}
            </h3>
            <input
              required
              value={advantageForm.title || ''}
              onChange={(e) => setAdvantageForm({ ...advantageForm, title: e.target.value })}
              placeholder="Sarlavha *"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <textarea
              required
              rows={3}
              value={advantageForm.description || ''}
              onChange={(e) => setAdvantageForm({ ...advantageForm, description: e.target.value })}
              placeholder="Tavsif *"
              className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
            />
            <div className="grid grid-cols-2 gap-2">
              <select
                value={advantageForm.iconKey || 'school'}
                onChange={(e) => setAdvantageForm({ ...advantageForm, iconKey: e.target.value })}
                className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm"
              >
                <option value="school">Ikonka: Bilim</option>
                <option value="build">Ikonka: Amaliyot</option>
                <option value="lightbulb">Ikonka: Kreativlik</option>
                <option value="rocket">Ikonka: Loyihalar</option>
              </select>
              <input
                type="number"
                value={advantageForm.displayOrder ?? 0}
                onChange={(e) =>
                  setAdvantageForm({ ...advantageForm, displayOrder: Number(e.target.value) })
                }
                placeholder="Tartib raqami"
                className="rounded-xl border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <label className="flex items-center gap-2 text-sm text-navy">
              <input
                type="checkbox"
                checked={advantageForm.published ?? true}
                onChange={(e) => setAdvantageForm({ ...advantageForm, published: e.target.checked })}
              />
              Saytda chop etish
            </label>
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setAdvantageForm(null)}
                className="rounded-xl border border-slate-200 px-4 py-2 text-sm"
              >
                Bekor qilish
              </button>
              <button
                type="submit"
                className="rounded-xl bg-royal px-5 py-2 text-sm font-semibold text-white"
              >
                Saqlash
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
