'use client';

import { Bell, User } from 'lucide-react';
import { useAuth } from '@/contexts/AuthContext';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Button } from '@/components/ui/button';

export function Header() {
  const { user } = useAuth();

  const getInitials = (name: string) => {
    return name
      .split(' ')
      .map((n) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  };

  return (
    <header className="h-16 bg-white border-b border-gray-100 flex items-center justify-between px-6">
      <div>
        <h2 className="text-lg font-medium text-slate-900">
          {new Date().toLocaleDateString('pt-BR', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric',
          })}
        </h2>
      </div>

      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" className="relative text-slate-600 hover:text-slate-900">
          <Bell className="w-5 h-5 stroke-[1.5]" />
          <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full" />
        </Button>

        <div className="flex items-center gap-3 pl-4 border-l border-gray-200">
          <div className="text-right hidden sm:block">
            <p className="text-sm font-medium text-slate-900">
              {user?.username || 'Usuário'}
            </p>
            <p className="text-xs text-slate-500 capitalize">
              {user?.roles?.[0]?.toLowerCase() || 'Usuário'}
            </p>
          </div>
          <Avatar className="h-9 w-9 border border-gray-200">
            <AvatarFallback className="bg-slate-100 text-slate-700 text-sm font-medium">
              {user?.username ? getInitials(user.username) : <User className="w-4 h-4" />}
            </AvatarFallback>
          </Avatar>
        </div>
      </div>
    </header>
  );
}
