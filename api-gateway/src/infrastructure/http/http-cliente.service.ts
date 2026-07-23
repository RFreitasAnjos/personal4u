import { HttpException, HttpStatus, Injectable } from '@nestjs/common';
import { HttpService } from '@nestjs/axios';
import { isAxiosError } from 'axios';
import { firstValueFrom } from 'rxjs';
import { InjectPinoLogger, PinoLogger } from 'nestjs-pino';
import { HttpConfigService } from '../../config/services/http-config.service';
import { ProxyRequestOptions } from './http.config';

@Injectable()
export class HttpClientService {
  constructor(
    private readonly httpService: HttpService,
    private readonly httpConfig: HttpConfigService,
    @InjectPinoLogger(HttpClientService.name)
    private readonly logger: PinoLogger,
  ) {}

  async get<T>(url: string, options?: ProxyRequestOptions): Promise<T> {
    try {
      const { data } = await firstValueFrom(
        this.httpService.get<T>(url, {
          headers: options?.headers,
          params: options?.params,
          timeout: this.httpConfig.timeout,
          maxRedirects: this.httpConfig.maxRedirects,
        }),
      );
      return data;
    } catch (error) {
      this.handleError(error, 'GET', url);
    }
  }

  async post<T>(url: string, body: unknown, options?: ProxyRequestOptions): Promise<T> {
    try {
      const { data } = await firstValueFrom(
        this.httpService.post<T>(url, body, {
          headers: options?.headers,
          timeout: this.httpConfig.timeout,
        }),
      );
      return data;
    } catch (error) {
      this.handleError(error, 'POST', url);
    }
  }

  async put<T>(url: string, body: unknown, options?: ProxyRequestOptions): Promise<T> {
    try {
      const { data } = await firstValueFrom(
        this.httpService.put<T>(url, body, {
          headers: options?.headers,
          timeout: this.httpConfig.timeout,
        }),
      );
      return data;
    } catch (error) {
      this.handleError(error, 'PUT', url);
    }
  }

  async patch<T>(url: string, body: unknown, options?: ProxyRequestOptions): Promise<T> {
    try {
      const { data } = await firstValueFrom(
        this.httpService.patch<T>(url, body, {
          headers: options?.headers,
          timeout: this.httpConfig.timeout,
        }),
      );
      return data;
    } catch (error) {
      this.handleError(error, 'PATCH', url);
    }
  }

  async delete<T>(url: string, options?: ProxyRequestOptions): Promise<T> {
    try {
      const { data } = await firstValueFrom(
        this.httpService.delete<T>(url, {
          headers: options?.headers,
          params: options?.params,
          timeout: this.httpConfig.timeout,
        }),
      );
      return data;
    } catch (error) {
      this.handleError(error, 'DELETE', url);
    }
  }

  /**
   * Trata erros Axios e lança HttpException com o status original do microsserviço.
   * O GlobalExceptionFilter captura qualquer erro inesperado que escape daqui.
   */
  private handleError(error: unknown, method: string, url: string): never {
    if (isAxiosError(error)) {
      const status  = error.response?.status  ?? HttpStatus.SERVICE_UNAVAILABLE;
      const body    = error.response?.data;
      const message = typeof body === 'object' && body !== null && 'message' in body
        ? (body as { message: string | string[] }).message
        : (error.message ?? 'Serviço indisponível');

      this.logger.warn({ method, url, status }, 'Downstream service returned error');
      throw new HttpException(message, status);
    }

    this.logger.error({ method, url, error }, 'Unexpected HTTP client error');
    throw new HttpException('Serviço indisponível', HttpStatus.SERVICE_UNAVAILABLE);
  }
}
