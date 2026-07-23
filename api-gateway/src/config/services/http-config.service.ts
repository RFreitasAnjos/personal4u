import { Inject, Injectable } from '@nestjs/common';
import { httpConfig } from '../configuration/http.config';

@Injectable()
export class HttpConfigService {
  constructor(
    @Inject(httpConfig.KEY)
    private readonly config: ReturnType<typeof httpConfig>,
  ) {}

  /** Timeout por requisição em milissegundos. */
  get timeout(): number {
    return this.config.timeout;
  }

  /** Número máximo de redirecionamentos seguidos automaticamente. */
  get maxRedirects(): number {
    return this.config.maxRedirects;
  }
}
