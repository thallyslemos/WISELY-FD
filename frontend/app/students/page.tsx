'use client';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Plus, Search, Users, Loader2 } from 'lucide-react';
import { toast } from 'sonner';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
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

const studentSchema = z.object({
  matricula: z.string().min(1, 'Matrícula obrigatória').max(20),
  nome: z.string().min(1, 'Nome obrigatório').max(150),
  cpf: z.string().min(11, 'CPF inválido').max(14),
  email: z.string().email('Email inválido'),
  telefone: z.string().max(15).optional(),
  curso: z.string().max(100).optional(),
  endereco: z.string().optional(),
  dataNascimento: z.string().optional(),
  status: z.enum(['ATIVO', 'INATIVO', 'SUSPENSO']),
});

type StudentFormData = z.infer<typeof studentSchema>;

const statusConfig = {
  ATIVO: { label: 'Ativo', variant: 'default' as const },
  INATIVO: { label: 'Inativo', variant: 'secondary' as const },
  SUSPENSO: { label: 'Suspenso', variant: 'destructive' as const },
};

const selectClass =
  'flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2';

export default function StudentsPage() {
  const [search, setSearch] = useState('');
  const [createOpen, setCreateOpen] = useState(false);
  const queryClient = useQueryClient();

  const { data: students, isLoading } = useQuery({
    queryKey: ['students', search],
    queryFn: async () => {
      const response = await studentsApi.getAll({ search });
      return response.data.content || [];
    },
  });

  const form = useForm<StudentFormData>({
    resolver: zodResolver(studentSchema),
    defaultValues: {
      matricula: '',
      nome: '',
      cpf: '',
      email: '',
      telefone: '',
      curso: '',
      endereco: '',
      dataNascimento: '',
      status: 'ATIVO',
    },
  });

  const createMutation = useMutation({
    mutationFn: (data: StudentFormData) =>
      studentsApi.create({
        matricula: data.matricula.trim(),
        nome: data.nome.trim(),
        cpf: data.cpf.trim(),
        email: data.email.trim(),
        telefone: data.telefone?.trim() || undefined,
        curso: data.curso?.trim() || undefined,
        endereco: data.endereco?.trim() || undefined,
        dataNascimento: data.dataNascimento?.trim() || undefined,
        status: data.status,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
      toast.success('Aluno cadastrado com sucesso');
      setCreateOpen(false);
      form.reset({
        matricula: '',
        nome: '',
        cpf: '',
        email: '',
        telefone: '',
        curso: '',
        endereco: '',
        dataNascimento: '',
        status: 'ATIVO',
      });
    },
  });

  const handleOpenChange = (open: boolean) => {
    setCreateOpen(open);
    if (!open) form.reset();
  };

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Alunos</h1>
          <p className="text-slate-500 mt-1">Gerencie os alunos da biblioteca</p>
        </div>
        <Button type="button" onClick={() => setCreateOpen(true)}>
          <Plus className="w-4 h-4 mr-2" />
          Novo Aluno
        </Button>
      </div>

      <Dialog open={createOpen} onOpenChange={handleOpenChange}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle>Cadastrar aluno</DialogTitle>
            <DialogDescription>
              Dados do aluno para empréstimos e reservas. * obrigatórios.
            </DialogDescription>
          </DialogHeader>
          <form
            onSubmit={form.handleSubmit((data) => createMutation.mutate(data))}
            className="grid gap-4 py-2"
          >
            <div className="grid gap-2">
              <Label htmlFor="stu-mat">Matrícula *</Label>
              <Input id="stu-mat" {...form.register('matricula')} placeholder="Ex: 2024001" />
              {form.formState.errors.matricula && (
                <p className="text-sm text-destructive">{form.formState.errors.matricula.message}</p>
              )}
            </div>
            <div className="grid gap-2">
              <Label htmlFor="stu-nome">Nome *</Label>
              <Input id="stu-nome" {...form.register('nome')} />
              {form.formState.errors.nome && (
                <p className="text-sm text-destructive">{form.formState.errors.nome.message}</p>
              )}
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="grid gap-2">
                <Label htmlFor="stu-cpf">CPF *</Label>
                <Input id="stu-cpf" {...form.register('cpf')} placeholder="000.000.000-00" />
                {form.formState.errors.cpf && (
                  <p className="text-sm text-destructive">{form.formState.errors.cpf.message}</p>
                )}
              </div>
              <div className="grid gap-2">
                <Label htmlFor="stu-status">Status</Label>
                <select id="stu-status" className={selectClass} {...form.register('status')}>
                  <option value="ATIVO">Ativo</option>
                  <option value="INATIVO">Inativo</option>
                  <option value="SUSPENSO">Suspenso</option>
                </select>
              </div>
            </div>
            <div className="grid gap-2">
              <Label htmlFor="stu-email">Email *</Label>
              <Input id="stu-email" type="email" {...form.register('email')} />
              {form.formState.errors.email && (
                <p className="text-sm text-destructive">{form.formState.errors.email.message}</p>
              )}
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="grid gap-2">
                <Label htmlFor="stu-tel">Telefone</Label>
                <Input id="stu-tel" {...form.register('telefone')} />
              </div>
              <div className="grid gap-2">
                <Label htmlFor="stu-nasc">Nascimento</Label>
                <Input id="stu-nasc" type="date" {...form.register('dataNascimento')} />
              </div>
            </div>
            <div className="grid gap-2">
              <Label htmlFor="stu-curso">Curso</Label>
              <Input id="stu-curso" {...form.register('curso')} />
            </div>
            <div className="grid gap-2">
              <Label htmlFor="stu-end">Endereço</Label>
              <Input id="stu-end" {...form.register('endereco')} />
            </div>
            <DialogFooter className="gap-2 sm:gap-0">
              <Button
                type="button"
                variant="outline"
                onClick={() => handleOpenChange(false)}
                disabled={createMutation.isPending}
              >
                Cancelar
              </Button>
              <Button type="submit" disabled={createMutation.isPending}>
                {createMutation.isPending && <Loader2 className="w-4 h-4 mr-2 animate-spin" />}
                Salvar
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>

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
