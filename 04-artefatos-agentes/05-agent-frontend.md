# 🤖 AGENTE: Frontend - Next.js + React

## Contexto
Você é um desenvolvedor frontend especialista em React, Next.js e TypeScript. Sua tarefa é implementar a interface do sistema WISELY Library.

## Arquivos de Referência
- Wireframes: `/03-wireframes/01-wireframes-documentacao.md`
- API: Documentação dos controllers

## Tecnologias
- Next.js 14 (App Router)
- React 18
- TypeScript 5.3
- Tailwind CSS 3.4
- shadcn/ui
- TanStack Query (React Query)
- Axios
- React Hook Form + Zod
- Recharts (gráficos)
- Lucide React (ícones)

## Estrutura do Projeto
```
frontend/
├── app/
│   ├── layout.tsx
│   ├── page.tsx (login)
│   ├── dashboard/
│   │   └── page.tsx
│   ├── books/
│   │   ├── page.tsx
│   │   ├── new/
│   │   │   └── page.tsx
│   │   └── [isbn]/
│   │       └── page.tsx
│   ├── students/
│   │   └── page.tsx
│   ├── loans/
│   │   └── page.tsx
│   ├── reservations/
│   │   └── page.tsx
│   ├── reports/
│   │   └── page.tsx
│   └── settings/
│       └── page.tsx
├── components/
│   ├── ui/           (shadcn components)
│   ├── layout/
│   │   ├── Sidebar.tsx
│   │   ├── Header.tsx
│   │   └── MainLayout.tsx
│   ├── forms/
│   │   ├── LoginForm.tsx
│   │   ├── BookForm.tsx
│   │   └── LoanForm.tsx
│   ├── tables/
│   │   ├── DataTable.tsx
│   │   ├── BooksTable.tsx
│   │   └── LoansTable.tsx
│   └── modals/
│       ├── LoanModal.tsx
│       └── ConfirmModal.tsx
├── hooks/
│   ├── useAuth.ts
│   ├── useApi.ts
│   └── useBooks.ts
├── lib/
│   ├── api.ts
│   ├── auth.ts
│   └── utils.ts
├── types/
│   └── index.ts
└── contexts/
    └── AuthContext.tsx
```

## Tarefa

### 1. Configuração Inicial

#### package.json
```json
{
  "name": "wisely-library-frontend",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "dev": "next dev",
    "build": "next build",
    "start": "next start",
    "lint": "next lint"
  },
  "dependencies": {
    "next": "14.1.0",
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "@tanstack/react-query": "^5.24.0",
    "axios": "^1.6.7",
    "react-hook-form": "^7.50.0",
    "@hookform/resolvers": "^3.3.4",
    "zod": "^3.22.4",
    "recharts": "^2.12.0",
    "lucide-react": "^0.330.0",
    "class-variance-authority": "^0.7.0",
    "clsx": "^2.1.0",
    "tailwind-merge": "^2.2.0",
    "date-fns": "^3.3.0"
  },
  "devDependencies": {
    "@types/node": "^20.11.0",
    "@types/react": "^18.2.0",
    "@types/react-dom": "^18.2.0",
    "typescript": "^5.3.0",
    "tailwindcss": "^3.4.0",
    "postcss": "^8.4.0",
    "autoprefixer": "^10.4.0",
    "eslint": "^8.56.0",
    "eslint-config-next": "14.1.0"
  }
}
```

#### tailwind.config.ts
```typescript
import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: ["class"],
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        border: "hsl(var(--border))",
        input: "hsl(var(--input))",
        ring: "hsl(var(--ring))",
        background: "hsl(var(--background))",
        foreground: "hsl(var(--foreground))",
        primary: {
          DEFAULT: "hsl(var(--primary))",
          foreground: "hsl(var(--primary-foreground))",
        },
        secondary: {
          DEFAULT: "hsl(var(--secondary))",
          foreground: "hsl(var(--secondary-foreground))",
        },
        destructive: {
          DEFAULT: "hsl(var(--destructive))",
          foreground: "hsl(var(--destructive-foreground))",
        },
        muted: {
          DEFAULT: "hsl(var(--muted))",
          foreground: "hsl(var(--muted-foreground))",
        },
        accent: {
          DEFAULT: "hsl(var(--accent))",
          foreground: "hsl(var(--accent-foreground))",
        },
        popover: {
          DEFAULT: "hsl(var(--popover))",
          foreground: "hsl(var(--popover-foreground))",
        },
        card: {
          DEFAULT: "hsl(var(--card))",
          foreground: "hsl(var(--card-foreground))",
        },
      },
      borderRadius: {
        lg: "var(--radius)",
        md: "calc(var(--radius) - 2px)",
        sm: "calc(var(--radius) - 4px)",
      },
    },
  },
  plugins: [require("tailwindcss-animate")],
};

export default config;
```

