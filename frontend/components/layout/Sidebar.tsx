'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { 
  LayoutDashboard, 
  BookCopy, 
  Users, 
  Calendar, 
  BarChart3, 
  Settings, 
  LogOut,
  Bookmark
} from 'lucide-react';
import { useAuth } from '@/contexts/AuthContext';
import { OwlLogo } from '@/components/icons/OwlLogo';

const menuItems = [
  { href: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { href: '/books', label: 'Acervo', icon: BookCopy },
  { href: '/students', label: 'Alunos', icon: Users },
  { href: '/loans', label: 'Empréstimos', icon: Calendar },
  { href: '/reservations', label: 'Reservas', icon: Bookmark },
  { href: '/reports', label: 'Relatórios', icon: BarChart3 },
  { href: '/settings', label: 'Configurações', icon: Settings },
];

export function Sidebar() {
  const pathname = usePathname();
  const { logout } = useAuth();

  return (
    <aside className="fixed left-0 top-0 h-full w-64 bg-white border-r border-gray-100 z-50 flex flex-col">
      {/* Logo */}
      <div className="p-6 border-b border-gray-100">
        <Link href="/dashboard" className="flex items-center gap-3">
          <div className="w-10 h-10 bg-slate-900 rounded-xl flex items-center justify-center text-white">
            <OwlLogo size={28} />
          </div>
          <div>
            <h1 className="font-semibold text-lg text-slate-900 tracking-tight">WISELY</h1>
            <p className="text-xs text-slate-500">Library System</p>
          </div>
        </Link>
      </div>

      {/* Navigation */}
      <nav className="flex-1 p-4 space-y-1 overflow-y-auto">
        {menuItems.map((item) => {
          const Icon = item.icon;
          const isActive = pathname === item.href || pathname.startsWith(`${item.href}/`);

          return (
            <Link
              key={item.href}
              href={item.href}
              className={`flex items-center gap-3 px-4 py-2.5 rounded-lg transition-all duration-200 ${
                isActive
                  ? 'bg-slate-100 text-slate-900 font-medium'
                  : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
              }`}
            >
              <Icon className="w-5 h-5 stroke-[1.5]" />
              <span className="text-sm">{item.label}</span>
            </Link>
          );
        })}
      </nav>

      {/* Logout */}
      <div className="p-4 border-t border-gray-100">
        <button
          onClick={logout}
          className="flex items-center gap-3 px-4 py-2.5 w-full text-slate-600 hover:bg-slate-50 hover:text-slate-900 rounded-lg transition-colors text-sm"
        >
          <LogOut className="w-5 h-5 stroke-[1.5]" />
          <span>Sair</span>
        </button>
      </div>
    </aside>
  );
}
