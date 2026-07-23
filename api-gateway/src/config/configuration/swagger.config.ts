import { registerAs } from '@nestjs/config';

export const swaggerConfig = registerAs('swagger', () => ({
  enabled: process.env.SWAGGER_ENABLED !== 'false',
  title: process.env.SWAGGER_TITLE ?? 'API Gateway',
  description: process.env.SWAGGER_DESCRIPTION ?? 'API Gateway para o projeto Personal4U',
  version: process.env.SWAGGER_VERSION ?? '1.0',
  path: process.env.SWAGGER_PATH ?? 'api/docs',
}));

export type SwaggerConfig = ReturnType<typeof swaggerConfig>;