#### app/globals.css
```css
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer base {
  :root {
    --background: 210 40% 98%;
    --foreground: 222.2 84% 4.9%;
    --card: 0 0% 100%;
    --card-foreground: 222.2 84% 4.9%;
    --popover: 0 0% 100%;
    --popover-foreground: 222.2 84% 4.9%;
    --primary: 217 91% 60%;
    --primary-foreground: 210 40% 98%;
    --secondary: 210 40% 96.1%;
    --secondary-foreground: 222.2 47.4% 11.2%;
    --muted: 210 40% 96.1%;
    --muted-foreground: 215.4 16.3% 46.9%;
    --accent: 210 40% 96.1%;
    --accent-foreground: 222.2 47.4% 11.2%;
    --destructive: 0 84.2% 60.2%;
    --destructive-foreground: 210 40% 98%;
    --border: 214.3 31.8% 91.4%;
    --input: 214.3 31.8% 91.4%;
    --ring: 217 91% 60%;
    --radius: 0.5rem;
  }
}

@layer base {
  * {
    @apply border-border;
  }
  body {
    @apply bg-background text-foreground;
  }
}
```

### 2. Tipos TypeScript

#### types/index.ts
```typescript
// Enums
export type UserRole = 'ADMIN' | 'LIBRARIAN' | 'STUDENT';
export type LoanStatus = 'ATIVO' | 'DEVOLVIDO' | 'ATRASADO' | 'RENOVADO';
export type FineStatus = 'PENDENTE' | 'PAGO' | 'PERDOADO';
export type ReservationStatus = 'ATIVA' | 'ATENDIDA' | 'CANCELADA' | 'EXPIRADA';
export type CopyStatus = 'DISPONIVEL' | 'EMPRESTADO' | 'RESERVADO' | 'MANUTENCAO' | 'PERDIDO';
export type StudentStatus = 'ATIVO' | 'INATIVO' | 'SUSPENSO';

// User
export interface User {
  id: string;
  username: string;
  email: string;
  active: boolean;
  emailVerified: boolean;
  lastLogin?: string;
  createdAt: string;
  roles: UserRole[];
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  email: string;
  roles: UserRole[];
}

// Student
export interface Student {
  matricula: string;
  nome: string;
  cpf: string;
  email: string;
  telefone?: string;
  dataNascimento?: string;
  endereco?: string;
  curso?: string;
  status: StudentStatus;
  createdAt: string;
}

// Book
export interface Book {
  isbn: string;
  titulo: string;
  subtitulo?: string;
  autor: string;
  coAutores?: string;
  editora?: string;
  anoPublicacao?: number;
  edicao?: string;
  genero?: string;
  idioma: string;
  totalExemplares: number;
  exemplaresDisponiveis: number;
  sinopse?: string;
  palavrasChave?: string;
  capaUrl?: string;
  localizacao?: string;
  categoria?: Category;
  createdAt: string;
}

export interface Category {
  id: string;
  nome: string;
  descricao?: string;
  cor: string;
}

// BookCopy
export interface BookCopy {
  id: string;
  livroIsbn: string;
  codigoBarras: string;
  status: CopyStatus;
  aquisicaoData?: string;
  aquisicaoTipo?: string;
  condicao: string;
}

// Loan
export interface Loan {
  id: string;
  alunoMatricula: string;
  alunoNome: string;
  livroIsbn: string;
  livroTitulo: string;
  copyId: string;
  codigoBarras: string;
  dataEmprestimo: string;
  dataDevolucaoPrevista: string;
  dataDevolucaoEfetiva?: string;
  status: LoanStatus;
  valorMulta: number;
  statusMulta?: FineStatus;
  renovacoes: number;
  observacoes?: string;
}

export interface LoanRequest {
  alunoMatricula: string;
  livroIsbn: string;
  copyId?: string;
  reservaId?: string;
  bibliotecarioId: string;
}

// Reservation
export interface Reservation {
  id: string;
  alunoMatricula: string;
  alunoNome: string;
  livroIsbn: string;
  livroTitulo: string;
  posicaoFila: number;
  status: ReservationStatus;
  dataReserva: string;
  dataExpiracao: string;
  notificadoEm?: string;
}

// Dashboard
export interface DashboardStats {
  totalLivros: number;
  totalAlunos: number;
  emprestimosAtivos: number;
  multasPendentes: number;
  emprestimosAtrasados: Loan[];
  livrosMaisEmprestados: { livro: Book; count: number }[];
  atividadeRecente: Activity[];
}

export interface Activity {
  id: string;
  tipo: 'EMPRESTIMO' | 'DEVOLUCAO' | 'RESERVA' | 'CADASTRO';
  descricao: string;
  data: string;
}

// Pagination
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
```

