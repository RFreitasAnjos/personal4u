import {
  ArgumentsHost,
  Catch,
  ExceptionFilter,
  HttpStatus,
} from '@nestjs/common';
import { Request, Response } from 'express';
import { Logger } from 'nestjs-pino';
import { ErrorResponse } from '../interfaces/error-response.interface';

@Catch()
export class GlobalExceptionFilter implements ExceptionFilter {
  constructor(private readonly logger: Logger) {}

  catch(exception: unknown, host: ArgumentsHost): void {
    const ctx = host.switchToHttp();
    const req = ctx.getRequest<Request>();
    const res = ctx.getResponse<Response>();

    const response: ErrorResponse = {
      statusCode: HttpStatus.INTERNAL_SERVER_ERROR,
      error:      'Internal Server Error',
      message:    'Ocorreu um erro inesperado.',
      timestamp:  new Date().toISOString(),
      path:       req.url,
    };

    this.logger.error({ exception, path: req.url }, 'Exceção não tratada');

    res.status(HttpStatus.INTERNAL_SERVER_ERROR).json(response);
  }
}
