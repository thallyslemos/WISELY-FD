'use client';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, Calendar, RefreshCw, RotateCcw } from 'lucide-react';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { loansApi } from '@/lib/api';
import type { Loan } from '@/types';

const statusConfig = {
  ATIVO: { label: 'Ativo', variant: 'default' as const, color: 'bg-blue-100 text-blue-800' },
  DEVOLVIDO: { label: 'Devolvido', variant: 'secondary' as const, color: 'bg-green-100 text-green-800' },
  ATRASADO: { label: 'Atrasado', variant: 'destructive' as const, color: 'bg-red-100 text-red-800' },
  RENOVADO: { label: 'Renovado', variant: 'outline' as const, color: 'bg-amber-100 text-amber-800' },
};

export default function LoansPage() {
  const [search, setSearch] = useState('');
  const queryClient = useQueryClient();

  const { data: loans, isLoading } = useQuery({
    queryKey: ['loans'],
    queryFn: async () => {
      const response = await loansApi.getAll();
      return response.data.content || [];
    },
  });

  const returnMutation = useMutation({
    mutationFn: (id: string) => loansApi.return(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['loans'] });
    },
  });

  const renewMutation = useMutation({
    mutationFn: (id: string) => loansApi.renew(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['loans'] });
    },
  });

  const filteredLoans = loans?.filter((loan: Loan) =>
    loan.alunoNome?.toLowerCase().includes(search.toLowerCase()) ||
    loan.livroTitulo?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Empréstimos</h1>
          <p className="text-slate-500 mt-1">Gerencie os empréstimos de livros</p>
        </div>
        <Button>
          <Plus className="w-4 h-4 mr-2" />
          Novo Empréstimo
        </Button>
      </div>

      <Card>
        <CardHeader>
          <div className="relative max-w-md">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <Input
              placeholder="Buscar por aluno ou livro..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="pl-10"
            />
          </div>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <div className="space-y-2">
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
            </div>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Aluno</TableHead>
                  <TableHead>Livro</TableHead>
                  <TableHead>Data Empréstimo</TableHead>
                  <TableHead>Devolução Prevista</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Multa</TableHead>
                  <TableHead className="text-right">Ações</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {filteredLoans?.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} className="text-center py-8 text-slate-500">
                      <Calendar className="w-12 h-12 mx-auto mb-4 text-slate-300" />
                      Nenhum empréstimo encontrado
                    </TableCell>
                  </TableRow>
                ) : (
                  filteredLoans?.map((loan: Loan) => (
                    <TableRow key={loan.id}>
                      <TableCell className="font-medium">{loan.alunoNome}</TableCell>
                      <TableCell>{loan.livroTitulo}</TableCell>
                      <TableCell>
                        {new Date(loan.dataEmprestimo).toLocaleDateString('pt-BR')}
                      </TableCell>
                      <TableCell>
                        {new Date(loan.dataDevolucaoPrevista).toLocaleDateString('pt-BR')}
                      </TableCell>
                      <TableCell>
                        <Badge className={statusConfig[loan.status]?.color}>
                          {statusConfig[loan.status]?.label || loan.status}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        {loan.valorMulta > 0 ? (
                          <span className="text-red-600 font-medium">
                            R$ {loan.valorMulta.toFixed(2)}
                          </span>
                        ) : (
                          <span className="text-slate-400">-</span>
                        )}
                      </TableCell>
                      <TableCell className="text-right">
                        {loan.status === 'ATIVO' || loan.status === 'ATRASADO' ? (
                          <div className="flex justify-end gap-2">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => renewMutation.mutate(loan.id)}
                              disabled={renewMutation.isPending}
                            >
                              <RefreshCw className="w-4 h-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => returnMutation.mutate(loan.id)}
                              disabled={returnMutation.isPending}
                            >
                              <RotateCcw className="w-4 h-4" />
                            </Button>
                          </div>
                        ) : null}
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </MainLayout>
  );
}