### 3. API Client

#### lib/api.ts
```typescript
import axios, { AxiosInstance, AxiosError } from 'axios';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

export const api: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor - handle errors
api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    if (error.response?.status === 401) {
      // Token expired, try to refresh
      const refreshToken = localStorage.getItem('refreshToken');
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh`, {
            refreshToken,
          });
          localStorage.setItem('accessToken', response.data.accessToken);
          
          // Retry original request
          if (error.config) {
            error.config.headers.Authorization = `Bearer ${response.data.accessToken}`;
            return axios(error.config);
          }
        } catch {
          // Refresh failed, logout
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
          window.location.href = '/login';
        }
      }
    }
    return Promise.reject(error);
  }
);

// API endpoints
export const authApi = {
  login: (data: { username: string; password: string }) =>
    api.post('/auth/login', data),
  refresh: (refreshToken: string) =>
    api.post('/auth/refresh', { refreshToken }),
  logout: () => api.post('/auth/logout'),
};

export const booksApi = {
  getAll: (params?: { search?: string; categoryId?: string; disponivel?: boolean; page?: number; size?: number }) =>
    api.get('/books', { params }),
  getByIsbn: (isbn: string) => api.get(`/books/${isbn}`),
  create: (data: unknown) => api.post('/books', data),
  update: (isbn: string, data: unknown) => api.put(`/books/${isbn}`, data),
  delete: (isbn: string) => api.delete(`/books/${isbn}`),
};

export const loansApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    api.get('/loans', { params }),
  getByStudent: (matricula: string, params?: { page?: number; size?: number }) =>
    api.get(`/loans/student/${matricula}`, { params }),
  getOverdue: (params?: { page?: number; size?: number }) =>
    api.get('/loans/overdue', { params }),
  create: (data: unknown) => api.post('/loans', data),
  return: (id: string, data?: unknown) => api.post(`/loans/${id}/return`, data),
  renew: (id: string) => api.post(`/loans/${id}/renew`),
  calculateFine: (id: string) => api.get(`/loans/${id}/fine`),
};

export const studentsApi = {
  getAll: (params?: { search?: string; status?: string; page?: number; size?: number }) =>
    api.get('/students', { params }),
  getByMatricula: (matricula: string) => api.get(`/students/${matricula}`),
  create: (data: unknown) => api.post('/students', data),
  update: (matricula: string, data: unknown) => api.put(`/students/${matricula}`, data),
  delete: (matricula: string) => api.delete(`/students/${matricula}`),
};

export const reportsApi = {
  getDashboardStats: () => api.get('/reports/dashboard'),
  getLoansReport: (startDate: string, endDate: string) =>
    api.get('/reports/loans', { params: { startDate, endDate } }),
  getMostLoanedBooks: (limit?: number) =>
    api.get('/reports/books/most-loaned', { params: { limit } }),
};
```

### 4. Auth Context

#### contexts/AuthContext.tsx
```typescript
'use client';

