import { Phone, Send, MapPin } from 'lucide-react';
import { Course, SiteSettings } from '../types';

interface FooterProps {
  settings: SiteSettings;
  courses: Course[];
}

export function Footer({ settings, courses }: FooterProps) {
  const tgAdmin = settings.telegramAdmin.replace(/^@/, '');
  const tgChannel = settings.telegramChannel.replace(/^@/, '');

  return (
    <footer className="bg-navy text-white">
      <div className="mx-auto max-w-7xl px-4 py-14 sm:px-6 lg:px-8">
        <div className="grid gap-10 md:grid-cols-2 lg:grid-cols-4">
          <div className="space-y-4">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-white/10">
                <span className="font-display text-lg font-extrabold text-cyanAccent">C</span>
              </div>
              <div>
                <div className="font-display text-base font-extrabold">CAMPUS</div>
                <div className="text-[11px] font-semibold tracking-widest text-cyanAccent">
                  IT ACADEMY
                </div>
              </div>
            </div>
            <p className="text-sm leading-relaxed text-slate-300">{settings.footerDescription}</p>
          </div>

          <div>
            <h4 className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-cyanAccent">
              Sahifalar
            </h4>
            <ul className="space-y-2.5 text-sm text-slate-300">
              <li><a href="#home" className="hover:text-white">Bosh sahifa</a></li>
              <li><a href="#about" className="hover:text-white">Biz haqimizda</a></li>
              <li><a href="#courses" className="hover:text-white">Kurslarimiz</a></li>
              <li><a href="#gallery" className="hover:text-white">Dars lavhalari</a></li>
              <li><a href="#contact" className="hover:text-white">Biz bilan bog‘laning</a></li>
            </ul>
          </div>

          <div>
            <h4 className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-cyanAccent">
              Yo‘nalishlar
            </h4>
            <ul className="space-y-2.5 text-sm text-slate-300">
              {courses.map((course) => (
                <li key={course.id}>
                  <a href="#courses" className="hover:text-white">{course.title}</a>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h4 className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-cyanAccent">
              Aloqa
            </h4>
            <ul className="space-y-3 text-sm text-slate-300">
              <li>
                <a
                  href={`tel:${settings.phonePrimary.replace(/\s+/g, '')}`}
                  className="inline-flex items-center gap-2 hover:text-white"
                >
                  <Phone className="h-4 w-4 text-cyanAccent" />
                  {settings.phonePrimary}
                </a>
              </li>
              <li>
                <a
                  href={`tel:${settings.phoneSecondary.replace(/\s+/g, '')}`}
                  className="inline-flex items-center gap-2 hover:text-white"
                >
                  <Phone className="h-4 w-4 text-cyanAccent" />
                  {settings.phoneSecondary}
                </a>
              </li>
              <li>
                <a
                  href={`https://t.me/${tgAdmin}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 hover:text-white"
                >
                  <Send className="h-4 w-4 text-cyanAccent" />
                  Admin: {settings.telegramAdmin}
                </a>
              </li>
              <li>
                <a
                  href={`https://t.me/${tgChannel}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 hover:text-white"
                >
                  <Send className="h-4 w-4 text-cyanAccent" />
                  Kanal: {settings.telegramChannel}
                </a>
              </li>
              <li>
                <a
                  href={settings.mapsUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 hover:text-white"
                >
                  <MapPin className="h-4 w-4 text-cyanAccent" />
                  Google Maps manzili
                </a>
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-12 border-t border-white/10 pt-6 text-center text-xs text-slate-400">
          {settings.copyrightText}
        </div>
      </div>
    </footer>
  );
}
