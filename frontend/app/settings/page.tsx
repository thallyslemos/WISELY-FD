'use client';

import { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Settings, Save, Clock, DollarSign, BookOpen, RefreshCw } from 'lucide-react';
import { MainLayout } from '@/components/layout/MainLayout';
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Skeleton } from '@/components/ui/skeleton';
import { settingsApi } from '@/lib/api';

const settingsSchema = z.object({
  prazoDevolucaoDias: z.number().min(1).max(90),
  valorMultaPorDia: z.number().min(0),
  limiteEmprestimos: z.number().min(1).max(20),
  limiteRenovacoes: z.number().min(0).max(10),
  diasExpiracaoReserva: z.number().min(1).max(30),
});

type SettingsFormData = z.infer<typeof settingsSchema>;

export default function SettingsPage() {
  const queryClient = useQueryClient();

  const { data: settings, isLoading } = useQuery({
    queryKey: ['settings'],
    queryFn: async () => {
      const response = await settingsApi.get();
      return response.data;
    },
  });

  const {
    register,
    handleSubmit,
    formState: { errors, isDirty },
    reset,
  } = useForm<SettingsFormData>({
    resolver: zodResolver(settingsSchema),
    defaultValues: {
      prazoDevolucaoDias: 14,
      valorMultaPorDia: 1.0,
      limiteEmprestimos: 3,
      limiteRenovacoes: 2,
      diasExpiracaoReserva: 7,
    },
  });

  // Update form when data loads
  useEffect(() => {
    if (settings) {
      reset(settings);
    }
  }, [settings, reset]);

  const mutation = useMutation({
    mutationFn: (data: SettingsFormData) => settingsApi.update(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['settings'] });
    },
  });

  const onSubmit = (data: SettingsFormData) => {
    mutation.mutate(data);
  };

  if (isLoading) {
    return (
      <MainLayout>
        <div className="max-w-2xl">
          <Skeleton className="h-8 w-48 mb-2" />
          <Skeleton className="h-4 w-72 mb-8" />
          <Skeleton className="h-96 w-full" />
        </div>
      </MainLayout>
    );
  }

  return (
    <MainLayout>
      <div className="max-w-2xl">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-2xl font-semibold text-slate-900">Configurações</h1>
          <p className="text-slate-500 mt-1">
            Gerencie as regras e políticas da biblioteca
          </p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)}>
          <Card>
            <CardHeader>
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 bg-slate-100 rounded-lg flex items-center justify-center">
                  <Settings className="w-5 h-5 text-slate-600" />
                </div>
                <div>
                  <CardTitle className="text-base">Regras de Empréstimo</CardTitle>
                  <CardDescription>
                    Configure os limites e prazos para empréstimos
                  </CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent className="space-y-6">
              {/* Prazo de Devolução */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="prazoDevolucaoDias" className="flex items-center gap-2">
                    <Clock className="w-4 h-4 text-slate-400" />
                    Prazo de Devolução (dias)
                  </Label>
                  <Input
                    id="prazoDevolucaoDias"
                    type="number"
                    {...register('prazoDevolucaoDias', { valueAsNumber: true })}
                  />
                  {errors.prazoDevolucaoDias && (
                    <p className="text-sm text-red-500">{errors.prazoDevolucaoDias.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="valorMultaPorDia" className="flex items-center gap-2">
                    <DollarSign className="w-4 h-4 text-slate-400" />
                    Valor da Multa por Dia (R$)
                  </Label>
                  <Input
                    id="valorMultaPorDia"
                    type="number"
                    step="0.10"
                    {...register('valorMultaPorDia', { valueAsNumber: true })}
                  />
                  {errors.valorMultaPorDia && (
                    <p className="text-sm text-red-500">{errors.valorMultaPorDia.message}</p>
                  )}
                </div>
              </div>

              {/* Limites */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="limiteEmprestimos" className="flex items-center gap-2">
                    <BookOpen className="w-4 h-4 text-slate-400" />
                    Limite de Empréstimos
                  </Label>
                  <Input
                    id="limiteEmprestimos"
                    type="number"
                    {...register('limiteEmprestimos', { valueAsNumber: true })}
                  />
                  {errors.limiteEmprestimos && (
                    <p className="text-sm text-red-500">{errors.limiteEmprestimos.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="limiteRenovacoes" className="flex items-center gap-2">
                    <RefreshCw className="w-4 h-4 text-slate-400" />
                    Limite de Renovações
                  </Label>
                  <Input
                    id="limiteRenovacoes"
                    type="number"
                    {...register('limiteRenovacoes', { valueAsNumber: true })}
                  />
                  {errors.limiteRenovacoes && (
                    <p className="text-sm text-red-500">{errors.limiteRenovacoes.message}</p>
                  )}
                </div>
              </div>

              {/* Reservas */}
              <div className="space-y-2">
                <Label htmlFor="diasExpiracaoReserva" className="flex items-center gap-2">
                  <Clock className="w-4 h-4 text-slate-400" />
                  Dias para Expiração de Reserva
                </Label>
                <Input
                  id="diasExpiracaoReserva"
                  type="number"
                  {...register('diasExpiracaoReserva', { valueAsNumber: true })}
                />
                <p className="text-xs text-slate-500">
                  Tempo que uma reserva permanece ativa antes de expirar automaticamente
                </p>
                {errors.diasExpiracaoReserva && (
                  <p className="text-sm text-red-500">{errors.diasExpiracaoReserva.message}</p>
                )}
              </div>

              {/* Actions */}
              <div className="flex justify-end gap-3 pt-4 border-t">
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => reset()}
                  disabled={!isDirty || mutation.isPending}
                >
                  Cancelar
                </Button>
                <Button
                  type="submit"
                  disabled={!isDirty || mutation.isPending}
                  className="gap-2"
                >
                  <Save className="w-4 h-4" />
                  {mutation.isPending ? 'Salvando...' : 'Salvar Alterações'}
                </Button>
              </div>
            </CardContent>
          </Card>
        </form>
      </div>
    </MainLayout>
  );
}
