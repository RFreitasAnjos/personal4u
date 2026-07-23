import { registerAs } from '@nestjs/config';

export const servicesConfig = registerAs('services', () => ({
  auth: { url: process.env.AUTH_SERVICE_URL ?? '' },
  user: { url: process.env.USER_SERVICE_URL ?? '' },
  order: { url: process.env.ORDER_SERVICE_URL ?? '' },
}));

export type ServicesConfig = ReturnType<typeof servicesConfig>;
