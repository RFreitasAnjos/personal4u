import { INestApplication } from '@nestjs/common';

/**
 * O ThrottlerGuard é registrado via APP_GUARD em AppModule.
 * Esse padrão é necessário porque o guard depende de ThrottlerStorage
 * e Reflector — serviços que só existem no contexto do módulo NestJS.
 *
 * Diferente de pipes, filtros e middlewares (configuráveis no INestApplication),
 * guards que dependem de providers do módulo precisam ser registrados via DI.
 *
 * Uso por rota (quando necessário):
 *   @Throttle({ default: { ttl: 5000, limit: 3 } })
 *
 * Para ignorar o throttling numa rota específica:
 *   @SkipThrottle()
 */
export class ThrottlerBootstrap {
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  static configure(_app: INestApplication): void {
    // Guard registrado em AppModule via { provide: APP_GUARD, useClass: ThrottlerGuard }
  }
}
