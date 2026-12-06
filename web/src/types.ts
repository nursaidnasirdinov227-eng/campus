export interface AcademyStat {
  label: string;
  value: number;
}

export interface SiteSettings {
  heroTitle: string;
  heroDescription: string;
  mainSlogan: string;
  secondarySlogan: string;
  aboutTitle: string;
  aboutDescription: string;
  mission: string;
  vision: string;
  learningEnvironment: string;
  academyPhotos: string[];
  stats: AcademyStat[];
  phonePrimary: string;
  phoneSecondary: string;
  telegramAdmin: string;
  telegramChannel: string;
  mapsUrl: string;
  address: string;
  footerDescription: string;
  copyrightText: string;
}

export interface Course {
  id: string;
  title: string;
  shortDescription: string;
  fullDescription: string;
  imageUrl?: string;
  imageBase64?: string;
  priceText?: string;
  durationText?: string;
  scheduleText?: string;
  ageGroupText?: string;
  iconKey: string;
  displayOrder: number;
  published: boolean;
}

export interface GalleryItem {
  id: string;
  title: string;
  description: string;
  category: string;
  mediaType: 'photo' | 'video';
  mediaUrl?: string;
  mediaBase64?: string;
  publishedDateText: string;
  published: boolean;
}

export interface Advantage {
  id: string;
  title: string;
  description: string;
  iconKey: string;
  displayOrder: number;
  published: boolean;
}

export interface ContactMessage {
  id: string;
  fullName: string;
  phone: string;
  courseName: string;
  message: string;
  read: boolean;
  createdAt?: { seconds: number };
}
