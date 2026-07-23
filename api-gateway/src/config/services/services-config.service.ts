import { Inject, Injectable } from '@nestjs/common';

import { servicesConfig } from '../configuration/services.config';

@Injectable()
export class ServicesConfigService {
  constructor(
    @Inject(servicesConfig.KEY)
    private readonly config: ReturnType<typeof servicesConfig>,
  ) {}

  get authUrl(): string {
    return this.config.auth.url;
  }

  get userUrl(): string {
    return this.config.user.url;
  }

  get orderUrl(): string {
    return this.config.order.url;
  }
}
