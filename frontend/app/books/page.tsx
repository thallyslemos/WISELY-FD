'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Plus, Search, BookOpen } from 'lucide-react';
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
import { booksApi } from '@/lib/api';
import type { Book } from '@/types';

export default function BooksPage() {
  const [search, setSearch] = useState('');

  const { data: books, isLoading } = useQuery({
    queryKey: ['books', search],
    queryFn: async () => {
      const response = await booksApi.getAll({ search });
      return response.data.content || [];
    },
  });

  return (
    <MainLayout>
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">Acervo de Livros</h1>
          <p className="text-slate-500 mt-1">Gerencie o catálogo da biblioteca</p>
        </div>
        <Button>
          <Plus className="w-4 h-4 mr-2" />
          Novo Livro
        </Button>
      </div>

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
