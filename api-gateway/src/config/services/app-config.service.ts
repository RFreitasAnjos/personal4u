import { Inject, Injectable } from '@nestjs/common';
import { appConfig } from '../configuration/app.config';
import { NodeEnvironment } from '../constants/environment.enum';

@Injectable()
export class AppConfigService {
  constructor(
    @Inject(appConfig.KEY)
    private readonly config: ReturnType<typeof appConfig>,
  ) {}

  get port(): number {
    return this.config.port;
  }

  get env(): string {
    return this.config.env;
  }

  get prefix(): string {
    return this.config.prefix;
  }

  get name(): string {
    return this.config.name;
  }

  get isDevelopment(): boolean {
    return this.config.env === NodeEnvironment.Development;
  }

  get isProduction(): boolean {
    return this.config.env === NodeEnvironment.Production;
  }

  get isTest(): boolean {
    return this.config.env === NodeEnvironment.Test;
  }
}
