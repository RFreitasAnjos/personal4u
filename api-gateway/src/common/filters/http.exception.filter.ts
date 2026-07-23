import {
  ArgumentsHost,
  Catch,
  ExceptionFilter,
  HttpException,
} from '@nestjs/common';
import { Request, Response } from 'express';
import { Logger } from 'nestjs-pino';
import { ErrorResponse } from '../interfaces/error-response.interface';

@Catch(HttpException)
export class HttpExceptionFilter implements ExceptionFilter {
  constructor(private readonly logger: Logger) {}

  catch(exception: HttpException, host: ArgumentsHost): void {
    const ctx    = host.switchToHttp();
    const req    = ctx.getRequest<Request>();
    const res    = ctx.getResponse<Response>();
    const status = exception.getStatus();
    const body   = exception.getResponse();

    // ValidationPipe pode retornar { message: string[] }
    const message =
      typeof body === 'object' && 'message' in body
        ? (body as { message: string | string[] }).message
        : exception.message;

    const response: ErrorResponse = {
      statusCode: status,
      error:      exception.name,
      message,
      timestamp:  new Date().toISOString(),
      path:       req.url,
    };

    this.logger.warn({ response }, 'HttpException capturada');

    res.status(status).json(response);
  }
}