import { registerAs } from '@nestjs/config';

export const corsConfig = registerAs('cors', () => {
  const originsRaw = process.env.CORS_ORIGINS ?? '*';
  const origins: string | string[] =
    originsRaw === '*' ? '*' : originsRaw.split(',').map((o) => o.trim());

  return {
    origins,
    credentials: process.env.CORS_CREDENTIALS === 'true',
  };
});

export type CorsConfig = ReturnType<typeof corsConfig>;
