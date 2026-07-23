import { Inject, Injectable } from '@nestjs/common';
import { loggerConfig } from '../configuration/logger.config';

@Injectable()
export class LoggerConfigService {
  constructor(
    @Inject(loggerConfig.KEY)
    private readonly config: ReturnType<typeof loggerConfig>,
  ) {}

  get level(): string {
    return this.config.level;
  }

  get pretty(): boolean {
    return this.config.pretty;
  }
}