import { INestApplication } from '@nestjs/common';
import { Logger } from 'nestjs-pino';

export class LoggerBootstrap {
  static configure(app: INestApplication): void {
    app.useLogger(app.get(Logger));
  }
}