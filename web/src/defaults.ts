import { Advantage, Course, SiteSettings } from './types';

export const BOOTSTRAPPED_ADMIN_EMAIL = 'nursaidnasirdinov227@gmail.com';

export const DEFAULT_SITE_SETTINGS: SiteSettings = {
  heroTitle: 'Kelajagingni IT bilan yarat!',
  heroDescription:
    "Campus IT Academy — zamonaviy texnologiyalar, dasturlash va kreativ fikrlashni o'rganish uchun eng yaxshi muhit.",
  mainSlogan: 'Kelajagingni bugundan yarat!',
  secondarySlogan: 'Zamonaviy bilimlar. Cheksiz imkoniyatlar.',
  aboutTitle: 'Biz haqimizda',
  aboutDescription:
    "Campus IT Academy — yoshlar va IT sohasiga qiziquvchilar uchun zamonaviy bilim va amaliy ko'nikmalar berishga yo'naltirilgan o'quv markazi.",
  mission:
    "Har bir o'quvchiga zamonaviy raqamli kasblarni amaliyotga asoslangan holda o'rgatish va texnologik fikrlashni rivojlantirish.",
  vision:
    'Xalqaro standartlarga mos, innovatsion loyihalar va kuchli IT mutaxassislarni yetishtiruvchi yetakchi ta’lim markaziga aylanish.',
  learningEnvironment:
    "Yorug' va zamonaviy jihozlangan auditoriyalar, jamoaviy kovorking hududi hamda amaliy laboratoriyalar o'quvchilarning erkin ijod qilishi uchun yaratilgan.",
  academyPhotos: [],
  stats: [],
  phonePrimary: '+998 93 263 34 56',
  phoneSecondary: '+998 93 038 25 24',
  telegramAdmin: '@Campus_LC_admin',
  telegramChannel: '@Campus_AYTI_academy',
  mapsUrl: 'https://maps.app.goo.gl/qNVE2dnvfTCQ53LX6',
  address: 'Campus IT Academy (Google Maps manzili)',
  footerDescription:
    "Campus IT Academy — zamonaviy texnologiyalar, dasturlash, robototexnika, grafik dizayn va sun'iy intellekt ta'lim markazi.",
  copyrightText: '© 2026 Campus IT Academy. Barcha huquqlar himoyalangan.',
};

export const DEFAULT_COURSES: Course[] = [
  {
    id: 'course_programming',
    title: 'DASTURLASH',
    shortDescription: "Zamonaviy dasturlash tillari va web texnologiyalarini o'rganing.",
    fullDescription:
      "Algoritmlash asoslari, zamonaviy web dasturlash (HTML, CSS, JavaScript, TypeScript, React) hamda backend texnologiyalari bilan real loyihalar yaratishni o'rganasiz.",
    imageUrl: '/images/img_course_programming.jpg',
    iconKey: 'code',
    displayOrder: 1,
    published: true,
  },
  {
    id: 'course_robotics',
    title: 'ROBOTOTEXNIKA',
    shortDescription:
      "Robotlar, elektronika va texnologik loyihalar yaratish sirlarini o'rganing.",
    fullDescription:
      'Mikrokontrollerlar, datchiklar, sxemotexnika va avtomatlashtirilgan tizimlarni loyihalash orqali muhandislik hamda mexatronika ko‘nikmalarini amaliyotda egallaysiz.',
    imageUrl: '/images/img_course_robotics.jpg',
    iconKey: 'robotics',
    displayOrder: 2,
    published: true,
  },
  {
    id: 'course_design',
    title: 'GRAFIK DIZAYN',
    shortDescription:
      'Kreativ fikrlash va professional grafik dizayn ko‘nikmalarini rivojlantiring.',
    fullDescription:
      'Vizual brending, kompozitsiya, tipografika, zamonaviy dizayn dasturlari va UI/UX asoslari yordamida portfolio uchun sifatli kreativ loyihalar tayyorlaysiz.',
    imageUrl: '/images/img_course_design.jpg',
    iconKey: 'design',
    displayOrder: 3,
    published: true,
  },
  {
    id: 'course_ai',
    title: "SUN'IY INTELLEKT",
    shortDescription:
      "Sun'iy intellekt texnologiyalari va AI vositalaridan foydalanishni o'rganing.",
    fullDescription:
      "Zamonaviy AI vositalari, prompt muhandisligi, ma'lumotlar bilan ishlash va sun'iy intellektni kundalik ish hamda raqamli mahsulotlarga tatbiq etishni o'rganasiz.",
    iconKey: 'ai',
    displayOrder: 4,
    published: true,
  },
];

export const DEFAULT_ADVANTAGES: Advantage[] = [
  {
    id: 'adv_modern_knowledge',
    title: 'Zamonaviy IT bilimlar',
    description:
      "Bozor talablariga mos, muntazam yangilanib boradigan o'quv dasturlari asosida ta'lim.",
    iconKey: 'school',
    displayOrder: 1,
    published: true,
  },
  {
    id: 'adv_practical',
    title: "Amaliy mashg'ulotlar",
    description:
      'Har bir mavzu real kod, dizayn va muhandislik topshiriqlari orqali mustahkamlanadi.',
    iconKey: 'build',
    displayOrder: 2,
    published: true,
  },
  {
    id: 'adv_creative',
    title: 'Kreativ muhit',
    description:
      "O'quvchilarni ilhomlantiradigan, jamoaviy ishlash va fikr almashishga qulay zamonaviy makon.",
    iconKey: 'lightbulb',
    displayOrder: 3,
    published: true,
  },
  {
    id: 'adv_projects',
    title: 'Texnologik loyihalar',
    description:
      'Kurs davomida portfoliongizni boyitadigan haqiqiy texnologik loyihalar ishlab chiqasiz.',
    iconKey: 'rocket',
    displayOrder: 4,
    published: true,
  },
];

export function resolveCourseImage(course: Course): string {
  if (course.imageBase64) {
    return course.imageBase64.startsWith('data:')
      ? course.imageBase64
      : `data:image/jpeg;base64,${course.imageBase64}`;
  }
  if (course.imageUrl) return course.imageUrl;
  switch (course.iconKey) {
    case 'code':
      return '/images/img_course_programming.jpg';
    case 'robotics':
      return '/images/img_course_robotics.jpg';
    case 'design':
      return '/images/img_course_design.jpg';
    default:
      return '';
  }
}

export function resolveMediaSrc(mediaUrl?: string, mediaBase64?: string): string {
  if (mediaBase64) {
    return mediaBase64.startsWith('data:')
      ? mediaBase64
      : `data:image/jpeg;base64,${mediaBase64}`;
  }
  return mediaUrl || '';
}