import React, { createContext, useContext, useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { authApi } from '@/lib/api';
import type { AuthResponse, User, UserRole } from '@/types';

interface AuthContextType {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasRole: (role: UserRole) => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const router = useRouter();

  useEffect(() => {
    // Check for stored auth on mount
    const token = localStorage.getItem('accessToken');
    const storedUser = localStorage.getItem('user');
    
    if (token && storedUser) {
      setUser(JSON.parse(storedUser));
    }
    setIsLoading(false);
  }, []);

  const login = async (username: string, password: string) => {
    try {
      const response = await authApi.login({ username, password });
      const data: AuthResponse = response.data;

      localStorage.setItem('accessToken', data.accessToken);
      localStorage.setItem('refreshToken', data.refreshToken);
      
      const userData: User = {
        id: '', // Will be populated from token or separate call
        username: data.username,
        email: data.email,
        active: true,
        emailVerified: true,
        roles: data.roles,
        createdAt: new Date().toISOString(),
      };
      
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      
      router.push('/dashboard');
    } catch (error) {
      throw error;
    }
  };

  const logout = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    setUser(null);
    router.push('/login');
  };

  const hasRole = (role: UserRole) => {
    return user?.roles.includes(role) ?? false;
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        isLoading,
        login,
        logout,
        hasRole,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
```

### 5. Página de Login

#### app/page.tsx
```typescript
'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { BookOpen, Loader2 } from 'lucide-react';
import { useAuth } from '@/contexts/AuthContext';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Alert, AlertDescription } from '@/components/ui/alert';

const loginSchema = z.object({
  username: z.string().min(3, 'Usuário deve ter pelo menos 3 caracteres'),
  password: z.string().min(6, 'Senha deve ter pelo menos 6 caracteres'),
  rememberMe: z.boolean().optional(),
});

type LoginFormData = z.infer<typeof loginSchema>;

export default function LoginPage() {
  const { login } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (data: LoginFormData) => {
    setIsLoading(true);
    setError(null);
    
    try {
      await login(data.username, data.password);
    } catch {
      setError('Credenciais inválidas. Verifique seu usuário e senha.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 to-indigo-100 p-4">
      <div className="w-full max-w-md">
        {/* Logo */}
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-16 h-16 bg-blue-600 rounded-xl mb-4">
            <BookOpen className="w-8 h-8 text-white" />
          </div>
          <h1 className="text-2xl font-bold text-gray-900">WISELY</h1>
          <p className="text-gray-600">Sistema de Gerenciamento de Biblioteca</p>
        </div>

        {/* Login Form */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          {error && (
            <Alert variant="destructive" className="mb-4">
              <AlertDescription>{error}</AlertDescription>
            </Alert>
          )}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="space-y-2">
              <Label htmlFor="username">Usuário</Label>
              <Input
                id="username"
                type="text"
                placeholder="Digite seu usuário"
                {...register('username')}
              />
              {errors.username && (
                <p className="text-sm text-red-500">{errors.username.message}</p>
              )}
            </div>

            <div className="space-y-2">
              <Label htmlFor="password">Senha</Label>
              <Input
                id="password"
                type="password"
                placeholder="Digite sua senha"
                {...register('password')}
              />
              {errors.password && (
                <p className="text-sm text-red-500">{errors.password.message}</p>
              )}
            </div>

            <div className="flex items-center space-x-2">
              <Checkbox id="rememberMe" {...register('rememberMe')} />
              <Label htmlFor="rememberMe" className="text-sm font-normal">
                Lembrar-me
              </Label>
            </div>

            <Button type="submit" className="w-full" disabled={isLoading}>
              {isLoading ? (
                <>
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                  Entrando...
                </>
              ) : (
                'Entrar'
              )}
            </Button>
          </form>

          <div className="mt-4 text-center">
            <a href="#" className="text-sm text-blue-600 hover:underline">
              Esqueci minha senha
            </a>
          </div>
        </div>

        <p className="text-center text-sm text-gray-500 mt-8">
          © 2026 WISELY - Frameworks de Desenvolvimento
        </p>
      </div>
    </div>
  );
}
```

### 6. Layout Principal

#### app/layout.tsx
```typescript
import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import './globals.css';
import { AuthProvider } from '@/contexts/AuthContext';
import { QueryProvider } from '@/providers/QueryProvider';

const inter = Inter({ subsets: ['latin'] });

export const metadata: Metadata = {
  title: 'WISELY - Sistema de Biblioteca',
  description: 'Sistema de Gerenciamento de Biblioteca',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="pt-BR">
      <body className={inter.className}>
        <QueryProvider>
          <AuthProvider>{children}</AuthProvider>
        </QueryProvider>
      </body>
    </html>
  );
}
```

#### components/layout/MainLayout.tsx
```typescript
'use client';

import { Sidebar } from './Sidebar';
import { Header } from './Header';

interface MainLayoutProps {
  children: React.ReactNode;
}

export function MainLayout({ children }: MainLayoutProps) {
  return (
    <div className="min-h-screen bg-gray-50">
      <Sidebar />
      <div className="ml-64">
        <Header />
        <main className="p-6">{children}</main>
      </div>
    </div>
  );
}
```

#### components/layout/Sidebar.tsx
```typescript
'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { BookOpen, Users, BookCopy, Calendar, BarChart3, Settings, LogOut } from 'lucide-react';
import { useAuth } from '@/contexts/AuthContext';

const menuItems = [
  { href: '/dashboard', label: 'Dashboard', icon: BarChart3 },
  { href: '/books', label: 'Acervo', icon: BookCopy },
  { href: '/students', label: 'Alunos', icon: Users },
  { href: '/loans', label: 'Empréstimos', icon: Calendar },
  { href: '/reports', label: 'Relatórios', icon: BarChart3 },
  { href: '/settings', label: 'Configurações', icon: Settings },
];

export function Sidebar() {
  const pathname = usePathname();
  const { logout } = useAuth();

  return (
    <aside className="fixed left-0 top-0 h-full w-64 bg-white border-r border-gray-200 z-50">
      {/* Logo */}
      <div className="p-6 border-b border-gray-200">
        <Link href="/dashboard" className="flex items-center gap-3">
          <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
            <BookOpen className="w-5 h-5 text-white" />
          </div>
          <div>
            <h1 className="font-bold text-lg text-gray-900">WISELY</h1>
            <p className="text-xs text-gray-500">Library System</p>
          </div>
        </Link>
      </div>

      {/* Navigation */}
      <nav className="p-4 space-y-1">
        {menuItems.map((item) => {
          const Icon = item.icon;
          const isActive = pathname === item.href || pathname.startsWith(`${item.href}/`);

          return (
            <Link
              key={item.href}
              href={item.href}
              className={`flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                isActive
                  ? 'bg-blue-50 text-blue-600'
                  : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
              }`}
            >
              <Icon className="w-5 h-5" />
              <span className="font-medium">{item.label}</span>
            </Link>
          );
        })}
      </nav>

      {/* Logout */}
      <div className="absolute bottom-0 left-0 right-0 p-4 border-t border-gray-200">
        <button
          onClick={logout}
          className="flex items-center gap-3 px-4 py-3 w-full text-gray-600 hover:bg-gray-50 hover:text-gray-900 rounded-lg transition-colors"
        >
          <LogOut className="w-5 h-5" />
          <span className="font-medium">Sair</span>
        </button>
      </div>
    </aside>
  );
}
```

### 7. Dashboard

#### app/dashboard/page.tsx
```typescript
'use client';

import { useQuery } from '@tanstack/react-query';
import { BookOpen, Users, Calendar, DollarSign, TrendingUp, AlertCircle } from 'lucide-react';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { reportsApi } from '@/lib/api';
import type { DashboardStats } from '@/types';

function StatCard({
  title,
  value,
  icon: Icon,
  trend,
  trendUp,
}: {
  title: string;
  value: string | number;
  icon: React.ElementType;
  trend?: string;
  trendUp?: boolean;
}) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-gray-500">{title}</CardTitle>
        <div className="w-8 h-8 bg-blue-50 rounded-lg flex items-center justify-center">
          <Icon className="w-4 h-4 text-blue-600" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {trend && (
          <p className={`text-xs ${trendUp ? 'text-green-600' : 'text-red-600'}`}>
            {trendUp ? '↑' : '↓'} {trend}
          </p>
        )}
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  const { data: stats, isLoading } = useQuery<DashboardStats>({
    queryKey: ['dashboardStats'],
    queryFn: async () => {
      const response = await reportsApi.getDashboardStats();
      return response.data;
    },
  });

  if (isLoading) {
    return (
      <MainLayout>
        <div className="flex items-center justify-center h-64">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600" />
        </div>
      </MainLayout>
    );
  }

  return (
    <MainLayout>
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
          <p className="text-gray-500">Visão geral do sistema</p>
        </div>
        <Button>Registrar Empréstimo</Button>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <StatCard
          title="Total de Livros"
          value={stats?.totalLivros || 0}
          icon={BookOpen}
          trend="12% este mês"
          trendUp
        />
        <StatCard
          title="Alunos Ativos"
          value={stats?.totalAlunos || 0}
          icon={Users}
          trend="5% este mês"
          trendUp
        />
        <StatCard
          title="Empréstimos Ativos"
          value={stats?.emprestimosAtivos || 0}
          icon={Calendar}
        />
        <StatCard
          title="Multas Pendentes"
          value={`R$ ${stats?.multasPendentes?.toFixed(2) || '0,00'}`}
          icon={DollarSign}
          trend="8% este mês"
          trendUp={false}
        />
      </div>

      {/* Content Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Overdue Loans */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <AlertCircle className="w-5 h-5 text-red-500" />
              Empréstimos Atrasados
            </CardTitle>
          </CardHeader>
          <CardContent>
            {stats?.emprestimosAtrasados && stats.emprestimosAtrasados.length > 0 ? (
              <ul className="space-y-3">
                {stats.emprestimosAtrasados.slice(0, 5).map((loan) => (
                  <li
                    key={loan.id}
                    className="flex items-center justify-between p-3 bg-red-50 rounded-lg"
                  >
                    <div>
                      <p className="font-medium">{loan.alunoNome}</p>
                      <p className="text-sm text-gray-500">{loan.livroTitulo}</p>
                    </div>
                    <span className="text-red-600 font-medium">
                      {loan.diasAtraso} dias
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="text-gray-500 text-center py-8">
                Nenhum empréstimo atrasado! 🎉
              </p>
            )}
          </CardContent>
        </Card>

        {/* Most Loaned Books */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <TrendingUp className="w-5 h-5 text-green-500" />
              Livros Mais Emprestados
            </CardTitle>
          </CardHeader>
          <CardContent>
            {stats?.livrosMaisEmprestados && stats.livrosMaisEmprestados.length > 0 ? (
              <ul className="space-y-3">
                {stats.livrosMaisEmprestados.slice(0, 5).map((item, index) => (
                  <li
                    key={item.livro.isbn}
                    className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg"
                  >
                    <span className="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-sm font-medium">
                      {index + 1}
                    </span>
                    <div className="flex-1">
                      <p className="font-medium">{item.livro.titulo}</p>
                      <p className="text-sm text-gray-500">{item.livro.autor}</p>
                    </div>
                    <span className="text-blue-600 font-medium">{item.count}x</span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="text-gray-500 text-center py-8">
                Nenhum dado disponível
              </p>
            )}
          </CardContent>
        </Card>
      </div>
    </MainLayout>
  );
}
```

## Checklist de Validação

- [ ] Projeto Next.js configurado com App Router
- [ ] TypeScript configurado com tipos strict
- [ ] Tailwind CSS configurado com tema customizado
- [ ] shadcn/ui instalado e componentes criados
- [ ] TanStack Query configurado para cache
- [ ] AuthContext gerencia estado de autenticação
- [ ] API client com interceptors para token
- [ ] Páginas protegidas com middleware
- [ ] Formulários com React Hook Form + Zod
- [ ] Tabelas com paginação e filtros
- [ ] Responsivo (mobile-first)

## 🎯 PROMPT PARA AGENTE

```
Implemente o frontend do sistema WISELY Library usando Next.js 14.

REGRAS:
1. Use App Router do Next.js
2. TypeScript com tipos strict
3. Tailwind CSS para estilização
4. shadcn/ui para componentes base
5. TanStack Query para cache de dados
6. React Hook Form + Zod para formulários
7. Axios para requisições HTTP
8. Context API para estado global

ESTRUTURA:
- app/ - páginas (login, dashboard, books, students, loans, etc.)
- components/ui/ - componentes shadcn
- components/layout/ - Sidebar, Header, MainLayout
- components/forms/ - formulários reutilizáveis
- components/tables/ - tabelas com DataTable
- hooks/ - custom hooks (useAuth, useApi)
- lib/ - api client, utilidades
- types/ - tipos TypeScript
- contexts/ - AuthContext

PÁGINAS A IMPLEMENTAR:
1. Login (/)
2. Dashboard (/dashboard)
3. Acervo (/books) - listagem, cadastro, edição
4. Alunos (/students)
5. Empréstimos (/loans)
6. Relatórios (/reports)

Forneça:
- package.json completo
- Configurações (tailwind, tsconfig)
- Tipos TypeScript
- API client com Axios
- AuthContext
- Componentes de layout
- Páginas principais
```
