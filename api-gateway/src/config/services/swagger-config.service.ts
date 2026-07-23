import { Inject, Injectable } from '@nestjs/common';

import { swaggerConfig } from '../configuration/swagger.config';

@Injectable()
export class SwaggerConfigService {
  constructor(
    @Inject(swaggerConfig.KEY)
    private readonly config: ReturnType<typeof swaggerConfig>,
  ) {}

  get enabled(): boolean {
    return this.config.enabled;
  }

  get title(): string {
    return this.config.title;
  }

  get description(): string {
    return this.config.description;
  }

  get version(): string {
    return this.config.version;
  }

  get path(): string {
    return this.config.path;
  }
}
