import { registerAs } from '@nestjs/config';

export const loggerConfig = registerAs('logger', () => ({
  level: process.env.LOGGER_LEVEL ?? 'info',
  pretty: process.env.LOGGER_PRETTY === 'true',
}));

export type LoggerConfig = ReturnType<typeof loggerConfig>;