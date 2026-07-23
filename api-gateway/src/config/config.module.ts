import { Global, Module } from '@nestjs/common';
import { ConfigModule } from '@nestjs/config';
import { appConfig } from './configuration/app.config';
import { corsConfig } from './configuration/cors.config';
import { servicesConfig } from './configuration/services.config';
import { swaggerConfig } from './configuration/swagger.config';
import { loggerConfig } from './configuration/logger.config';
import { throttlerConfig } from './configuration/throttler.config';
import { httpConfig } from './configuration/http.config';
import { jwtConfig } from './configuration/jwt.config';
import { validateEnvironment } from './validation/env.validation';
import { AppConfigService } from './services/app-config.service';
import { CorsConfigService } from './services/cors-config.service';
import { ServicesConfigService } from './services/services-config.service';
import { SwaggerConfigService } from './services/swagger-config.service';
import { LoggerConfigService } from './services/logger-config.service';
import { ThrottlerConfigService } from './services/throttler-config.service';
import { HttpConfigService } from './services/http-config.service';
import { JwtConfigService } from './services/jwt-config.service';

const CONFIG_SERVICES = [
  AppConfigService,
  CorsConfigService,
  ServicesConfigService,
  SwaggerConfigService,
  LoggerConfigService,
  ThrottlerConfigService,
  HttpConfigService,
  JwtConfigService,
];

@Global()
@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      envFilePath: [
        `src/environment/.env.${process.env.NODE_ENV ?? 'development'}`,
        'src/environment/.env',
      ],
      load: [appConfig, corsConfig, servicesConfig, swaggerConfig, loggerConfig, throttlerConfig, httpConfig, jwtConfig],
      validate: validateEnvironment,
    }),
  ],
  providers: CONFIG_SERVICES,
  exports: CONFIG_SERVICES,
})
export class ApplicationConfigModule {}
