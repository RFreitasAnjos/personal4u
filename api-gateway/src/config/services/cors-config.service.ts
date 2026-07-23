import { Inject, Injectable } from '@nestjs/common';

import { corsConfig } from '../configuration/cors.config';

@Injectable()
export class CorsConfigService {
  constructor(
    @Inject(corsConfig.KEY)
    private readonly config: ReturnType<typeof corsConfig>,
  ) {}

  get origins(): string | string[] {
    return this.config.origins;
  }

  get credentials(): boolean {
    return this.config.credentials;
  }
}
