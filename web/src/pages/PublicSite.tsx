import { FormEvent, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Brain,
  CheckCircle2,
  Code2,
  Cpu,
  ExternalLink,
  Image as ImageIcon,
  Layers,
  Lightbulb,
  MapPin,
  Palette,
  Phone,
  Play,
  Rocket,
  Send,
  Sparkles,
  Wrench,
  X,
} from 'lucide-react';
import {
  addDoc,
  collection,
  doc,
  onSnapshot,
  query,
  serverTimestamp,
  where,
} from 'firebase/firestore';
import { db, isFirebaseConfigured } from '../firebase';
import {
  DEFAULT_ADVANTAGES,
  DEFAULT_COURSES,
  DEFAULT_SITE_SETTINGS,
  resolveCourseImage,
  resolveMediaSrc,
} from '../defaults';
import { Advantage, Course, GalleryItem, SiteSettings } from '../types';
import { Navbar } from '../components/Navbar';
import { Footer } from '../components/Footer';

function AnimatedCounter({ value }: { value: number }) {
  const [display, setDisplay] = useState(0);
  useEffect(() => {
    let start = 0;
    const duration = 700;
    const stepTime = 20;
    const steps = Math.max(1, duration / stepTime);
    const increment = value / steps;
    const timer = window.setInterval(() => {
      start += increment;
      if (start >= value) {
        setDisplay(value);
        window.clearInterval(timer);
      } else {
        setDisplay(Math.floor(start));
      }
    }, stepTime);
    return () => window.clearInterval(timer);
  }, [value]);

  return <span>{display}+</span>;
}

function getCourseIcon(iconKey: string) {
  switch (iconKey) {
    case 'code':
      return <Code2 className="h-5 w-5 text-cyanAccent" />;
    case 'robotics':
      return <Cpu className="h-5 w-5 text-cyanAccent" />;
    case 'design':
      return <Palette className="h-5 w-5 text-cyanAccent" />;
    case 'ai':
      return <Brain className="h-5 w-5 text-cyanAccent" />;
    default:
      return <Sparkles className="h-5 w-5 text-cyanAccent" />;
  }
}

function getAdvantageIcon(iconKey: string) {
  switch (iconKey) {
    case 'build':
      return <Wrench className="h-6 w-6 text-royal" />;
    case 'lightbulb':
      return <Lightbulb className="h-6 w-6 text-royal" />;
    case 'rocket':
      return <Rocket className="h-6 w-6 text-royal" />;
    default:
      return <Layers className="h-6 w-6 text-royal" />;
  }
}

