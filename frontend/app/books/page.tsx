'use client';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Plus, Search, BookOpen, Loader2 } from 'lucide-react';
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
import { booksApi } from '@/lib/api';
import type { Book } from '@/types';

const bookSchema = z.object({
  isbn: z.string().min(10, 'ISBN inválido').max(13),
  titulo: z.string().min(1, 'Título obrigatório').max(200),
  autor: z.string().min(1, 'Autor obrigatório').max(100),
  idioma: z.string().max(30).optional(),
  quantidadeExemplares: z.coerce.number().int().min(1).max(99),
  editora: z.string().max(100).optional(),
  genero: z.string().max(50).optional(),
  anoPublicacao: z.string().optional(),
});

type BookFormData = z.infer<typeof bookSchema>;

export default function BooksPage() {
  const [search, setSearch] = useState('');
  const [createOpen, setCreateOpen] = useState(false);
  const queryClient = useQueryClient();

  const { data: books, isLoading } = useQuery({
    queryKey: ['books', search],
    queryFn: async () => {
      const response = await booksApi.getAll({ search });
      return response.data.content || [];
    },
  });

  const form = useForm<BookFormData>({
    resolver: zodResolver(bookSchema),
    defaultValues: {
      isbn: '',
      titulo: '',
      autor: '',
      idioma: 'Português',
      quantidadeExemplares: 1,
      editora: '',
      genero: '',
      anoPublicacao: '',
    },
  });

  const createMutation = useMutation({
    mutationFn: (data: BookFormData) =>
      booksApi.create({
        isbn: data.isbn.trim(),
        titulo: data.titulo.trim(),
        autor: data.autor.trim(),
        idioma: data.idioma?.trim() || 'Português',
        quantidadeExemplares: data.quantidadeExemplares,
        editora: data.editora?.trim() || undefined,
        genero: data.genero?.trim() || undefined,
        anoPublicacao: (() => {
          const raw = data.anoPublicacao?.trim();
          if (!raw) return undefined;
          const y = Number.parseInt(raw, 10);
          return Number.isFinite(y) ? y : undefined;
        })(),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['books'] });
      toast.success('Livro cadastrado com sucesso');
      setCreateOpen(false);
      form.reset({
        isbn: '',
        titulo: '',
        autor: '',
        idioma: 'Português',
        quantidadeExemplares: 1,
        editora: '',
        genero: '',
        anoPublicacao: '',
      });
    },
  });

  const handleOpenChange = (open: boolean) => {
    setCreateOpen(open);
    if (!open) {
      form.reset();
    }
  };

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Acervo de Livros</h1>
          <p className="text-slate-500 mt-1">Gerencie o catálogo da biblioteca</p>
        </div>
        <Button type="button" onClick={() => setCreateOpen(true)}>
          <Plus className="w-4 h-4 mr-2" />
          Novo Livro
        </Button>
      </div>

      <Dialog open={createOpen} onOpenChange={handleOpenChange}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle>Cadastrar livro</DialogTitle>
            <DialogDescription>
              Preencha os dados do livro. Campos com * são obrigatórios.
            </DialogDescription>
          </DialogHeader>
          <form
            onSubmit={form.handleSubmit((data) => createMutation.mutate(data))}
            className="grid gap-4 py-2"
          >
            <div className="grid gap-2">
              <Label htmlFor="book-isbn">ISBN *</Label>
              <Input id="book-isbn" {...form.register('isbn')} placeholder="978..." />
              {form.formState.errors.isbn && (
                <p className="text-sm text-destructive">{form.formState.errors.isbn.message}</p>
              )}
            </div>
            <div className="grid gap-2">
              <Label htmlFor="book-titulo">Título *</Label>
              <Input id="book-titulo" {...form.register('titulo')} />
              {form.formState.errors.titulo && (
                <p className="text-sm text-destructive">{form.formState.errors.titulo.message}</p>
              )}
            </div>
            <div className="grid gap-2">
              <Label htmlFor="book-autor">Autor *</Label>
              <Input id="book-autor" {...form.register('autor')} />
              {form.formState.errors.autor && (
                <p className="text-sm text-destructive">{form.formState.errors.autor.message}</p>
              )}
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="grid gap-2">
                <Label htmlFor="book-idioma">Idioma</Label>
                <Input id="book-idioma" {...form.register('idioma')} />
              </div>
              <div className="grid gap-2">
                <Label htmlFor="book-qty">Qtd. exemplares *</Label>
                <Input
                  id="book-qty"
                  type="number"
                  min={1}
                  {...form.register('quantidadeExemplares', { valueAsNumber: true })}
                />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="grid gap-2">
                <Label htmlFor="book-editora">Editora</Label>
                <Input id="book-editora" {...form.register('editora')} />
              </div>
              <div className="grid gap-2">
                <Label htmlFor="book-genero">Gênero</Label>
                <Input id="book-genero" {...form.register('genero')} />
              </div>
            </div>
            <div className="grid gap-2">
              <Label htmlFor="book-ano">Ano publicação</Label>
              <Input id="book-ano" type="number" min={1000} max={2100} {...form.register('anoPublicacao')} />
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
              placeholder="Buscar por título, autor ou ISBN..."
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
                  <TableHead>Livro</TableHead>
                  <TableHead>Autor</TableHead>
                  <TableHead>Gênero</TableHead>
                  <TableHead>Disponíveis</TableHead>
                  <TableHead>Status</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {books?.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5} className="text-center py-8 text-slate-500">
                      <BookOpen className="w-12 h-12 mx-auto mb-4 text-slate-300" />
                      Nenhum livro encontrado
                    </TableCell>
                  </TableRow>
                ) : (
                  books?.map((book: Book) => (
                    <TableRow key={book.isbn}>
                      <TableCell>
                        <div>
                          <p className="font-medium">{book.titulo}</p>
                          <p className="text-xs text-slate-500">ISBN: {book.isbn}</p>
                        </div>
                      </TableCell>
                      <TableCell>{book.autor}</TableCell>
                      <TableCell>{book.genero}</TableCell>
                      <TableCell>
                        {book.exemplaresDisponiveis} / {book.totalExemplares}
                      </TableCell>
                      <TableCell>
                        <Badge variant={book.exemplaresDisponiveis > 0 ? 'default' : 'secondary'}>
                          {book.exemplaresDisponiveis > 0 ? 'Disponível' : 'Indisponível'}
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
