import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Menu, X, ShieldCheck } from 'lucide-react';

export function Navbar() {
  const [mobileOpen, setMobileOpen] = useState(false);

  const navLinks = [
    { href: '#home', label: 'Bosh sahifa' },
    { href: '#about', label: 'Biz haqimizda' },
    { href: '#courses', label: 'Kurslar' },
    { href: '#gallery', label: 'Galereya' },
    { href: '#advantages', label: 'Afzalliklar' },
    { href: '#contact', label: 'Bog‘lanish' },
  ];

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3.5 sm:px-6 lg:px-8">
        <a href="#home" className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-navy text-white shadow-sm">
            <span className="font-display text-lg font-extrabold text-cyanAccent">C</span>
          </div>
          <div className="leading-tight">
            <div className="font-display text-base font-extrabold tracking-tight text-navy">
              CAMPUS
            </div>
            <div className="text-[11px] font-semibold tracking-widest text-royal">
              IT ACADEMY
            </div>
          </div>
        </a>

        <nav className="hidden items-center gap-7 md:flex">
          {navLinks.map((link) => (
            <a
              key={link.href}
              href={link.href}
              className="text-sm font-medium text-slate-600 transition-colors hover:text-royal"
            >
              {link.label}
            </a>
          ))}
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          <Link
            to="/admin"
            className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 px-3.5 py-2 text-xs font-semibold text-navy transition hover:border-royal hover:text-royal"
          >
            <ShieldCheck className="h-4 w-4 text-royal" />
            Admin
          </Link>
          <a
            href="#contact"
            className="rounded-xl bg-royal px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
          >
            Ro‘yxatdan o‘tish
          </a>
        </div>

        <button
          type="button"
          onClick={() => setMobileOpen(!mobileOpen)}
          className="rounded-xl p-2 text-navy hover:bg-lightBg md:hidden"
          aria-label="Menyu"
        >
          {mobileOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
        </button>
      </div>

      {mobileOpen && (
        <div className="border-t border-slate-100 bg-white px-4 py-4 md:hidden">
          <div className="flex flex-col gap-3">
            {navLinks.map((link) => (
              <a
                key={link.href}
                href={link.href}
                onClick={() => setMobileOpen(false)}
                className="rounded-lg px-3 py-2 text-sm font-medium text-ink hover:bg-lightBg"
              >
                {link.label}
              </a>
            ))}
            <div className="mt-2 flex flex-col gap-2 border-t border-slate-100 pt-3">
              <Link
                to="/admin"
                onClick={() => setMobileOpen(false)}
                className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-navy"
              >
                <ShieldCheck className="h-4 w-4 text-royal" />
                Admin panel
              </Link>
              <a
                href="#contact"
                onClick={() => setMobileOpen(false)}
                className="rounded-xl bg-royal px-4 py-2.5 text-center text-sm font-semibold text-white"
              >
                Ro‘yxatdan o‘tish
              </a>
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
