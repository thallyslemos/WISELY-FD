'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { BarChart3, TrendingUp, BookOpen, Users, DollarSign, Calendar } from 'lucide-react';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { reportsApi } from '@/lib/api';
import type { DashboardStats } from '@/types';

const periods = [
  { value: '7', label: '7 dias' },
  { value: '30', label: '30 dias' },
  { value: '90', label: '3 meses' },
  { value: '365', label: '1 ano' },
];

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
      <CardContent className="p-6">
        <div className="flex items-start justify-between">
          <div>
            <p className="text-sm text-slate-500">{title}</p>
            <p className="text-2xl font-semibold text-slate-900 mt-1">{value}</p>
            {trend && (
              <p className={`text-xs mt-1 ${trendUp ? 'text-green-600' : 'text-red-600'}`}>
                {trendUp ? '↑' : '↓'} {trend}
              </p>
            )}
          </div>
          <div className="w-10 h-10 bg-slate-100 rounded-lg flex items-center justify-center">
            <Icon className="w-5 h-5 text-slate-600" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function ReportsPage() {
  const [period, setPeriod] = useState('30');

  const { data: stats, isLoading } = useQuery<DashboardStats>({
    queryKey: ['dashboardStats'],
    queryFn: async () => {
      const response = await reportsApi.getDashboardStats();
      return response.data;
    },
  });

  return (
    <MainLayout>
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Relatórios</h1>
          <p className="text-slate-500 mt-1">Análise e estatísticas do sistema</p>
        </div>
        <div className="flex gap-2">
          {periods.map((p) => (
            <Button
              key={p.value}
              variant={period === p.value ? 'default' : 'outline'}
              size="sm"
              onClick={() => setPeriod(p.value)}
            >
              {p.label}
            </Button>
          ))}
        </div>
      </div>

      <Tabs defaultValue="overview" className="space-y-6">
        <TabsList>
          <TabsTrigger value="overview">Visão Geral</TabsTrigger>
          <TabsTrigger value="loans">Empréstimos</TabsTrigger>
          <TabsTrigger value="books">Livros</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-6">
          {/* Stats Grid */}
          {isLoading ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              {[...Array(4)].map((_, i) => (
                <Skeleton key={i} className="h-32" />
              ))}
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              <StatCard
                title="Total de Livros"
                value={stats?.totalLivros || 0}
                icon={BookOpen}
                trend="12% vs período anterior"
                trendUp
              />
              <StatCard
                title="Alunos Ativos"
                value={stats?.totalAlunos || 0}
                icon={Users}
                trend="5% vs período anterior"
                trendUp
              />
              <StatCard
                title="Empréstimos Ativos"
                value={stats?.emprestimosAtivos || 0}
                icon={TrendingUp}
              />
              <StatCard
                title="Multas Pendentes"
                value={`R$ ${stats?.multasPendentes?.toFixed(2) || '0,00'}`}
                icon={DollarSign}
                trend="8% vs período anterior"
                trendUp={false}
              />
            </div>
          )}

          {/* Recent Activity */}
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Atividade Recente</CardTitle>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <Skeleton className="h-48" />
              ) : (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Tipo</TableHead>
                      <TableHead>Descrição</TableHead>
                      <TableHead>Data</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {stats?.atividadeRecente?.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={3} className="text-center py-8 text-slate-500">
                          Nenhuma atividade recente
                        </TableCell>
                      </TableRow>
                    ) : (
                      stats?.atividadeRecente?.map((activity) => (
                        <TableRow key={activity.id}>
                          <TableCell>
                            <span className="inline-flex items-center gap-2">
                              {activity.tipo === 'EMPRESTIMO' && <TrendingUp className="w-4 h-4 text-blue-500" />}
                              {activity.tipo === 'DEVOLUCAO' && <Calendar className="w-4 h-4 text-green-500" />}
                              {activity.tipo === 'RESERVA' && <BookOpen className="w-4 h-4 text-purple-500" />}
                              {activity.tipo === 'CADASTRO' && <Users className="w-4 h-4 text-orange-500" />}
                              <span className="text-sm font-medium">
                                {activity.tipo === 'EMPRESTIMO' && 'Empréstimo'}
                                {activity.tipo === 'DEVOLUCAO' && 'Devolução'}
                                {activity.tipo === 'RESERVA' && 'Reserva'}
                                {activity.tipo === 'CADASTRO' && 'Cadastro'}
                              </span>
                            </span>
                          </TableCell>
                          <TableCell>{activity.descricao}</TableCell>
                          <TableCell>
                            {new Date(activity.data).toLocaleDateString('pt-BR', {
                              day: '2-digit',
                              month: 'short',
                              hour: '2-digit',
                              minute: '2-digit',
                            })}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="loans" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Empréstimos Atrasados</CardTitle>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <Skeleton className="h-48" />
              ) : stats?.emprestimosAtrasadosLista?.length === 0 ? (
                <div className="text-center py-12 text-slate-500">
                  <Calendar className="w-12 h-12 mx-auto mb-4 text-slate-300" />
                  <p>Nenhum empréstimo atrasado! 🎉</p>
                </div>
              ) : (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Aluno</TableHead>
                      <TableHead>Livro</TableHead>
                      <TableHead>Dias Atraso</TableHead>
                      <TableHead>Multa</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {stats?.emprestimosAtrasadosLista?.map((loan) => (
                      <TableRow key={loan.id}>
                        <TableCell className="font-medium">{loan.alunoNome}</TableCell>
                        <TableCell>{loan.livroTitulo}</TableCell>
                        <TableCell>
                          <span className="text-red-600 font-medium">{loan.diasAtraso} dias</span>
                        </TableCell>
                        <TableCell>R$ {loan.valorMulta?.toFixed(2)}</TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="books" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Livros Mais Emprestados</CardTitle>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <Skeleton className="h-48" />
              ) : stats?.livrosMaisEmprestados?.length === 0 ? (
                <div className="text-center py-12 text-slate-500">
                  <BookOpen className="w-12 h-12 mx-auto mb-4 text-slate-300" />
                  <p>Sem dados suficientes</p>
                </div>
              ) : (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Posição</TableHead>
                      <TableHead>Livro</TableHead>
                      <TableHead>Autor</TableHead>
                      <TableHead className="text-right">Emprestimos</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {stats?.livrosMaisEmprestados?.map((item, index) => (
                      <TableRow key={item.livro.isbn}>
                        <TableCell>
                          <span className={`inline-flex items-center justify-center w-6 h-6 rounded-full text-xs font-medium ${
                            index < 3 ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600'
                          }`}>
                            {index + 1}
                          </span>
                        </TableCell>
                        <TableCell className="font-medium">{item.livro.titulo}</TableCell>
                        <TableCell>{item.livro.autor}</TableCell>
                        <TableCell className="text-right">{item.count}</TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </MainLayout>
  );
}