export function PublicSite() {
  const [settings, setSettings] = useState<SiteSettings>(DEFAULT_SITE_SETTINGS);
  const hasServerSettingsRef = useRef(false);
  const [courses, setCourses] = useState<Course[]>(DEFAULT_COURSES);
  const [gallery, setGallery] = useState<GalleryItem[]>([]);
  const [advantages, setAdvantages] = useState<Advantage[]>(DEFAULT_ADVANTAGES);

  const [selectedCourseModal, setSelectedCourseModal] = useState<Course | null>(null);
  const [galleryTypeFilter, setGalleryTypeFilter] = useState<'all' | 'photo' | 'video'>('all');
  const [galleryCategoryFilter, setGalleryCategoryFilter] = useState<string>('Barchasi');
  const [lightboxItem, setLightboxItem] = useState<GalleryItem | null>(null);
  const [videoModalItem, setVideoModalItem] = useState<GalleryItem | null>(null);

  // Contact form
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [courseName, setCourseName] = useState('');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [submitStatus, setSubmitStatus] = useState<{ type: 'success' | 'error'; text: string } | null>(
    null
  );

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setSelectedCourseModal(null);
        setLightboxItem(null);
        setVideoModalItem(null);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  useEffect(() => {
    if (!isFirebaseConfigured) return;

    const unsubSettings = onSnapshot(doc(db, 'site_settings', 'main'), (snap) => {
      if (snap.exists()) {
        hasServerSettingsRef.current = true;
        setSettings({ ...DEFAULT_SITE_SETTINGS, ...(snap.data() as Partial<SiteSettings>) });
      }
    });

    const unsubCourses = onSnapshot(
      query(collection(db, 'courses'), where('published', '==', true)),
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<Course, 'id'>) }))
          .sort((a, b) => a.displayOrder - b.displayOrder);
        if (list.length > 0 || hasServerSettingsRef.current) {
          setCourses(list);
        }
      }
    );

    const unsubGallery = onSnapshot(
      query(collection(db, 'gallery'), where('published', '==', true)),
      (snap) => {
        const list = snap.docs.map((d) => ({
          id: d.id,
          ...(d.data() as Omit<GalleryItem, 'id'>),
        }));
        setGallery(list);
      }
    );

    const unsubAdvantages = onSnapshot(
      query(collection(db, 'advantages'), where('published', '==', true)),
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<Advantage, 'id'>) }))
          .sort((a, b) => a.displayOrder - b.displayOrder);
        if (list.length > 0 || hasServerSettingsRef.current) {
          setAdvantages(list);
        }
      }
    );

    return () => {
      unsubSettings();
      unsubCourses();
      unsubGallery();
      unsubAdvantages();
    };
  }, []);

  const galleryCategories = useMemo(() => {
    const cats = Array.from(new Set(gallery.map((g) => g.category).filter(Boolean)));
    return ['Barchasi', ...cats];
  }, [gallery]);

  const filteredGallery = useMemo(() => {
    return gallery.filter((item) => {
      const typeOk = galleryTypeFilter === 'all' || item.mediaType === galleryTypeFilter;
      const catOk = galleryCategoryFilter === 'Barchasi' || item.category === galleryCategoryFilter;
      return typeOk && catOk;
    });
  }, [gallery, galleryTypeFilter, galleryCategoryFilter]);

  function handleRegisterCourse(title: string) {
    setCourseName(title);
    setSelectedCourseModal(null);
    document.getElementById('contact')?.scrollIntoView({ behavior: 'smooth' });
  }

  async function handleContactSubmit(e: FormEvent) {
    e.preventDefault();
    setSubmitStatus(null);
    if (fullName.trim().length < 2) {
      setSubmitStatus({ type: 'error', text: 'Iltimos, ism-familiyangizni kiriting.' });
      return;
    }
    if (phone.trim().length < 5) {
      setSubmitStatus({ type: 'error', text: "Iltimos, to'g'ri telefon raqamini kiriting." });
      return;
    }
    if (!isFirebaseConfigured) {
      setSubmitStatus({
        type: 'error',
        text: "Backend Firebase konfiguratsiyasi hali .env faylida sozlanmagan. Iltimos, administrator bilan bog'laning.",
      });
      return;
    }

    setSubmitting(true);
    try {
      await addDoc(collection(db, 'contact_messages'), {
        fullName: fullName.trim(),
        phone: phone.trim(),
        courseName: courseName.trim(),
        message: message.trim(),
        read: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
      setFullName('');
      setPhone('');
      setMessage('');
      setSubmitStatus({
        type: 'success',
        text: "Murojaatingiz muvaffaqiyatli yuborildi! Tez orada administrator siz bilan bog'lanadi.",
      });
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Xabarni yuborishda xatolik yuz berdi.';
      setSubmitStatus({ type: 'error', text: msg });
    } finally {
      setSubmitting(false);
    }
  }

  const tgAdmin = settings.telegramAdmin.replace(/^@/, '');
  const tgChannel = settings.telegramChannel.replace(/^@/, '');

  return (
    <div className="min-h-screen bg-white text-ink">
      <Navbar />

      {/* A. HERO SECTION */}
      <section id="home" className="bg-gradient-to-b from-lightBg to-white py-16 sm:py-24">
        <div className="mx-auto grid max-w-7xl items-center gap-12 px-4 sm:px-6 lg:grid-cols-2 lg:px-8">
          <div className="space-y-6">
            <span className="inline-flex items-center gap-2 rounded-full bg-blue-50 px-4 py-1.5 text-xs font-semibold text-royal">
              <Sparkles className="h-3.5 w-3.5" />
              {settings.secondarySlogan}
            </span>
            <h1 className="font-display text-4xl font-extrabold leading-tight tracking-tight text-navy sm:text-5xl">
              {settings.heroTitle}
            </h1>
            <p className="max-w-xl text-lg leading-relaxed text-slate-600">
              {settings.heroDescription}
            </p>
            <p className="font-display text-base font-bold text-royal">{settings.mainSlogan}</p>
            <div className="flex flex-wrap gap-3 pt-2">
              <a
                href="#courses"
                className="inline-flex items-center gap-2 rounded-xl bg-royal px-6 py-3.5 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
              >
                Kurslarimiz
                <ArrowRight className="h-4 w-4" />
              </a>
              <a
                href="#contact"
                className="inline-flex items-center gap-2 rounded-xl border border-navy/20 bg-white px-6 py-3.5 text-sm font-semibold text-navy transition hover:border-navy"
              >
                Biz bilan bog‘lanish
              </a>
            </div>
          </div>

          <div className="relative">
            <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-lg">
              <img
                src={
                  settings.academyPhotos[0]
                    ? settings.academyPhotos[0].startsWith('http') ||
                      settings.academyPhotos[0].startsWith('/') ||
                      settings.academyPhotos[0].startsWith('data:')
                      ? settings.academyPhotos[0]
                      : resolveMediaSrc('', settings.academyPhotos[0])
                    : '/images/img_hero_academy.jpg'
                }
                alt="Campus IT Academy o'quv muhiti"
                className="aspect-[16/10] w-full object-cover"
              />
            </div>
          </div>
        </div>

        {settings.stats.length > 0 && (
          <div className="mx-auto mt-14 grid max-w-7xl gap-4 px-4 sm:grid-cols-2 sm:px-6 lg:grid-cols-4 lg:px-8">
            {settings.stats.map((stat, i) => (
              <div
                key={`${stat.label}-${i}`}
                className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
              >
                <div className="font-display text-3xl font-extrabold text-royal">
                  <AnimatedCounter value={stat.value} />
                </div>
                <div className="mt-1 text-sm font-medium text-slate-600">{stat.label}</div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* B. ABOUT US */}
      <section id="about" className="py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="grid items-center gap-12 lg:grid-cols-2">
            <div className="space-y-6">
              <span className="inline-block rounded-full bg-blue-50 px-3.5 py-1 text-xs font-semibold uppercase tracking-wider text-royal">
                Markaz haqimizda
              </span>
              <h2 className="font-display text-3xl font-bold text-navy sm:text-4xl">
                {settings.aboutTitle}
              </h2>
              <p className="text-base leading-relaxed text-slate-600">{settings.aboutDescription}</p>
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="rounded-2xl border border-slate-200 bg-lightBg p-5">
                  <h3 className="font-display text-base font-bold text-navy">Missiyamiz</h3>
                  <p className="mt-2 text-sm text-slate-600">{settings.mission}</p>
                </div>
                <div className="rounded-2xl border border-slate-200 bg-lightBg p-5">
                  <h3 className="font-display text-base font-bold text-navy">Maqsad va qarash</h3>
                  <p className="mt-2 text-sm text-slate-600">{settings.vision}</p>
                </div>
              </div>
              <div className="rounded-2xl border border-slate-200 p-5">
                <h3 className="font-display text-base font-bold text-navy">O‘quv muhiti</h3>
                <p className="mt-2 text-sm text-slate-600">{settings.learningEnvironment}</p>
              </div>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              {(settings.academyPhotos.length > 0
                ? settings.academyPhotos
                : ['/images/img_hero_academy.jpg']
              ).map((photo, idx) => (
                <img
                  key={idx}
                  src={
                    photo.startsWith('http') || photo.startsWith('/') || photo.startsWith('data:')
                      ? photo
                      : resolveMediaSrc('', photo)
                  }
                  alt="Campus IT Academy"
                  className={`w-full rounded-2xl border border-slate-200 object-cover shadow-sm ${
                    idx === 0 && settings.academyPhotos.length <= 1 ? 'aspect-[16/10] sm:col-span-2' : 'aspect-[4/3]'
                  }`}
                />
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* C. OUR COURSES */}
      <section id="courses" className="bg-lightBg py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="max-w-2xl">
            <span className="inline-block rounded-full bg-blue-100/70 px-3.5 py-1 text-xs font-semibold uppercase tracking-wider text-royal">
              Ta’lim yo‘nalishlari
            </span>
            <h2 className="mt-3 font-display text-3xl font-bold text-navy sm:text-4xl">
              Bizning kurslarimiz
            </h2>
            <p className="mt-3 text-base text-slate-600">
              Zamonaviy texnologiyalarga asoslangan amaliy kurslar bilan kelajak kasbingizni egallang.
            </p>
          </div>

          <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {courses.map((course) => {
              const imgSrc = resolveCourseImage(course);
              return (
                <div
                  key={course.id}
                  className="flex flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-md"
                >
                  <div className="relative aspect-[4/3] bg-navy">
                    {imgSrc ? (
                      <img
                        src={imgSrc}
                        alt={course.title}
                        loading="lazy"
                        className="h-full w-full object-cover"
                      />
                    ) : (
                      <div className="flex h-full w-full flex-col items-center justify-center bg-gradient-to-br from-navy to-royal p-6 text-white">
                        <Brain className="h-12 w-12 text-cyanAccent" />
                        <span className="mt-2 text-xs font-semibold tracking-wider text-cyanAccent">
                          AI & MACHINE LEARNING
                        </span>
                      </div>
                    )}
                    <div className="absolute left-3 top-3 inline-flex items-center gap-1.5 rounded-full bg-navy/85 px-3 py-1 text-xs font-semibold text-white">
                      {getCourseIcon(course.iconKey)}
                      <span>{course.title}</span>
                    </div>
                  </div>

                  <div className="flex flex-1 flex-col p-5">
                    <h3 className="font-display text-lg font-bold text-navy">{course.title}</h3>
                    <p className="mt-2 flex-1 text-sm leading-relaxed text-slate-600">
                      {course.shortDescription}
                    </p>

                    {(course.durationText || course.priceText) && (
                      <div className="mt-3 flex flex-wrap gap-1.5 text-xs text-slate-600">
                        {course.durationText && (
                          <span className="rounded-md bg-lightBg px-2.5 py-1">{course.durationText}</span>
                        )}
                        {course.priceText && (
                          <span className="rounded-md bg-blue-50 px-2.5 py-1 font-medium text-royal">
                            {course.priceText}
                          </span>
                        )}
                      </div>
                    )}

                    <div className="mt-5 flex gap-2">
                      <button
                        type="button"
                        onClick={() => setSelectedCourseModal(course)}
                        className="flex-1 rounded-xl border border-slate-200 px-3 py-2.5 text-xs font-semibold text-navy transition hover:border-navy"
                      >
                        Batafsil
                      </button>
                      <button
                        type="button"
                        onClick={() => handleRegisterCourse(course.title)}
                        className="flex-1 rounded-xl bg-royal px-3 py-2.5 text-xs font-semibold text-white transition hover:bg-blue-700"
                      >
                        Ro‘yxatdan o‘tish
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* D. LESSON MOMENTS / GALLERY */}
      <section id="gallery" className="py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
            <div>
              <span className="inline-block rounded-full bg-blue-50 px-3.5 py-1 text-xs font-semibold uppercase tracking-wider text-royal">
                Akademiya hayoti
              </span>
              <h2 className="mt-3 font-display text-3xl font-bold text-navy sm:text-4xl">
                Dars jarayonidan lavhalar
              </h2>
            </div>

            <div className="flex flex-wrap gap-2">
              {(['all', 'photo', 'video'] as const).map((type) => (
                <button
                  key={type}
                  type="button"
                  onClick={() => setGalleryTypeFilter(type)}
                  className={`rounded-full px-4 py-1.5 text-xs font-semibold transition ${
                    galleryTypeFilter === type
                      ? 'bg-navy text-white'
                      : 'border border-slate-200 bg-white text-slate-600 hover:border-navy'
                  }`}
                >
                  {type === 'all' ? 'Barchasi' : type === 'photo' ? 'Rasmlar' : 'Videolar'}
                </button>
              ))}
            </div>
          </div>

          {galleryCategories.length > 1 && (
            <div className="mt-5 flex flex-wrap gap-2">
              {galleryCategories.map((cat) => (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setGalleryCategoryFilter(cat)}
                  className={`rounded-full px-3.5 py-1 text-xs font-medium transition ${
                    galleryCategoryFilter === cat
                      ? 'bg-royal text-white'
                      : 'bg-lightBg text-slate-600 hover:bg-slate-200'
                  }`}
                >
                  {cat}
                </button>
              ))}
            </div>
          )}

          {filteredGallery.length === 0 ? (
            <div className="mt-10 rounded-3xl border border-dashed border-slate-300 bg-lightBg p-12 text-center">
              <ImageIcon className="mx-auto h-10 w-10 text-royal" />
              <h3 className="mt-3 font-display text-lg font-semibold text-navy">
                Hozircha dars jarayonidan lavhalar joylanmagan
              </h3>
              <p className="mx-auto mt-1 max-w-md text-sm text-slate-600">
                Administrator panelidan yangi rasm yoki video chop etilganda, bu bo‘lim avtomatik yangilanadi.
              </p>
            </div>
          ) : (
            <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {filteredGallery.map((item) => {
                const src = resolveMediaSrc(item.mediaUrl, item.mediaBase64);
                return (
                  <div
                    key={item.id}
                    onClick={() =>
                      item.mediaType === 'video' ? setVideoModalItem(item) : setLightboxItem(item)
                    }
                    className="group cursor-pointer overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-md"
                  >
                    <div className="relative aspect-[16/10] bg-navy">
                      {item.mediaType === 'photo' && src ? (
                        <img
                          src={src}
                          alt={item.title}
                          loading="lazy"
                          className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
                        />
                      ) : item.mediaBase64 ? (
                        <img
                          src={resolveMediaSrc('', item.mediaBase64)}
                          alt={item.title}
                          loading="lazy"
                          className="h-full w-full object-cover"
                        />
                      ) : (
                        <div className="flex h-full w-full items-center justify-center bg-navy text-cyanAccent">
                          <Play className="h-12 w-12" />
                        </div>
                      )}

                      {item.mediaType === 'video' && (
                        <div className="absolute inset-0 flex items-center justify-center bg-navy/40">
                          <div className="flex h-14 w-14 items-center justify-center rounded-full bg-royal text-white shadow-lg">
                            <Play className="ml-0.5 h-7 w-7" />
                          </div>
                        </div>
                      )}

                      <span className="absolute left-3 top-3 rounded-full bg-navy/85 px-3 py-1 text-[11px] font-semibold text-cyanAccent">
                        {item.category}
                      </span>
                    </div>
                    <div className="p-5">
                      <div className="text-xs font-medium text-slate-400">
                        {item.publishedDateText}
                      </div>
                      <h3 className="mt-1 font-display text-lg font-bold text-navy">
                        {item.title}
                      </h3>
                      {item.description && (
                        <p className="mt-2 line-clamp-2 text-sm text-slate-600">
                          {item.description}
                        </p>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </section>

      {/* E. WHY CHOOSE US */}
      <section id="advantages" className="bg-lightBg py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="max-w-2xl">
            <span className="inline-block rounded-full bg-blue-100/70 px-3.5 py-1 text-xs font-semibold uppercase tracking-wider text-royal">
              Nima uchun biz?
            </span>
            <h2 className="mt-3 font-display text-3xl font-bold text-navy sm:text-4xl">
              Campus IT Academy afzalliklari
            </h2>
          </div>

          <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {advantages.map((adv) => (
              <div
                key={adv.id}
                className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
              >
                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-blue-50">
                  {getAdvantageIcon(adv.iconKey)}
                </div>
                <h3 className="mt-4 font-display text-lg font-bold text-navy">{adv.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-600">{adv.description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* F. CONTACT SECTION */}
      <section id="contact" className="py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="grid gap-12 lg:grid-cols-2">
            <div className="space-y-6">
              <span className="inline-block rounded-full bg-blue-50 px-3.5 py-1 text-xs font-semibold uppercase tracking-wider text-royal">
                Aloqa
              </span>
              <h2 className="font-display text-3xl font-bold text-navy sm:text-4xl">
                Biz bilan bog‘laning
              </h2>
              <p className="text-base text-slate-600">
                Kurslar haqida batafsil ma’lumot olish yoki ro‘yxatdan o‘tish uchun qo‘ng‘iroq qiling, Telegram’dan yozing yoki ariza qoldiring.
              </p>

              <div className="grid gap-4 sm:grid-cols-2">
                <a
                  href={`tel:${settings.phonePrimary.replace(/\s+/g, '')}`}
                  className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-lightBg p-4 transition hover:border-royal"
                >
                  <Phone className="h-5 w-5 text-royal" />
                  <div>
                    <div className="text-xs text-slate-500">Telefon 1</div>
                    <div className="font-semibold text-navy">{settings.phonePrimary}</div>
                  </div>
                </a>
                <a
                  href={`tel:${settings.phoneSecondary.replace(/\s+/g, '')}`}
                  className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-lightBg p-4 transition hover:border-royal"
                >
                  <Phone className="h-5 w-5 text-royal" />
                  <div>
                    <div className="text-xs text-slate-500">Telefon 2</div>
                    <div className="font-semibold text-navy">{settings.phoneSecondary}</div>
                  </div>
                </a>
              </div>

              <div className="flex flex-wrap gap-3">
                <a
                  href={`https://t.me/${tgAdmin}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 rounded-xl bg-navy px-5 py-3 text-sm font-semibold text-white transition hover:bg-slate-800"
                >
                  <Send className="h-4 w-4 text-cyanAccent" />
                  Telegram admin ({settings.telegramAdmin})
                </a>
                <a
                  href={`https://t.me/${tgChannel}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 rounded-xl border border-slate-200 px-5 py-3 text-sm font-semibold text-navy transition hover:border-royal"
                >
                  <Send className="h-4 w-4 text-royal" />
                  Telegram kanal ({settings.telegramChannel})
                </a>
              </div>

              <a
                href={settings.mapsUrl}
                target="_blank"
                rel="noreferrer"
                className="flex items-center justify-between rounded-2xl border border-slate-200 p-4 transition hover:border-royal"
              >
                <div className="flex items-center gap-3">
                  <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-royal">
                    <MapPin className="h-5 w-5" />
                  </div>
                  <div>
                    <div className="font-semibold text-navy">Google Maps manzili</div>
                    <div className="text-xs text-slate-500">{settings.address || settings.mapsUrl}</div>
                  </div>
                </div>
                <ExternalLink className="h-4 w-4 text-royal" />
              </a>
            </div>

            <form
              onSubmit={handleContactSubmit}
              className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8"
            >
              <h3 className="font-display text-xl font-bold text-navy">
                Ariza va murojaat qoldirish
              </h3>
              <div className="mt-6 space-y-4">
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-slate-600">
                    Ism va familiya *
                  </label>
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="Masalan: Azizbek Karimov"
                    className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-royal"
                  />
                </div>
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-slate-600">
                    Telefon raqami *
                  </label>
                  <input
                    type="tel"
                    required
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="+998 90 123 45 67"
                    className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-royal"
                  />
                </div>
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-slate-600">
                    Kursni tanlang
                  </label>
                  <select
                    value={courseName}
                    onChange={(e) => setCourseName(e.target.value)}
                    className="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-royal"
                  >
                    <option value="">Tanlang...</option>
                    {courses.map((c) => (
                      <option key={c.id} value={c.title}>
                        {c.title}
                      </option>
                    ))}
                    <option value="Umumiy maslahat">Umumiy maslahat</option>
                  </select>
                </div>
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-slate-600">
                    Xabaringiz
                  </label>
                  <textarea
                    rows={4}
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    placeholder="Savollaringizni yozing..."
                    className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-royal"
                  />
                </div>

                {submitStatus && (
                  <div
                    className={`flex items-start gap-2 rounded-xl p-3 text-sm ${
                      submitStatus.type === 'success'
                        ? 'bg-emerald-50 text-emerald-800'
                        : 'bg-red-50 text-red-700'
                    }`}
                  >
                    {submitStatus.type === 'success' && (
                      <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" />
                    )}
                    <span>{submitStatus.text}</span>
                  </div>
                )}

                <button
                  type="submit"
                  disabled={submitting}
                  className="w-full rounded-xl bg-royal px-6 py-3.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-60"
                >
                  {submitting ? 'Yuborilmoqda...' : 'Yuborish'}
                </button>
              </div>
            </form>
          </div>
        </div>
      </section>

      <Footer settings={settings} courses={courses} />

      {/* Course Detail Modal */}
      {selectedCourseModal && (
        <div
          onClick={() => setSelectedCourseModal(null)}
          className="fixed inset-0 z-50 flex items-center justify-center bg-navy/60 p-4 backdrop-blur-sm"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-3xl bg-white p-6 shadow-xl"
          >
            <div className="flex items-center justify-between">
              <h3 className="font-display text-xl font-bold text-navy">
                {selectedCourseModal.title}
              </h3>
              <button
                type="button"
                onClick={() => setSelectedCourseModal(null)}
                className="rounded-lg p-1.5 hover:bg-lightBg"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            {resolveCourseImage(selectedCourseModal) && (
              <img
                src={resolveCourseImage(selectedCourseModal)}
                alt={selectedCourseModal.title}
                className="mt-4 aspect-video w-full rounded-2xl object-cover"
              />
            )}
            <p className="mt-4 font-semibold text-royal">{selectedCourseModal.shortDescription}</p>
            {selectedCourseModal.fullDescription && (
              <p className="mt-2 text-sm leading-relaxed text-slate-600">
                {selectedCourseModal.fullDescription}
              </p>
            )}
            <div className="mt-4 flex flex-wrap gap-2 text-xs">
              {selectedCourseModal.durationText && (
                <span className="rounded-lg bg-lightBg px-3 py-1.5">
                  Davomiyligi: {selectedCourseModal.durationText}
                </span>
              )}
              {selectedCourseModal.scheduleText && (
                <span className="rounded-lg bg-lightBg px-3 py-1.5">
                  Jadval: {selectedCourseModal.scheduleText}
                </span>
              )}
              {selectedCourseModal.ageGroupText && (
                <span className="rounded-lg bg-lightBg px-3 py-1.5">
                  Yosh: {selectedCourseModal.ageGroupText}
                </span>
              )}
              {selectedCourseModal.priceText && (
                <span className="rounded-lg bg-blue-50 px-3 py-1.5 font-semibold text-royal">
                  Narxi: {selectedCourseModal.priceText}
                </span>
              )}
            </div>
            <button
              type="button"
              onClick={() => handleRegisterCourse(selectedCourseModal.title)}
              className="mt-6 w-full rounded-xl bg-royal py-3 text-sm font-semibold text-white hover:bg-blue-700"
            >
              Kursga yozilish
            </button>
          </div>
        </div>
      )}

      {/* Image Lightbox */}
      {lightboxItem && (
        <div
          onClick={() => setLightboxItem(null)}
          className="fixed inset-0 z-50 flex items-center justify-center bg-navy/85 p-4 backdrop-blur-sm"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-3xl rounded-3xl bg-navy p-5 text-white"
          >
            <div className="flex items-center justify-between">
              <span className="rounded-full bg-white/10 px-3 py-1 text-xs font-semibold text-cyanAccent">
                {lightboxItem.category}
              </span>
              <button type="button" onClick={() => setLightboxItem(null)} className="p-1.5">
                <X className="h-5 w-5" />
              </button>
            </div>
            <img
              src={resolveMediaSrc(lightboxItem.mediaUrl, lightboxItem.mediaBase64)}
              alt={lightboxItem.title}
              className="mt-3 max-h-[65vh] w-full rounded-2xl object-contain"
            />
            <h3 className="mt-4 font-display text-lg font-bold">{lightboxItem.title}</h3>
            <p className="mt-1 text-sm text-slate-300">{lightboxItem.description}</p>
          </div>
        </div>
      )}

      {/* Video Player Modal */}
      {videoModalItem && (
        <div
          onClick={() => setVideoModalItem(null)}
          className="fixed inset-0 z-50 flex items-center justify-center bg-navy/85 p-4 backdrop-blur-sm"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-3xl rounded-3xl bg-navy p-5 text-white"
          >
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold text-cyanAccent">{videoModalItem.category}</span>
              <button type="button" onClick={() => setVideoModalItem(null)} className="p-1.5">
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="mt-3 aspect-video overflow-hidden rounded-2xl bg-black">
              {videoModalItem.mediaUrl &&
              (videoModalItem.mediaUrl.includes('youtube.com') ||
                videoModalItem.mediaUrl.includes('youtu.be')) ? (
                <iframe
                  src={videoModalItem.mediaUrl
                    .replace('watch?v=', 'embed/')
                    .replace('youtu.be/', 'www.youtube.com/embed/')}
                  title={videoModalItem.title}
                  className="h-full w-full"
                  allowFullScreen
                />
              ) : (
                <video
                  src={videoModalItem.mediaUrl}
                  controls
                  autoPlay
                  className="h-full w-full"
                />
              )}
            </div>
            <h3 className="mt-4 font-display text-lg font-bold">{videoModalItem.title}</h3>
            <p className="mt-1 text-sm text-slate-300">{videoModalItem.description}</p>
          </div>
        </div>
      )}
    </div>
  );
}
