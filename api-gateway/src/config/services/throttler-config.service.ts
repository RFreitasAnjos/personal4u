import { Inject, Injectable } from '@nestjs/common';
import { throttlerConfig } from '../configuration/throttler.config';

@Injectable()
export class ThrottlerConfigService {
  constructor(
    @Inject(throttlerConfig.KEY)
    private readonly config: ReturnType<typeof throttlerConfig>,
  ) {}

  /** Janela de tempo em segundos (convertida para ms no módulo). */
  get ttl(): number {
    return this.config.ttl;
  }

  /** Número máximo de requisições por janela. */
  get limit(): number {
    return this.config.limit;
  }
}
