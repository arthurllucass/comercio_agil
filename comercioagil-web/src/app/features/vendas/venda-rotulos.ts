import { PaymentStatus, SaleStatus } from '../../core/models/venda.model';
import { TomBadge } from '../../shared/components/badge/badge';

export const SITUACAO_VENDA: Record<SaleStatus, { rotulo: string; tom: TomBadge }> = {
  CONCLUIDA: { rotulo: 'Concluída', tom: 'success' },
  CANCELADA: { rotulo: 'Cancelada', tom: 'danger' },
};

export const PAGAMENTO_VENDA: Record<PaymentStatus, { rotulo: string; tom: TomBadge }> = {
  PAGO: { rotulo: 'Pago', tom: 'success' },
  PENDENTE: { rotulo: 'Pendente', tom: 'warning' },
};
