'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Plus, Search, Users } from 'lucide-react';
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
import { studentsApi } from '@/lib/api';
import type { Student } from '@/types';

const statusConfig = {
  ATIVO: { label: 'Ativo', variant: 'default' as const },
  INATIVO: { label: 'Inativo', variant: 'secondary' as const },
  SUSPENSO: { label: 'Suspenso', variant: 'destructive' as const },
};

export default function StudentsPage() {
  const [search, setSearch] = useState('');

  const { data: students, isLoading } = useQuery({
    queryKey: ['students', search],
    queryFn: async () => {
      const response = await studentsApi.getAll({ search });
      return response.data.content || [];
    },
  });

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Alunos</h1>
          <p className="text-slate-500 mt-1">Gerencie os alunos da biblioteca</p>
        </div>
        <Button>
          <Plus className="w-4 h-4 mr-2" />
          Novo Aluno
        </Button>
      </div>

      <Card>
        <CardHeader>
          <div className="relative max-w-md">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <Input
              placeholder="Buscar por nome, matrícula ou CPF..."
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
                  <TableHead>Curso</TableHead>
                  <TableHead>Email</TableHead>
                  <TableHead>Status</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {students?.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={4} className="text-center py-8 text-slate-500">
                      <Users className="w-12 h-12 mx-auto mb-4 text-slate-300" />
                      Nenhum aluno encontrado
                    </TableCell>
                  </TableRow>
                ) : (
                  students?.map((student: Student) => (
                    <TableRow key={student.matricula}>
                      <TableCell>
                        <div>
                          <p className="font-medium">{student.nome}</p>
                          <p className="text-xs text-slate-500">Matrícula: {student.matricula}</p>
                        </div>
                      </TableCell>
                      <TableCell>{student.curso}</TableCell>
                      <TableCell>{student.email}</TableCell>
                      <TableCell>
                        <Badge variant={statusConfig[student.status]?.variant || 'default'}>
                          {statusConfig[student.status]?.label || student.status}
                        </Badge>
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
