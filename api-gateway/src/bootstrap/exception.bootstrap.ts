import { INestApplication } from '@nestjs/common';
import { Logger } from 'nestjs-pino';
import { HttpExceptionFilter } from '../common/filters/http.exception.filter';
import { GlobalExceptionFilter } from '../common/filters/global-exception.filter';

export class ExceptionBootstrap {
  static configure(app: INestApplication): void {
    const logger = app.get(Logger);

    app.useGlobalFilters(
      new GlobalExceptionFilter(logger),  // registrado primeiro = menor prioridade (fallback)
      new HttpExceptionFilter(logger),    // registrado ultimo  = maior prioridade (especifico)
    );
  }
}