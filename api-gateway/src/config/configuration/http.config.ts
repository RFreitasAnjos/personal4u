import { registerAs } from '@nestjs/config';

export const httpConfig = registerAs('http', () => ({
  timeout: parseInt(process.env.HTTPCLIENT_TIMEOUT ?? '5000', 10),
  maxRedirects: parseInt(process.env.HTTPCLIENT_MAX_REDIRECTS ?? '3', 10),
}));

export type HttpConfig = ReturnType<typeof httpConfig>;
