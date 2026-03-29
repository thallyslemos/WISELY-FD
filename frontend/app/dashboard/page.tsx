'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useQuery } from '@tanstack/react-query';
import { BookOpen, Users, Calendar, DollarSign, TrendingUp, AlertCircle } from 'lucide-react';
import { useAuth } from '@/contexts/AuthContext';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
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
        <CardTitle className="text-sm font-medium text-slate-500">{title}</CardTitle>
        <div className="w-10 h-10 bg-slate-100 rounded-lg flex items-center justify-center">
          <Icon className="w-5 h-5 text-slate-600" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-semibold text-slate-900">{value}</div>
        {trend && (
          <p className={`text-xs mt-1 ${trendUp ? 'text-green-600' : 'text-red-600'}`}>
            {trendUp ? '↑' : '↓'} {trend}
          </p>
        )}
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  const { isAuthenticated, isLoading: authLoading } = useAuth();
  const router = useRouter();

  const { data: stats, isLoading: statsLoading } = useQuery<DashboardStats>({
    queryKey: ['dashboardStats'],
    queryFn: async () => {
      const response = await reportsApi.getDashboardStats();
      return response.data;
    },
    enabled: isAuthenticated,
  });

  useEffect(() => {
    if (!authLoading && !isAuthenticated) {
      router.push('/login');
    }
  }, [isAuthenticated, authLoading, router]);

  if (authLoading || !isAuthenticated) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-slate-900" />
      </div>
    );
  }

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Dashboard</h1>
          <p className="text-slate-500 mt-1">Visão geral do sistema</p>
        </div>
        <Button onClick={() => router.push('/loans')}>Registrar Empréstimo</Button>
      </div>

      {statsLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
          {[...Array(4)].map((_, i) => (
            <Skeleton key={i} className="h-32" />
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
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
      )}

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card>
          <CardHeader>
            <CardTitle className="text-base flex items-center gap-2">
              <AlertCircle className="w-5 h-5 text-red-500" />
              Empréstimos Atrasados
            </CardTitle>
          </CardHeader>
          <CardContent>
            {statsLoading ? (
              <Skeleton className="h-48" />
            ) : stats?.emprestimosAtrasadosLista?.length === 0 ? (
              <p className="text-slate-500 text-center py-8">
                Nenhum empréstimo atrasado! 🎉
              </p>
            ) : (
              <ul className="space-y-3">
                {stats?.emprestimosAtrasadosLista?.slice(0, 5).map((loan) => (
                  <li
                    key={loan.id}
                    className="flex items-center justify-between p-3 bg-red-50 rounded-lg"
                  >
                    <div>
                      <p className="font-medium text-slate-900">{loan.alunoNome}</p>
                      <p className="text-sm text-slate-500">{loan.livroTitulo}</p>
                    </div>
                    <span className="text-red-600 font-medium">
                      {loan.diasAtraso} dias
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-base flex items-center gap-2">
              <TrendingUp className="w-5 h-5 text-blue-500" />
              Livros Mais Emprestados
            </CardTitle>
          </CardHeader>
          <CardContent>
            {statsLoading ? (
              <Skeleton className="h-48" />
            ) : stats?.livrosMaisEmprestados?.length === 0 ? (
              <p className="text-slate-500 text-center py-8">
                Sem dados suficientes
              </p>
            ) : (
              <ul className="space-y-3">
                {stats?.livrosMaisEmprestados?.slice(0, 5).map((item, index) => (
                  <li
                    key={item.livro.isbn}
                    className="flex items-center justify-between p-3 bg-slate-50 rounded-lg"
                  >
                    <div className="flex items-center gap-3">
                      <span className={`inline-flex items-center justify-center w-6 h-6 rounded-full text-xs font-medium ${
                        index < 3 ? 'bg-slate-900 text-white' : 'bg-slate-200 text-slate-600'
                      }`}>
                        {index + 1}
                      </span>
                      <div>
                        <p className="font-medium text-slate-900">{item.livro.titulo}</p>
                        <p className="text-sm text-slate-500">{item.livro.autor}</p>
                      </div>
                    </div>
                    <span className="text-slate-600 font-medium">{item.count}x</span>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>
    </MainLayout>
  );
}
